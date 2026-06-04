package com.github.ferencewithu.galaxy_mob_web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class RevenueResponse {
    private Long totalRevenue;
    private Long totalRevenueClean;
    private Long todayRevenue;
    private Long todayRevenueClean;
}
