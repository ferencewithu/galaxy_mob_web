package com.github.ferencewithu.galaxy_mob_web.dto;

import lombok.Data;

@Data
public class LoginRequest {
    private String userName;
    private String userPwd;
    private Boolean isAdmin;
}
