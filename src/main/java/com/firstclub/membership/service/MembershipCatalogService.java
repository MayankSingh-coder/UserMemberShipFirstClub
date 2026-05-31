package com.firstclub.membership.service;

import com.firstclub.membership.exception.NotFoundException;
import com.firstclub.membership.model.MembershipPlan;
import com.firstclub.membership.model.MembershipTier;
import com.firstclub.membership.repository.MembershipCatalogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MembershipCatalogService {

    private final MembershipCatalogRepository catalogRepository;

    public MembershipCatalogService(MembershipCatalogRepository catalogRepository) {
        this.catalogRepository = catalogRepository;
    }

    public List<MembershipPlan> getPlans() {
        return catalogRepository.findAllPlans();
    }

    public List<MembershipTier> getTiers() {
        return catalogRepository.findAllTiers();
    }

    public MembershipPlan savePlan(MembershipPlan plan) {
        if (plan == null || plan.price() == null || plan.price().signum() <= 0 || plan.duration() == null) {
            throw new IllegalArgumentException("plan duration and positive price are required");
        }
        MembershipPlan normalizedPlan = new MembershipPlan(
                normalize(plan.code(), "planCode"),
                normalizeDisplayName(plan.displayName()),
                plan.duration(),
                plan.price()
        );
        catalogRepository.savePlan(normalizedPlan);
        return normalizedPlan;
    }

    public MembershipTier saveTier(MembershipTier tier) {
        if (tier == null || tier.rank() <= 0 || tier.benefit() == null || tier.criteria() == null) {
            throw new IllegalArgumentException("tier rank, benefit and criteria are required");
        }
        MembershipTier normalizedTier = new MembershipTier(
                normalize(tier.code(), "tierCode"),
                normalizeDisplayName(tier.displayName()),
                tier.rank(),
                tier.benefit(),
                tier.criteria()
        );
        catalogRepository.saveTier(normalizedTier);
        return normalizedTier;
    }

    public MembershipPlan requirePlan(String planCode) {
        return catalogRepository.findPlan(normalize(planCode, "planCode"))
                .orElseThrow(() -> new NotFoundException("membership plan not found: " + planCode));
    }

    public MembershipTier requireTier(String tierCode) {
        return catalogRepository.findTier(normalize(tierCode, "tierCode"))
                .orElseThrow(() -> new NotFoundException("membership tier not found: " + tierCode));
    }

    private String normalize(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }
        return value.trim().toUpperCase();
    }

    private String normalizeDisplayName(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("displayName is required");
        }
        return value.trim();
    }
}
