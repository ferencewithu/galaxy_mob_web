package com.github.ferencewithu.galaxy_mob_web.dto;

import lombok.Data;

@Data
public class AddCourseRequest {
    private String date;       // YYYY-MM-DD
    private Integer time;
    private Integer location;
    private Integer subject;
    private Long id;           // teacher.userId
    private Integer capacity;
}
