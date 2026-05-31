package com.firstclub.membership.controller;

import com.firstclub.membership.dto.AddCohortRequest;
import com.firstclub.membership.dto.RecordOrderRequest;
import com.firstclub.membership.dto.UserActivityResponse;
import com.firstclub.membership.service.UserActivityService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users/{userId}")
public class UserActivityController {

    private final UserActivityService activityService;

    public UserActivityController(UserActivityService activityService) {
        this.activityService = activityService;
    }

    @GetMapping("/activity")
    public UserActivityResponse getActivity(@PathVariable String userId) {
        return UserActivityResponse.from(activityService.getActivity(userId));
    }

    @PostMapping("/orders")
    public UserActivityResponse recordOrder(@PathVariable String userId, @RequestBody RecordOrderRequest request) {
        return UserActivityResponse.from(activityService.recordOrder(userId, request.amount()));
    }

    @PostMapping("/cohorts")
    public UserActivityResponse addCohort(@PathVariable String userId, @RequestBody AddCohortRequest request) {
        return UserActivityResponse.from(activityService.addCohort(userId, request.cohort()));
    }
}
