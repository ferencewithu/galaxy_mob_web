package com.github.ferencewithu.galaxy_mob_web.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CourseDto {
    private Long course_id;
    private String date;
    private Integer time;
    private Integer location;
    private Integer subject;
    private Long id;
    private Integer capacity;
    private Integer bookedCount;
    private Boolean booked;
    private String teacherName;
    private String teacherDescribe;
    private Boolean isPast;
}
