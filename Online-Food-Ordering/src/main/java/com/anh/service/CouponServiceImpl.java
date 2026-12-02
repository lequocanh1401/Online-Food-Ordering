package com.anh.service;

import com.anh.model.Coupon;
import com.anh.model.Restaurant;
import com.anh.repository.CouponRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CouponServiceImpl implements CouponService {

    @Autowired
    private CouponRepository couponRepository;

    @Autowired
    private RestaurantService restaurantService;

    private void validateCouponSafety(Coupon coupon, long maxFlatCap) {
        if (coupon == null || coupon.getDiscountValue() == null || coupon.getDiscountValue() <= 0) {
            throw new com.anh.exception.ApiException(
                    org.springframework.http.HttpStatus.BAD_REQUEST, "Giá trị giảm giá phải lớn hơn 0.");
        }
        String type = coupon.getDiscountType() != null ? coupon.getDiscountType().trim().toUpperCase() : "FLAT";
        if ("PERCENTAGE".equals(type)) {
            if (coupon.getDiscountValue() > 50L) {
                throw new com.anh.exception.ApiException(
                        org.springframework.http.HttpStatus.BAD_REQUEST, "Mã giảm giá phần trăm không được vượt quá 50%.");
            }
        } else {
            if (coupon.getDiscountValue() > maxFlatCap) {
                throw new com.anh.exception.ApiException(
                        org.springframework.http.HttpStatus.BAD_REQUEST, "Mức giảm tiền mặt vượt quá giới hạn an toàn cho phép.");
            }
            Long minOrder = coupon.getMinimumOrderValue();
            if (minOrder != null && minOrder > 0 && coupon.getDiscountValue() > (minOrder / 2L)) {
                throw new com.anh.exception.ApiException(
                        org.springframework.http.HttpStatus.BAD_REQUEST, "Mức giảm tiền mặt không được vượt quá 50% giá trị đơn tối thiểu.");
            }
        }
    }

    @Override
    public Coupon createCoupon(Coupon coupon, Long restaurantId) throws Exception {
        validateCouponSafety(coupon, 500_000L);
        Restaurant restaurant = restaurantService.findRestaurantById(restaurantId);
        coupon.setRestaurant(restaurant);
        coupon.setActive(true);
        // Kiểm tra xem mã này đã tồn tại cho nhà hàng này chưa - nếu đã có thì cập nhật để hỗ trợ demo mượt mà
        Optional<Coupon> existing = couponRepository.findByCodeAndRestaurantId(coupon.getCode(), restaurantId);
        if (existing.isPresent()) {
            Coupon c = existing.get();
            c.setActive(true);
            c.setDiscountType(coupon.getDiscountType());
            c.setDiscountValue(coupon.getDiscountValue());
            c.setMinimumOrderValue(coupon.getMinimumOrderValue());
            c.setMaxDiscountAmount(coupon.getMaxDiscountAmount());
            return couponRepository.save(c);
        }
        return couponRepository.save(coupon);
    }

    @Override
    public Coupon createGlobalCoupon(Coupon coupon) throws Exception {
        validateCouponSafety(coupon, 1_000_000L);
        coupon.setRestaurant(null);
        coupon.setActive(true);
        // Chỉ ghi đè nếu đã có mã toàn sàn (restaurant == null), tránh đè mã riêng của nhà hàng
        Optional<Coupon> existing = couponRepository.findByCodeAndRestaurantIsNull(coupon.getCode());
        if (existing.isPresent()) {
            Coupon c = existing.get();
            c.setRestaurant(null);
            c.setActive(true);
            c.setDiscountType(coupon.getDiscountType());
            c.setDiscountValue(coupon.getDiscountValue());
            c.setMinimumOrderValue(coupon.getMinimumOrderValue());
            c.setMaxDiscountAmount(coupon.getMaxDiscountAmount());
            return couponRepository.save(c);
        }
        return couponRepository.save(coupon);
    }

    @Override
    public Coupon findCouponById(Long couponId) throws Exception {
        return couponRepository.findById(couponId)
                .orElseThrow(() -> new com.anh.exception.ApiException(
                        org.springframework.http.HttpStatus.NOT_FOUND, "Không tìm thấy mã giảm giá."));
    }

    @Override
    public void deleteCoupon(Long couponId) throws Exception {
        couponRepository.deleteById(couponId);
    }

    @Override
    public List<Coupon> getRestaurantCoupons(Long restaurantId) throws Exception {
        return couponRepository.findByRestaurantId(restaurantId);
    }

    @Override
    public Coupon findCouponByCode(String code, Long restaurantId) throws Exception {
        java.util.Optional<Coupon> opt = java.util.Optional.empty();
        if (restaurantId != null) {
            opt = couponRepository.findByCodeAndRestaurantId(code, restaurantId);
        }
        if (!opt.isPresent()) {
            // Tìm theo mã trên toàn hệ thống để lấy thông tin chi tiết nhà hàng sở hữu mã
            opt = couponRepository.findByCode(code);
        }
        return opt.orElseThrow(() -> new Exception("Mã giảm giá không tồn tại hoặc đã hết hạn"));
    }

    @Override
    public List<Coupon> getAllCoupons() throws Exception {
        return couponRepository.findAll();
    }
}
