package com.github.ferencewithu.galaxy_mob_web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginResponse {
    private String token;
    private Long userId;
    private String userNo;
    private String userName;
    private Integer userRole;
}
