package com.github.ferencewithu.galaxy_mob_web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class OrderListResponse {
    private Long total;
    private List<OrderDto> list;
}
