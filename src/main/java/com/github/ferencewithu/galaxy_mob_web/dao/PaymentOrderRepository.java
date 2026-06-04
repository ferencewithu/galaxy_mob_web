package com.github.ferencewithu.galaxy_mob_web.dao;

import com.github.ferencewithu.galaxy_mob_web.entity.PaymentOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;

public interface PaymentOrderRepository extends JpaRepository<PaymentOrder, Long> {

    Page<PaymentOrder> findByUserIdOrderByTimeDesc(Long userId, Pageable pageable);

    List<PaymentOrder> findByPayStatus(Integer payStatus);

    long countByUserId(Long userId);

    @Query("SELECT COALESCE(SUM(o.amount), 0) FROM PaymentOrder o WHERE o.payStatus = 1")
    Long sumAmountWherePayStatus1();

    @Query("SELECT COALESCE(SUM(o.amount), 0) FROM PaymentOrder o WHERE o.payStatus = 1 AND o.time >= :since")
    Long sumAmountWherePayStatus1AndTimeAfter(LocalDateTime since);
}
