package com.github.ferencewithu.galaxy_mob_web.controller;

import com.github.ferencewithu.galaxy_mob_web.dto.*;
import com.github.ferencewithu.galaxy_mob_web.service.ShopService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ShopController {

    private final ShopService shopService;

    public ShopController(ShopService shopService) {
        this.shopService = shopService;
    }

    // POST /api/subscriptions/purchase
    @PostMapping("/subscriptions/purchase")
    public ResponseEntity<PurchaseResponse> purchase(
            @RequestHeader("Authorization") String authorization,
            @RequestBody PurchaseRequest request) {
        return ResponseEntity.ok(shopService.purchase(authorization, request));
    }

    // GET /api/subscriptions/mine
    @GetMapping("/subscriptions/mine")
    public ResponseEntity<SubscriptionStatusResponse> getMySubscription(
            @RequestHeader("Authorization") String authorization) {
        return ResponseEntity.ok(shopService.getMySubscription(authorization));
    }

    // GET /api/orders/mine?page=1&pageSize=20
    @GetMapping("/orders/mine")
    public ResponseEntity<OrderListResponse> getMyOrders(
            @RequestHeader("Authorization") String authorization,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int pageSize) {
        return ResponseEntity.ok(shopService.getMyOrders(authorization, page, pageSize));
    }
}
