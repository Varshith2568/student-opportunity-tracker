package com.opportunitytracker.studentopportunitytracker.dto;

import com.opportunitytracker.studentopportunitytracker.entity.Opportunity;

public class RecommendationResponse {

    private Opportunity opportunity;
    private int matchPercent;

    public RecommendationResponse() {
    }

    public RecommendationResponse(Opportunity opportunity, int matchPercent) {
        this.opportunity = opportunity;
        this.matchPercent = matchPercent;
    }

    public Opportunity getOpportunity() {
        return opportunity;
    }

    public void setOpportunity(Opportunity opportunity) {
        this.opportunity = opportunity;
    }

    public int getMatchPercent() {
        return matchPercent;
    }

    public void setMatchPercent(int matchPercent) {
        this.matchPercent = matchPercent;
    }
}
