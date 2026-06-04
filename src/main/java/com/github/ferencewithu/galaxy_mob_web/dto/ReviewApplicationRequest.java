package com.github.ferencewithu.galaxy_mob_web.dto;

import lombok.Data;

@Data
public class ReviewApplicationRequest {
    private Long userId;
    private Integer subject;
    private Boolean approve;
}
