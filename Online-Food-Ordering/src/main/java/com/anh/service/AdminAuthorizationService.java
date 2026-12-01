package com.anh.service;

import com.anh.exception.ApiException;
import com.anh.model.Restaurant;
import com.anh.model.USER_ROLE;
import com.anh.model.User;
import com.anh.repository.RestaurantRepository;
import com.anh.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

/**
 * Kiểm tra quyền quản trị (RBAC) và quyền sở hữu tài nguyên nhà hàng (chống IDOR chéo tenant).
 */
@Service
public class AdminAuthorizationService {

    @Autowired(required = false)
    private UserService userService;

    @Autowired(required = false)
    private UserRepository userRepository;

    @Autowired(required = false)
    private RestaurantRepository restaurantRepository;

    public void setUserService(UserService userService) {
        this.userService = userService;
    }

    public void setUserRepository(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public void setRestaurantRepository(RestaurantRepository restaurantRepository) {
        this.restaurantRepository = restaurantRepository;
    }

    public User resolveCurrentUser(String jwt) throws Exception {
        if (jwt != null && !jwt.trim().isEmpty() && userService != null) {
            User user = userService.findUserByJwtToken(jwt);
            if (user != null) {
                return user;
            }
        }
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && auth.getName() != null
                && !"anonymousUser".equals(auth.getName()) && userRepository != null) {
            User user = userRepository.findByEmail(auth.getName());
            if (user != null) {
                return user;
            }
        }
        throw new ApiException(HttpStatus.UNAUTHORIZED, "Phiên đăng nhập không hợp lệ.");
    }

    public boolean isAdmin(User user) {
        return user != null && user.getRole() == USER_ROLE.ROLE_ADMIN;
    }

    public void requireAdmin(String jwt) throws Exception {
        User user = resolveCurrentUser(jwt);
        requireAdmin(user);
    }

    public void requireAdmin(User user) {
        if (!isAdmin(user)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Chức năng này chỉ dành cho Super Admin.");
        }
    }

    public void requireRestaurantOwnerOrAdmin(User user, Restaurant restaurant) {
        if (isAdmin(user)) {
            return;
        }
        if (user == null || (user.getRole() != USER_ROLE.ROLE_RESTAURANT_OWNER)) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Bạn không có quyền quản trị nhà hàng.");
        }
        if (restaurant == null || restaurant.getOwner() == null
                || !restaurant.getOwner().getId().equals(user.getId())) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Bạn không có quyền thao tác trên dữ liệu của nhà hàng khác.");
        }
    }

    public void requireRestaurantOwnerOrAdmin(String jwt, Restaurant restaurant) throws Exception {
        User user = resolveCurrentUser(jwt);
        requireRestaurantOwnerOrAdmin(user, restaurant);
    }

    public void requireRestaurantOwnerOrAdminById(String jwt, Long restaurantId) throws Exception {
        User user = resolveCurrentUser(jwt);
        if (isAdmin(user)) {
            return;
        }
        if (restaurantId == null || restaurantId <= 0L) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Chỉ Super Admin mới có quyền truy cập phạm vi toàn sàn.");
        }
        if (user.getRole() != USER_ROLE.ROLE_RESTAURANT_OWNER) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Bạn không có quyền quản trị nhà hàng.");
        }
        if (restaurantRepository == null) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Không thể xác minh quyền sở hữu nhà hàng.");
        }
        Restaurant restaurant = restaurantRepository.findById(restaurantId).orElse(null);
        if (restaurant == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Không tìm thấy nhà hàng với ID=" + restaurantId);
        }
        requireRestaurantOwnerOrAdmin(user, restaurant);
    }

    public void requireAiCopilotAccess(String jwt, Long restaurantId) throws Exception {
        User user = resolveCurrentUser(jwt);
        if (isAdmin(user)) {
            return;
        }
        if (restaurantId == null || restaurantId <= 0L) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Chỉ Super Admin mới có quyền truy cập AI Copilot toàn sàn.");
        }
        if (user.getRole() != USER_ROLE.ROLE_RESTAURANT_OWNER) {
            throw new ApiException(HttpStatus.FORBIDDEN, "Bạn không có quyền sử dụng AI Copilot quản trị.");
        }
        requireRestaurantOwnerOrAdminById(jwt, restaurantId);
    }
}
