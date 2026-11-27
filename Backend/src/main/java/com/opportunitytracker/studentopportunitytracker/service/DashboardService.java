package com.opportunitytracker.studentopportunitytracker.service;

import com.opportunitytracker.studentopportunitytracker.dto.AdminDashboardResponse;
import com.opportunitytracker.studentopportunitytracker.dto.DashboardResponse;
import com.opportunitytracker.studentopportunitytracker.dto.DeadlineItemResponse;
import com.opportunitytracker.studentopportunitytracker.dto.RecommendationResponse;
import com.opportunitytracker.studentopportunitytracker.entity.Opportunity;
import com.opportunitytracker.studentopportunitytracker.entity.User;
import com.opportunitytracker.studentopportunitytracker.repository.ApplicationRepository;
import com.opportunitytracker.studentopportunitytracker.repository.BookmarkRepository;
import com.opportunitytracker.studentopportunitytracker.repository.OpportunityRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final OpportunityRepository opportunityRepository;
    private final BookmarkRepository bookmarkRepository;
    private final ApplicationRepository applicationRepository;
    private final UserService userService;

    public DashboardService(
            OpportunityRepository opportunityRepository,
            BookmarkRepository bookmarkRepository,
            ApplicationRepository applicationRepository,
            UserService userService
    ) {
        this.opportunityRepository = opportunityRepository;
        this.bookmarkRepository = bookmarkRepository;
        this.applicationRepository = applicationRepository;
        this.userService = userService;
    }

    public DashboardResponse getDashboard(Long userId) {
        User user = userService.getUserEntity(userId);

        LocalDate today = LocalDate.now();
        List<Opportunity> catalog = opportunityRepository.findAll();

        List<Opportunity> closingSoon = catalog.stream()
                .filter(item -> item.getDeadline() != null)
                .filter(item -> !item.getDeadline().isBefore(today) && !item.getDeadline().isAfter(today.plusDays(7)))
                .sorted(Comparator.comparing(Opportunity::getDeadline))
                .toList();

        List<DeadlineItemResponse> upcomingDeadlines = applicationRepository.findByUserId(userId).stream()
                .filter(application -> application.getOpportunity() != null
                        && application.getOpportunity().getDeadline() != null
                        && !application.getOpportunity().getDeadline().isBefore(today))
                .sorted(Comparator.comparing(application -> application.getOpportunity().getDeadline()))
                .map(DeadlineItemResponse::from)
                .toList();

        List<Opportunity> recent = opportunityRepository.findTop6ByOrderByCreatedAtDesc();
        if (recent.isEmpty()) {
            recent = catalog.stream()
                    .sorted(Comparator.comparing(Opportunity::getId).reversed())
                    .limit(6)
                    .toList();
        }

        DashboardResponse response = new DashboardResponse();
        response.setTotalOpportunities(opportunityRepository.count());
        response.setBookmarkedCount(bookmarkRepository.countByUserId(userId));
        response.setInterestedCount(applicationRepository.countByUserIdAndStatus(userId, "INTERESTED"));
        response.setAppliedCount(applicationRepository.countByUserIdAndStatus(userId, "APPLIED"));
        response.setShortlistedCount(applicationRepository.countByUserIdAndStatus(userId, "SHORTLISTED"));
        response.setCompletedCount(applicationRepository.countByUserIdAndStatus(userId, "COMPLETED"));
        response.setUpcomingDeadlines(upcomingDeadlines);
        response.setClosingSoon(closingSoon);
        response.setRecentOpportunities(recent);
        response.setRecommended(buildRecommendations(user, catalog, today));
        return response;
    }

    public AdminDashboardResponse getAdminDashboard() {
        LocalDate today = LocalDate.now();
        LocalDateTime weekAgo = LocalDateTime.now().minusDays(7);

        AdminDashboardResponse response = new AdminDashboardResponse();
        response.setTotalOpportunities(opportunityRepository.count());
        response.setInternships(opportunityRepository.countByTypeIgnoreCase("INTERNSHIP"));
        response.setWorkshops(opportunityRepository.countByTypeIgnoreCase("WORKSHOP"));
        response.setHackathons(opportunityRepository.countByTypeIgnoreCase("HACKATHON"));
        response.setCertifications(opportunityRepository.countByTypeIgnoreCase("CERTIFICATION"));
        response.setCompetitions(opportunityRepository.countByTypeIgnoreCase("COMPETITION"));
        response.setRecentlyAddedCount(opportunityRepository.countByCreatedAtGreaterThanEqual(weekAgo));
        response.setClosingSoonCount(opportunityRepository.findAll().stream()
                .filter(item -> item.getDeadline() != null)
                .filter(item -> !item.getDeadline().isBefore(today) && !item.getDeadline().isAfter(today.plusDays(7)))
                .count());

        List<Opportunity> popular = bookmarkRepository.findMostBookmarked(PageRequest.of(0, 1));
        if (!popular.isEmpty()) {
            response.setMostBookmarkedTitle(popular.get(0).getTitle());
        }
        return response;
    }

    private List<RecommendationResponse> buildRecommendations(User user, List<Opportunity> catalog, LocalDate today) {
        Set<String> studentSkills = parseSkills(user.getSkills());
        if (studentSkills.isEmpty()) {
            return List.of();
        }

        return catalog.stream()
                .filter(item -> item.getDeadline() == null || !item.getDeadline().isBefore(today))
                .map(item -> {
                    Set<String> opportunitySkills = parseSkills(item.getSkills());
                    if (opportunitySkills.isEmpty()) {
                        return null;
                    }
                    long overlap = studentSkills.stream().filter(opportunitySkills::contains).count();
                    if (overlap == 0) {
                        return null;
                    }
                    int percent = (int) Math.round((overlap * 100.0) / studentSkills.size());
                    return new RecommendationResponse(item, percent);
                })
                .filter(Objects::nonNull)
                .sorted(Comparator
                        .comparingInt(RecommendationResponse::getMatchPercent).reversed()
                        .thenComparing(item -> item.getOpportunity().getDeadline(),
                                Comparator.nullsLast(Comparator.naturalOrder())))
                .limit(6)
                .toList();
    }

    private Set<String> parseSkills(String skills) {
        if (skills == null || skills.isBlank()) {
            return Set.of();
        }
        return Arrays.stream(skills.split(","))
                .map(token -> token.trim().toLowerCase(Locale.ROOT))
                .filter(token -> !token.isBlank())
                .collect(Collectors.toSet());
    }
}
