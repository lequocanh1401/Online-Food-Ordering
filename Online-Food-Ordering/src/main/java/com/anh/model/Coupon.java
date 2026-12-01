package com.anh.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
public class Coupon {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    private String code;
    private String discountType; // "PERCENTAGE" or "FLAT"
    private Long discountValue;
    private boolean active = true;

    private Long minimumOrderValue = 0L;

    // Trần giảm tối đa cho mã PERCENTAGE (null hoặc <= 0 là không giới hạn trần)
    private Long maxDiscountAmount;

    // Hạn sử dụng và giới hạn lượt dùng
    private LocalDateTime expirationDate;
    private Integer usageLimit;
    private Integer perUserLimit;
    private Integer usedCount = 0;

    @ManyToOne
    @JsonIgnoreProperties({"owner", "orders", "foods", "images"})
    private Restaurant restaurant;
}
