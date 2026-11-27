package com.opportunitytracker.studentopportunitytracker.dto;

import com.opportunitytracker.studentopportunitytracker.entity.Application;
import com.opportunitytracker.studentopportunitytracker.entity.Opportunity;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class DeadlineItemResponse {

    private Long applicationId;
    private Long opportunityId;
    private String title;
    private String organization;
    private String type;
    private LocalDate deadline;
    private String status;
    private LocalDateTime lastUpdated;

    public static DeadlineItemResponse from(Application application) {
        Opportunity opportunity = application.getOpportunity();
        DeadlineItemResponse response = new DeadlineItemResponse();
        response.applicationId = application.getId();
        response.status = application.getStatus();
        response.lastUpdated = application.getUpdatedAt();
        if (opportunity != null) {
            response.opportunityId = opportunity.getId();
            response.title = opportunity.getTitle();
            response.organization = opportunity.getOrganization();
            response.type = opportunity.getType();
            response.deadline = opportunity.getDeadline();
        }
        return response;
    }

    public Long getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(Long applicationId) {
        this.applicationId = applicationId;
    }

    public Long getOpportunityId() {
        return opportunityId;
    }

    public void setOpportunityId(Long opportunityId) {
        this.opportunityId = opportunityId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getOrganization() {
        return organization;
    }

    public void setOrganization(String organization) {
        this.organization = organization;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getLastUpdated() {
        return lastUpdated;
    }

    public void setLastUpdated(LocalDateTime lastUpdated) {
        this.lastUpdated = lastUpdated;
    }
}
