package com.github.ferencewithu.galaxy_mob_web.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "subscribe_status")
public class SubscribeStatus {

    @Id
    private Long userId;

    @Column(nullable = false)
    private Integer validity;

    @Column(nullable = false)
    private Integer count;
}
