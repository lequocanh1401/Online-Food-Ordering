package com.anh.service;

import com.anh.exception.ApiException;
import com.anh.model.Cart;
import com.anh.model.CartItem;
import com.anh.model.Food;
import com.anh.model.User;
import com.anh.repository.CartItemRepository;
import com.anh.repository.CartRepository;
import com.anh.repository.UserRepository;
import com.anh.request.AddCartItemRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private UserService userService;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private FoodService foodService;

    @Override
    public CartItem addItemToCart(AddCartItemRequest req, String jwt) throws Exception {
        if (req.getQuantity() <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Số lượng món phải lớn hơn 0.");
        }
        User user = userService.findUserByJwtToken(jwt);
        Food food = foodService.findFoodById(req.getFoodId());
        Cart cart = findCartByUserId(user.getId());

        // Kiểm tra xem món này đã có trong giỏ chưa
        for (CartItem cartItem : cart.getItem()) {
            if (cartItem.getFood() != null && cartItem.getFood().getId().equals(food.getId())) {
                int newQuantity = cartItem.getQuantity() + req.getQuantity();
                return updateCartItemQuantity(cartItem.getId(), newQuantity);
            }
        }

        // Nếu chưa có thì tạo món mới trong giỏ
        CartItem newCartItem = new CartItem();
        newCartItem.setFood(food);
        newCartItem.setCart(cart);
        newCartItem.setQuantity(req.getQuantity());
        newCartItem.setIngredients(req.getIngredients());
        newCartItem.setTotalPrice(req.getQuantity() * food.getPrice());

        CartItem savedCartItem = cartItemRepository.save(newCartItem);
        cart.getItem().add(savedCartItem);
        return savedCartItem;
    }

    @Override
    public CartItem updateCartItemQuantity(Long cartItemId, int quantity) throws Exception {
        if (quantity <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Số lượng món phải lớn hơn 0.");
        }
        Optional<CartItem> cartItemOptional = cartItemRepository.findById(cartItemId);
        if (cartItemOptional.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Cart item not found");
        }
        CartItem item = cartItemOptional.get();
        item.setQuantity(quantity);
        item.setTotalPrice(item.getFood().getPrice() * quantity);

        return cartItemRepository.save(item);
    }

    @Override
    public CartItem updateCartItemQuantity(Long cartItemId, int quantity, String jwt) throws Exception {
        User user = userService.findUserByJwtToken(jwt);
        Cart cart = findCartByUserId(user.getId());
        Optional<CartItem> cartItemOptional = cartItemRepository.findById(cartItemId);
        if (cartItemOptional.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Cart item not found");
        }
        CartItem item = cartItemOptional.get();
        if (item.getCart() == null || !item.getCart().getId().equals(cart.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Bạn không có quyền chỉnh sửa sản phẩm trong giỏ hàng của người khác.");
        }
        return updateCartItemQuantity(cartItemId, quantity);
    }

    @Override
    public Cart removeItemFromCart(Long cartItemId, String jwt) throws Exception {
        User user = userService.findUserByJwtToken(jwt);
        Cart cart = findCartByUserId(user.getId());

        Optional<CartItem> cartItemOptional = cartItemRepository.findById(cartItemId);
        if (cartItemOptional.isEmpty()) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Cart item not found");
        }

        CartItem item = cartItemOptional.get();
        if (item.getCart() == null || !item.getCart().getId().equals(cart.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Bạn không có quyền xóa sản phẩm trong giỏ hàng của người khác.");
        }
        cart.getItem().remove(item);

        return cartRepository.save(cart);
    }

    @Override
    public Long calculateCartTotals(Cart cart) throws Exception {
        Long total = 0L;
        for (CartItem cartItem : cart.getItem()) {
            total += cartItem.getFood().getPrice() * cartItem.getQuantity();
        }
        return total;
    }

    @Override
    public Cart findCartById(Long id) throws Exception {
        return cartRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Cart not found with id " + id));
    }

    @Override
    public Cart findCartByUserId(Long userId) throws Exception {
        Cart cart = cartRepository.findByCustomerId(userId);
        if (cart == null) {
            cart = new Cart();
            User user = userRepository.findById(userId).orElse(null);
            cart.setCustomer(user);
            cart.setTotal(0L);
            cart = cartRepository.save(cart);
        }
        cart.setTotal(calculateCartTotals(cart));
        return cart;
    }

    @Override
    public Cart clearCart(Long userId) throws Exception {
        Cart cart = cartRepository.findByCustomerId(userId);
        if (cart != null && cart.getItem() != null) {
            cart.getItem().clear();
            return cartRepository.save(cart);
        }
        return cart;
    }
}