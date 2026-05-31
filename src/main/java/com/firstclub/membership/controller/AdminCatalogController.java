package com.firstclub.membership.controller;

import com.firstclub.membership.dto.PlanResponse;
import com.firstclub.membership.dto.SavePlanRequest;
import com.firstclub.membership.dto.SaveTierRequest;
import com.firstclub.membership.dto.TierResponse;
import com.firstclub.membership.service.MembershipCatalogService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin/membership")
public class AdminCatalogController {

    private final MembershipCatalogService catalogService;

    public AdminCatalogController(MembershipCatalogService catalogService) {
        this.catalogService = catalogService;
    }

    @PostMapping("/plans")
    public PlanResponse savePlan(@RequestBody SavePlanRequest request) {
        return PlanResponse.from(catalogService.savePlan(request.toDomain()));
    }

    @PostMapping("/tiers")
    public TierResponse saveTier(@RequestBody SaveTierRequest request) {
        return TierResponse.from(catalogService.saveTier(request.toDomain()));
    }
}
