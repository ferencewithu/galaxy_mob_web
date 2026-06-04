package com.github.ferencewithu.galaxy_mob_web.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "account")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userId;

    @Column(nullable = false, unique = true, length = 8)
    private String userNo;

    @Column(nullable = false, unique = true)
    private String userName;

    @Column(nullable = false)
    private String userPwd;

    @Column(nullable = false)
    private Integer userRole;
}
