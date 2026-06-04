package com.github.ferencewithu.galaxy_mob_web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PurchaseResponse {
    private Long orderId;
    private Integer packageType;
    private String time;
    private Integer amount;
    private Integer pay_status;
}
