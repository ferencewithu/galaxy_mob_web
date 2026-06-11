package com.github.ferencewithu.galaxy_mob_web.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "payment_order")
public class PaymentOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long orderId;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false, unique = true, length = 6)
    private String orderNo;

    @Column(nullable = false)
    private Integer packageType;

    @Column(nullable = false)
    private LocalDateTime time;

    @Column(nullable = false)
    private BigDecimal amount;

    private Integer payStatus;
}
