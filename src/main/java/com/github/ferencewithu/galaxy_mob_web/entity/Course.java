package com.github.ferencewithu.galaxy_mob_web.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "course")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long courseId;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private Integer time;

    @Column(nullable = false)
    private Integer location;

    @Column(nullable = false)
    private Integer subject;

    @Column(nullable = false)
    private Long id; // teacher.userId

    @Column(nullable = false)
    private Integer capacity;
}
