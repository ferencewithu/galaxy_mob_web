package com.github.ferencewithu.galaxy_mob_web.dto;

import lombok.Data;

@Data
public class AddCourseRequest {
    private String date;
    private Integer time;
    private Integer location;
    private Integer subject;
    private Long teacherId;
    private Integer capacity;
}
