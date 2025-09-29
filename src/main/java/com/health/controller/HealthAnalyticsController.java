package com.health.controller;

import com.health.dto.HealthAnalyticsResponse;
import com.health.service.HealthAnalyticsService;
import com.health.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/health-analytics")
@CrossOrigin(origins = "*")
public class HealthAnalyticsController {

    @Autowired
    private HealthAnalyticsService analyticsService;

    @Autowired
    private UserService userService;

    // Web page for health analytics dashboard
    @GetMapping("")
    public String healthAnalyticsDashboard(HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        String userName = (String) session.getAttribute("userName");

        if (userId == null) {
            // Create demo user for testing
            userId = 1L;
            userName = "Demo User";
            session.setAttribute("userId", userId);
            session.setAttribute("userName", userName);
        }

        model.addAttribute("userId", userId);
        model.addAttribute("userName", userName);
        return "health-analytics";
    }

    // REST API endpoint for analytics data
    @GetMapping("/api/user/{userId}")
    @ResponseBody
    public HealthAnalyticsResponse getUserAnalytics(@PathVariable Long userId) {
        try {
            HealthAnalyticsResponse.AnalyticsData analyticsData = analyticsService.getUserAnalytics(userId);
            return HealthAnalyticsResponse.success("Analytics data retrieved successfully", analyticsData);
        } catch (Exception e) {
            return HealthAnalyticsResponse.error("Failed to retrieve analytics data: " + e.getMessage());
        }
    }

    // REST API endpoint for current user analytics
    @GetMapping("/api/current-user")
    @ResponseBody
    public HealthAnalyticsResponse getCurrentUserAnalytics(HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            if (userId == null) {
                return HealthAnalyticsResponse.error("User not logged in");
            }

            HealthAnalyticsResponse.AnalyticsData analyticsData = analyticsService.getUserAnalytics(userId);
            return HealthAnalyticsResponse.success("Analytics data retrieved successfully", analyticsData);
        } catch (Exception e) {
            return HealthAnalyticsResponse.error("Failed to retrieve analytics data: " + e.getMessage());
        }
    }

    // REST API endpoint for global statistics
    @GetMapping("/api/global-stats")
    @ResponseBody
    public HealthAnalyticsResponse getGlobalStatistics() {
        try {
            HealthAnalyticsResponse.AnalyticsData analyticsData = new HealthAnalyticsResponse.AnalyticsData();
            
            // Get global distribution data
            analyticsData.setAllergyDistribution(analyticsService.getAllergyDistribution());
            analyticsData.setChronicConditionDistribution(analyticsService.getChronicConditionDistribution());
            analyticsData.setBloodGroupDistribution(analyticsService.getBloodGroupDistribution());
            
            return HealthAnalyticsResponse.success("Global statistics retrieved successfully", analyticsData);
        } catch (Exception e) {
            return HealthAnalyticsResponse.error("Failed to retrieve global statistics: " + e.getMessage());
        }
    }
} 