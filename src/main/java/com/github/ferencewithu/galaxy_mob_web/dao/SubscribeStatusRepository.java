package com.github.ferencewithu.galaxy_mob_web.dao;

import com.github.ferencewithu.galaxy_mob_web.entity.SubscribeStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SubscribeStatusRepository extends JpaRepository<SubscribeStatus, Long> {

    Optional<SubscribeStatus> findByUserId(Long userId);
}
