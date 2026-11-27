package com.opportunitytracker.studentopportunitytracker.dto;

import com.opportunitytracker.studentopportunitytracker.entity.Opportunity;

import java.util.ArrayList;
import java.util.List;

public class DashboardResponse {

    private long totalOpportunities;
    private long bookmarkedCount;
    private long interestedCount;
    private long appliedCount;
    private long shortlistedCount;
    private long completedCount;
    private List<DeadlineItemResponse> upcomingDeadlines = new ArrayList<>();
    private List<Opportunity> closingSoon = new ArrayList<>();
    private List<Opportunity> recentOpportunities = new ArrayList<>();
    private List<RecommendationResponse> recommended = new ArrayList<>();

    public DashboardResponse() {
    }

    public long getTotalOpportunities() {
        return totalOpportunities;
    }

    public void setTotalOpportunities(long totalOpportunities) {
        this.totalOpportunities = totalOpportunities;
    }

    public long getBookmarkedCount() {
        return bookmarkedCount;
    }

    public void setBookmarkedCount(long bookmarkedCount) {
        this.bookmarkedCount = bookmarkedCount;
    }

    public long getInterestedCount() {
        return interestedCount;
    }

    public void setInterestedCount(long interestedCount) {
        this.interestedCount = interestedCount;
    }

    public long getAppliedCount() {
        return appliedCount;
    }

    public void setAppliedCount(long appliedCount) {
        this.appliedCount = appliedCount;
    }

    public long getShortlistedCount() {
        return shortlistedCount;
    }

    public void setShortlistedCount(long shortlistedCount) {
        this.shortlistedCount = shortlistedCount;
    }

    public long getCompletedCount() {
        return completedCount;
    }

    public void setCompletedCount(long completedCount) {
        this.completedCount = completedCount;
    }

    public List<DeadlineItemResponse> getUpcomingDeadlines() {
        return upcomingDeadlines;
    }

    public void setUpcomingDeadlines(List<DeadlineItemResponse> upcomingDeadlines) {
        this.upcomingDeadlines = upcomingDeadlines;
    }

    public List<Opportunity> getClosingSoon() {
        return closingSoon;
    }

    public void setClosingSoon(List<Opportunity> closingSoon) {
        this.closingSoon = closingSoon;
    }

    public List<Opportunity> getRecentOpportunities() {
        return recentOpportunities;
    }

    public void setRecentOpportunities(List<Opportunity> recentOpportunities) {
        this.recentOpportunities = recentOpportunities;
    }

    public List<RecommendationResponse> getRecommended() {
        return recommended;
    }

    public void setRecommended(List<RecommendationResponse> recommended) {
        this.recommended = recommended;
    }
}
