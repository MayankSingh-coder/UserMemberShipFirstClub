package com.firstclub.membership.repository;

import com.firstclub.membership.model.MembershipPlan;
import com.firstclub.membership.model.MembershipTier;
import org.springframework.stereotype.Repository;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class MembershipCatalogRepository {

    private final Map<String, MembershipPlan> plansByCode = new ConcurrentHashMap<>();
    private final Map<String, MembershipTier> tiersByCode = new ConcurrentHashMap<>();

    public void savePlan(MembershipPlan plan) {
        plansByCode.put(plan.code(), plan);
    }

    public void saveTier(MembershipTier tier) {
        tiersByCode.put(tier.code(), tier);
    }

    public Optional<MembershipPlan> findPlan(String code) {
        return Optional.ofNullable(plansByCode.get(code));
    }

    public Optional<MembershipTier> findTier(String code) {
        return Optional.ofNullable(tiersByCode.get(code));
    }

    public List<MembershipPlan> findAllPlans() {
        return plansByCode.values().stream()
                .sorted(Comparator.comparing(plan -> plan.duration().months()))
                .toList();
    }

    public List<MembershipTier> findAllTiers() {
        return tiersByCode.values().stream()
                .sorted(Comparator.comparingInt(MembershipTier::rank))
                .toList();
    }

    public void clear() {
        plansByCode.clear();
        tiersByCode.clear();
    }
}
