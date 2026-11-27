package com.opportunitytracker.studentopportunitytracker.dto;

public class AdminDashboardResponse {

    private long totalOpportunities;
    private long internships;
    private long workshops;
    private long hackathons;
    private long certifications;
    private long competitions;
    private long recentlyAddedCount;
    private long closingSoonCount;
    private String mostBookmarkedTitle;

    public long getTotalOpportunities() {
        return totalOpportunities;
    }

    public void setTotalOpportunities(long totalOpportunities) {
        this.totalOpportunities = totalOpportunities;
    }

    public long getInternships() {
        return internships;
    }

    public void setInternships(long internships) {
        this.internships = internships;
    }

    public long getWorkshops() {
        return workshops;
    }

    public void setWorkshops(long workshops) {
        this.workshops = workshops;
    }

    public long getHackathons() {
        return hackathons;
    }

    public void setHackathons(long hackathons) {
        this.hackathons = hackathons;
    }

    public long getCertifications() {
        return certifications;
    }

    public void setCertifications(long certifications) {
        this.certifications = certifications;
    }

    public long getCompetitions() {
        return competitions;
    }

    public void setCompetitions(long competitions) {
        this.competitions = competitions;
    }

    public long getRecentlyAddedCount() {
        return recentlyAddedCount;
    }

    public void setRecentlyAddedCount(long recentlyAddedCount) {
        this.recentlyAddedCount = recentlyAddedCount;
    }

    public long getClosingSoonCount() {
        return closingSoonCount;
    }

    public void setClosingSoonCount(long closingSoonCount) {
        this.closingSoonCount = closingSoonCount;
    }

    public String getMostBookmarkedTitle() {
        return mostBookmarkedTitle;
    }

    public void setMostBookmarkedTitle(String mostBookmarkedTitle) {
        this.mostBookmarkedTitle = mostBookmarkedTitle;
    }
}
