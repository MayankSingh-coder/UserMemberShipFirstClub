package com.firstclub.membership.controller;

import com.firstclub.membership.dto.ChangePlanRequest;
import com.firstclub.membership.dto.ChangeTierRequest;
import com.firstclub.membership.dto.SubscribeRequest;
import com.firstclub.membership.dto.SubscriptionResponse;
import com.firstclub.membership.dto.TierResponse;
import com.firstclub.membership.service.SubscriptionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/{userId}/membership")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping("/subscription")
    @ResponseStatus(HttpStatus.CREATED)
    public SubscriptionResponse subscribe(@PathVariable String userId, @RequestBody SubscribeRequest request) {
        return SubscriptionResponse.from(subscriptionService.subscribe(userId, request.planCode(), request.tierCode()));
    }

    @GetMapping("/subscription")
    public SubscriptionResponse getCurrentSubscription(@PathVariable String userId) {
        return SubscriptionResponse.from(subscriptionService.getCurrentSubscription(userId));
    }

    @PutMapping("/subscription/plan")
    public SubscriptionResponse changePlan(@PathVariable String userId, @RequestBody ChangePlanRequest request) {
        return SubscriptionResponse.from(subscriptionService.changePlan(userId, request.planCode()));
    }

    @PutMapping("/subscription/tier")
    public SubscriptionResponse changeTier(@PathVariable String userId, @RequestBody ChangeTierRequest request) {
        return SubscriptionResponse.from(subscriptionService.changeTier(userId, request.tierCode()));
    }

    @PutMapping("/subscription/tier/upgrade")
    public SubscriptionResponse upgradeTier(@PathVariable String userId, @RequestBody ChangeTierRequest request) {
        return SubscriptionResponse.from(subscriptionService.upgradeTier(userId, request.tierCode()));
    }

    @PutMapping("/subscription/tier/downgrade")
    public SubscriptionResponse downgradeTier(@PathVariable String userId, @RequestBody ChangeTierRequest request) {
        return SubscriptionResponse.from(subscriptionService.downgradeTier(userId, request.tierCode()));
    }

    @DeleteMapping("/subscription")
    public SubscriptionResponse cancel(@PathVariable String userId) {
        return SubscriptionResponse.from(subscriptionService.cancel(userId));
    }

    @GetMapping("/eligible-tier")
    public TierResponse evaluateTier(@PathVariable String userId) {
        return TierResponse.from(subscriptionService.evaluateEligibleTier(userId));
    }
}
