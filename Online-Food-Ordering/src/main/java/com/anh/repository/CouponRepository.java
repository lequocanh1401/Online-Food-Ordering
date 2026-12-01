package com.anh.repository;

import com.anh.model.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface CouponRepository extends JpaRepository<Coupon, Long> {
    List<Coupon> findByRestaurantId(Long restaurantId);
    Optional<Coupon> findByCodeAndRestaurantId(String code, Long restaurantId);
    Optional<Coupon> findByCodeAndRestaurantIsNull(String code);
    Optional<Coupon> findByCode(String code);
}
