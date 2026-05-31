package com.firstclub.membership.config;

import com.firstclub.membership.model.Benefit;
import com.firstclub.membership.model.CriteriaMode;
import com.firstclub.membership.model.MembershipPlan;
import com.firstclub.membership.model.MembershipTier;
import com.firstclub.membership.model.PlanDuration;
import com.firstclub.membership.model.TierCriteria;
import com.firstclub.membership.repository.MembershipCatalogRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.util.Set;

@Component
public class MembershipCatalogSeeder implements CommandLineRunner {

    private final MembershipCatalogRepository catalogRepository;

    public MembershipCatalogSeeder(MembershipCatalogRepository catalogRepository) {
        this.catalogRepository = catalogRepository;
    }

    @Override
    public void run(String... args) {
        catalogRepository.savePlan(new MembershipPlan("MONTHLY", "Monthly", PlanDuration.MONTHLY, new BigDecimal("199.00")));
        catalogRepository.savePlan(new MembershipPlan("QUARTERLY", "Quarterly", PlanDuration.QUARTERLY, new BigDecimal("499.00")));
        catalogRepository.savePlan(new MembershipPlan("YEARLY", "Yearly", PlanDuration.YEARLY, new BigDecimal("1499.00")));

        catalogRepository.saveTier(new MembershipTier(
                "SILVER",
                "Silver",
                1,
                new Benefit(true, 5, true, false, false, 3, "SILVER5"),
                new TierCriteria(CriteriaMode.ALL, 0, BigDecimal.ZERO, Set.of())
        ));
        catalogRepository.saveTier(new MembershipTier(
                "GOLD",
                "Gold",
                2,
                new Benefit(true, 10, true, true, false, 2, "GOLD10"),
                new TierCriteria(CriteriaMode.ANY, 5, new BigDecimal("10000.00"), Set.of("FIRSTCLUB_GOLD"))
        ));
        catalogRepository.saveTier(new MembershipTier(
                "PLATINUM",
                "Platinum",
                3,
                new Benefit(true, 15, true, true, true, 1, "PLATINUM15"),
                new TierCriteria(CriteriaMode.ANY, 10, new BigDecimal("25000.00"), Set.of("VIP", "EMPLOYEE"))
        ));
    }
}
