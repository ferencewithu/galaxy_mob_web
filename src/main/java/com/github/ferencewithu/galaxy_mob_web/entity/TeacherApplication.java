package com.github.ferencewithu.galaxy_mob_web.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "teacher_application")
public class TeacherApplication {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private Long userId;

    // 0=pending, 1=approved, 2=rejected
    @Column(nullable = false)
    private Integer status;

    private Integer subject;

    @Column(length = 500)
    private String description;
}
