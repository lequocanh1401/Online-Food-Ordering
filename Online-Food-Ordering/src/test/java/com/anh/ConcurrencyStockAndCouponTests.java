package com.anh;

import com.anh.model.*;
import com.anh.repository.*;
import com.anh.service.IngredientsServiceImpl;
import com.anh.service.OrderServiceImpl;
import com.anh.service.RestaurantService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConcurrencyStockAndCouponTests {

    @Mock
    private IngredientCategoryRepository ingredientCategoryRepository;
    @Mock
    private IngredientItemRepository ingredientItemRepository;
    @Mock
    private InventoryLogRepository inventoryLogRepository;
    @Mock
    private FoodRepository foodRepository;
    @Mock
    private RestaurantService restaurantServiceStub;

    @InjectMocks
    private IngredientsServiceImpl ingredientsService;

    @Mock
    private OrderRepository orderRepository;

    @InjectMocks
    private OrderServiceImpl orderService;

    @Test
    void concurrentDepleteStock_100ThreadsCompetingFor50Units_exactly50SucceedAndZeroNegative() throws Exception {
        // Mô phỏng chính xác UPDATE nguyên tử có điều kiện WHERE id = :id AND quantity >= :qty ở mức đồng bộ hóa CSDL
        final Object dbRowLock = new Object();
        final double[] dbQuantity = {50.0};
        final boolean[] dbInStock = {true};

        IngredientsItem ing = new IngredientsItem();
        ing.setId(1L);
        ing.setName("Thịt Bò");
        ing.setUnit("phần");
        ing.setQuantity(50.0);
        ing.setInStock(true);

        Food food = new Food();
        food.setId(10L);
        food.setName("Phở Bò");
        food.setAvailable(true);
        food.setIngredients(List.of(ing));

        Restaurant rest = new Restaurant();
        rest.setId(1L);

        when(foodRepository.findById(10L)).thenReturn(Optional.of(food));
        when(foodRepository.save(any(Food.class))).thenAnswer(inv -> inv.getArgument(0));
        when(ingredientItemRepository.atomicDepleteStock(eq(1L), anyDouble())).thenAnswer(inv -> {
            double qty = inv.getArgument(1);
            synchronized (dbRowLock) {
                if (dbQuantity[0] >= qty) {
                    dbQuantity[0] -= qty;
                    dbInStock[0] = dbQuantity[0] > 0.0;
                    return 1;
                }
                return 0;
            }
        });
        when(ingredientItemRepository.findById(1L)).thenAnswer(inv -> {
            synchronized (dbRowLock) {
                IngredientsItem snap = new IngredientsItem();
                snap.setId(1L);
                snap.setName("Thịt Bò");
                snap.setUnit("phần");
                snap.setQuantity(dbQuantity[0]);
                snap.setInStock(dbInStock[0]);
                return Optional.of(snap);
            }
        });

        int threads = 100;
        ExecutorService pool = Executors.newFixedThreadPool(threads);
        CountDownLatch ready = new CountDownLatch(threads);
        CountDownLatch start = new CountDownLatch(1);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger rejectedCount = new AtomicInteger(0);
        AtomicReference<Throwable> unexpected = new AtomicReference<>();

        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < threads; i++) {
            final long orderId = i + 1L;
            futures.add(pool.submit(() -> {
                Order order = new Order();
                order.setId(orderId);
                order.setRestaurant(rest);
                OrderItem item = new OrderItem();
                item.setFood(food);
                item.setQuantity(1);
                order.setItems(List.of(item));

                ready.countDown();
                try {
                    start.await();
                    ingredientsService.depleteStockForOrder(order);
                    successCount.incrementAndGet();
                } catch (IllegalStateException expectedOutOfStock) {
                    rejectedCount.incrementAndGet();
                } catch (Throwable t) {
                    unexpected.compareAndSet(null, t);
                }
            }));
        }

        assertTrue(ready.await(5, TimeUnit.SECONDS));
        start.countDown();
        for (Future<?> f : futures) {
            f.get(10, TimeUnit.SECONDS);
        }
        pool.shutdown();

        assertNull(unexpected.get());
        assertEquals(50, successCount.get(), "Đúng 50 đơn phải thành công");
        assertEquals(50, rejectedCount.get(), "Đúng 50 đơn vượt tồn kho phải bị từ chối");
        assertEquals(0.0, dbQuantity[0], 1e-6, "Tồn kho cuối cùng phải bằng 0, không âm");
        assertFalse(dbInStock[0]);
    }

    @Test
    void couponBoundaryValidation_enforcesMinSpendCapExpiryUsageLimitsAndRestaurant() throws Exception {
        Restaurant restA = new Restaurant(); restA.setId(1L); restA.setName("Quán A");
        Restaurant restB = new Restaurant(); restB.setId(2L); restB.setName("Quán B");

        Food foodA = new Food(); foodA.setId(100L); foodA.setRestaurant(restA);
        OrderItem itemA = new OrderItem(); itemA.setFood(foodA); itemA.setQuantity(1); itemA.setTotalPrice(100_000L);
        List<OrderItem> itemsA = List.of(itemA);

        // 1. Dưới ngưỡng tối thiểu
        Coupon cMin = new Coupon(); cMin.setCode("MIN150"); cMin.setActive(true);
        cMin.setDiscountType("FLAT"); cMin.setDiscountValue(20_000L); cMin.setMinimumOrderValue(150_000L);
        assertThrows(Exception.class, () -> orderService.computeAndValidateCouponDiscount(cMin, 1L, itemsA, 100_000L));

        // 2. Đúng ngưỡng tối thiểu
        cMin.setMinimumOrderValue(100_000L);
        assertEquals(20_000L, orderService.computeAndValidateCouponDiscount(cMin, 1L, itemsA, 100_000L));

        // 3. PERCENTAGE vượt trần giảm tối đa (50% của 100k = 50k nhưng trần maxDiscountAmount = 30k)
        Coupon cPct = new Coupon(); cPct.setCode("PCT50_CAP30"); cPct.setActive(true);
        cPct.setDiscountType("PERCENTAGE"); cPct.setDiscountValue(50L);
        cPct.setMinimumOrderValue(50_000L); cPct.setMaxDiscountAmount(30_000L);
        assertEquals(30_000L, orderService.computeAndValidateCouponDiscount(cPct, 1L, itemsA, 100_000L));

        // 4. Mã hết hạn
        Coupon cExp = new Coupon(); cExp.setCode("EXPIRED"); cExp.setActive(true);
        cExp.setDiscountType("FLAT"); cExp.setDiscountValue(10_000L);
        cExp.setExpirationDate(LocalDateTime.now().minusMinutes(5));
        assertThrows(Exception.class, () -> orderService.computeAndValidateCouponDiscount(cExp, 1L, itemsA, 100_000L));

        // 5. Hết tổng lượt sử dụng
        Coupon cLimit = new Coupon(); cLimit.setCode("LIMIT10"); cLimit.setActive(true);
        cLimit.setDiscountType("FLAT"); cLimit.setDiscountValue(10_000L);
        cLimit.setUsageLimit(10); cLimit.setUsedCount(10);
        assertThrows(Exception.class, () -> orderService.computeAndValidateCouponDiscount(cLimit, 1L, itemsA, 100_000L));

        // 6. Hết lượt mỗi người dùng
        Coupon cPerUser = new Coupon(); cPerUser.setCode("ONCE"); cPerUser.setActive(true);
        cPerUser.setDiscountType("FLAT"); cPerUser.setDiscountValue(10_000L);
        cPerUser.setPerUserLimit(1);
        when(orderRepository.countActiveCouponUsageByCustomer(1L, "ONCE")).thenReturn(1L);
        assertThrows(Exception.class, () -> orderService.computeAndValidateCouponDiscount(cPerUser, 1L, itemsA, 100_000L));

        // 7. Mã thuộc quán khác
        Coupon cOtherRest = new Coupon(); cOtherRest.setCode("RESTB"); cOtherRest.setActive(true);
        cOtherRest.setDiscountType("FLAT"); cOtherRest.setDiscountValue(15_000L); cOtherRest.setRestaurant(restB);
        assertThrows(Exception.class, () -> orderService.computeAndValidateCouponDiscount(cOtherRest, 1L, itemsA, 100_000L));
    }
}
