package com.github.ferencewithu.galaxy_mob_web.service;

import com.github.ferencewithu.galaxy_mob_web.dao.PackagePlanRepository;
import com.github.ferencewithu.galaxy_mob_web.dao.PaymentOrderRepository;
import com.github.ferencewithu.galaxy_mob_web.dao.SubscribeStatusRepository;
import com.github.ferencewithu.galaxy_mob_web.dto.*;
import com.github.ferencewithu.galaxy_mob_web.entity.PackagePlan;
import com.github.ferencewithu.galaxy_mob_web.entity.PaymentOrder;
import com.github.ferencewithu.galaxy_mob_web.entity.SubscribeStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ShopService {

    private final PackagePlanRepository packagePlanRepo;
    private final PaymentOrderRepository paymentOrderRepo;
    private final SubscribeStatusRepository subscribeStatusRepo;
    private final AuthService authService;

    private static final DateTimeFormatter DT_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public ShopService(PackagePlanRepository packagePlanRepo, PaymentOrderRepository paymentOrderRepo,
                       SubscribeStatusRepository subscribeStatusRepo, AuthService authService) {
        this.packagePlanRepo = packagePlanRepo;
        this.paymentOrderRepo = paymentOrderRepo;
        this.subscribeStatusRepo = subscribeStatusRepo;
        this.authService = authService;
    }

    @Transactional
    public PurchaseResponse purchase(String authHeader, PurchaseRequest req) {
        long userId = authService.resolveUserId(authHeader);

        PackagePlan plan = packagePlanRepo.findById(req.getPackageType())
                .orElseThrow(() -> new IllegalArgumentException("Package not found"));

        LocalDateTime now = LocalDateTime.now();
        String orderNo = generateOrderNo(userId, now);

        PaymentOrder order = new PaymentOrder(null, userId, orderNo, plan.getType(),
                now, BigDecimal.valueOf(plan.getPrice()), 1);
        System.out.println(orderNo);
        order = paymentOrderRepo.save(order);

        // update subscribeStatus
        SubscribeStatus status = subscribeStatusRepo.findByUserId(userId)
                .orElse(new SubscribeStatus(userId, 0, 0));

        if (plan.getCount() != null) {
            // count-based plan: validity = max(current, new), count += plan.count
            status.setValidity(Math.max(status.getValidity(), plan.getValidity() != null ? plan.getValidity() : 0));
            status.setCount(status.getCount() + plan.getCount());
        } else {
            // time-based plan: validity accumulates, count unchanged
            status.setValidity(status.getValidity() + (plan.getValidity() != null ? plan.getValidity() : 0));
        }
        subscribeStatusRepo.save(status);

        return new PurchaseResponse(order.getOrderId(), order.getPackageType(),
                order.getTime().format(DT_FMT), plan.getPrice(), order.getPayStatus());
    }

    public SubscriptionStatusResponse getMySubscription(String authHeader) {
        long userId = authService.resolveUserId(authHeader);
        int userRole = authService.resolveUserRole(authHeader);
        if (userRole == 1) return new SubscriptionStatusResponse(-1, -1);
        SubscribeStatus status = subscribeStatusRepo.findByUserId(userId)
                .orElseThrow(() -> new IllegalStateException("No subscription record"));
        return new SubscriptionStatusResponse(status.getValidity(), status.getCount());
    }

    public OrderListResponse getMyOrders(String authHeader, int page, int pageSize) {
        long userId = authService.resolveUserId(authHeader);
        Page<PaymentOrder> pageResult = paymentOrderRepo.findByUserIdOrderByTimeDesc(
                userId, PageRequest.of(page - 1, pageSize));

        List<OrderDto> list = pageResult.getContent().stream().map(o -> new OrderDto(
                o.getOrderId(), o.getOrderNo(), o.getPackageType(),
                o.getTime().format(DT_FMT),
                o.getAmount().intValue(), o.getPayStatus()
        )).collect(Collectors.toList());

        return new OrderListResponse(pageResult.getTotalElements(), list);
    }

    private String generateOrderNo(long userId, LocalDateTime now) {
        int userPart = (int) (userId % 1000);
        int timePart = (int) (System.nanoTime() % 1000);
        return String.format("%03d%03d", userPart, timePart);
    }
}
