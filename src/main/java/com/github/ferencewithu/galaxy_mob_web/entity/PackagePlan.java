package com.github.ferencewithu.galaxy_mob_web.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "package_plan")
public class PackagePlan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer type;

    @Column(nullable = false)
    private Integer price;

    private Integer count;

    private Integer validity;
}
