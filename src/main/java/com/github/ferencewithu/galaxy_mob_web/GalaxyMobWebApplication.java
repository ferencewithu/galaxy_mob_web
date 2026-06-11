package com.github.ferencewithu.galaxy_mob_web;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class GalaxyMobWebApplication {

    public static void main(String[] args) {
        SpringApplication.run(GalaxyMobWebApplication.class, args);
    }

}
