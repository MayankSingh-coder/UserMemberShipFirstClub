package com.firstclub.membership.controller;

import com.firstclub.membership.config.MembershipCatalogSeeder;
import com.firstclub.membership.repository.MembershipCatalogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class MembershipApiTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MembershipCatalogRepository catalogRepository;

    @Autowired
    private MembershipCatalogSeeder catalogSeeder;

    @BeforeEach
    void setUp() throws Exception {
        catalogRepository.clear();
        catalogSeeder.run();
    }

    @Test
    void returnsPlansAndTiers() throws Exception {
        mockMvc.perform(get("/api/membership/plans"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].code").value("MONTHLY"));

        mockMvc.perform(get("/api/membership/tiers"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].code").value("SILVER"));
    }

    @Test
    void supportsSubscriptionLifecycle() throws Exception {
        String userId = "api-user-lifecycle";

        mockMvc.perform(post("/api/users/{userId}/membership/subscription", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "planCode": "MONTHLY",
                                  "tierCode": "SILVER"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.userId").value(userId))
                .andExpect(jsonPath("$.planCode").value("MONTHLY"))
                .andExpect(jsonPath("$.tierCode").value("SILVER"))
                .andExpect(jsonPath("$.status").value("ACTIVE"));

        mockMvc.perform(put("/api/users/{userId}/membership/subscription/plan", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "planCode": "YEARLY"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.planCode").value("YEARLY"));

        mockMvc.perform(delete("/api/users/{userId}/membership/subscription", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELLED"));
    }

    @Test
    void rejectsTierUpgradeWhenUserIsNotEligible() throws Exception {
        String userId = "api-user-ineligible";

        mockMvc.perform(post("/api/users/{userId}/membership/subscription", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "planCode": "MONTHLY",
                                  "tierCode": "GOLD"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value("user is eligible only up to SILVER, requested GOLD"));
    }

    @Test
    void allowsGoldTierAfterUserMeetsOrderCriteria() throws Exception {
        String userId = "api-user-gold";
        mockMvc.perform(post("/api/users/{userId}/membership/subscription", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "planCode": "QUARTERLY",
                                  "tierCode": "SILVER"
                                }
                                """))
                .andExpect(status().isCreated());

        for (int index = 0; index < 5; index++) {
            mockMvc.perform(post("/api/users/{userId}/orders", userId)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("""
                                    {
                                      "amount": 100
                                    }
                                    """))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(get("/api/users/{userId}/membership/eligible-tier", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("GOLD"));

        mockMvc.perform(put("/api/users/{userId}/membership/subscription/tier/upgrade", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tierCode": "GOLD"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tierCode").value("GOLD"));

        mockMvc.perform(put("/api/users/{userId}/membership/subscription/tier/downgrade", userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "tierCode": "SILVER"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.tierCode").value("SILVER"));
    }

    @Test
    void configuresNewTierThroughAdminApi() throws Exception {
        mockMvc.perform(post("/api/admin/membership/tiers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "code": "DIAMOND",
                                  "displayName": "Diamond",
                                  "rank": 4,
                                  "benefit": {
                                    "freeDelivery": true,
                                    "itemDiscountPercentage": 20,
                                    "exclusiveDeals": true,
                                    "earlySaleAccess": true,
                                    "prioritySupport": true,
                                    "deliverySpeedRank": 1,
                                    "couponCode": "DIAMOND20"
                                  },
                                  "criteria": {
                                    "mode": "ANY",
                                    "minMonthlyOrders": 20,
                                    "minMonthlyOrderValue": 50000,
                                    "eligibleCohorts": ["DIAMOND"]
                                  }
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("DIAMOND"))
                .andExpect(jsonPath("$.benefit.itemDiscountPercentage").value(20))
                .andExpect(jsonPath("$.criteria.mode").value("ANY"));
    }
}
