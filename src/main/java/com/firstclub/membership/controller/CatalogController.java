package com.firstclub.membership.controller;

import com.firstclub.membership.dto.PlanResponse;
import com.firstclub.membership.dto.TierResponse;
import com.firstclub.membership.service.MembershipCatalogService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/membership")
public class CatalogController {

    private final MembershipCatalogService catalogService;

    public CatalogController(MembershipCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @GetMapping("/plans")
    public List<PlanResponse> getPlans() {
        return catalogService.getPlans().stream().map(PlanResponse::from).toList();
    }

    @GetMapping("/tiers")
    public List<TierResponse> getTiers() {
        return catalogService.getTiers().stream().map(TierResponse::from).toList();
    }
}
