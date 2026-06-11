package com.github.ferencewithu.galaxy_mob_web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TeacherApplicationItem {
    private Long userId;
    private String userNo;
    private String userName;
    private Integer subject;
    private String description;
}
