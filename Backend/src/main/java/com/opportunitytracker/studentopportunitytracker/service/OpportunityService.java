package com.opportunitytracker.studentopportunitytracker.service;

import com.opportunitytracker.studentopportunitytracker.entity.Opportunity;
import com.opportunitytracker.studentopportunitytracker.exception.BadRequestException;
import com.opportunitytracker.studentopportunitytracker.exception.ResourceNotFoundException;
import com.opportunitytracker.studentopportunitytracker.repository.ApplicationRepository;
import com.opportunitytracker.studentopportunitytracker.repository.BookmarkRepository;
import com.opportunitytracker.studentopportunitytracker.repository.OpportunityRepository;
import com.opportunitytracker.studentopportunitytracker.util.AppConstants;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

@Service
public class OpportunityService {

    private final OpportunityRepository opportunityRepository;
    private final BookmarkRepository bookmarkRepository;
    private final ApplicationRepository applicationRepository;

    public OpportunityService(
            OpportunityRepository opportunityRepository,
            BookmarkRepository bookmarkRepository,
            ApplicationRepository applicationRepository
    ) {
        this.opportunityRepository = opportunityRepository;
        this.bookmarkRepository = bookmarkRepository;
        this.applicationRepository = applicationRepository;
    }

    public List<Opportunity> getAllOpportunities() {
        return opportunityRepository.findAll();
    }

    public List<Opportunity> getFilteredOpportunities(String type, String skill, String deadline, String keyword) {
        List<Opportunity> results;

        if (keyword != null && !keyword.isBlank()) {
            results = opportunityRepository.searchByKeyword(keyword.trim());
        } else {
            results = opportunityRepository.findAll();
        }

        if (type != null && !type.isBlank() && !"ALL".equalsIgnoreCase(type)) {
            String normalizedType = AppConstants.requireType(type);
            results = results.stream()
                    .filter(item -> normalizedType.equalsIgnoreCase(item.getType()))
                    .toList();
        }

        if (skill != null && !skill.isBlank()) {
            String skillNeedle = skill.trim().toLowerCase(Locale.ROOT);
            results = results.stream()
                    .filter(item -> item.getSkills() != null
                            && item.getSkills().toLowerCase(Locale.ROOT).contains(skillNeedle))
                    .toList();
        }

        String deadlineFilter = AppConstants.normalizeDeadlineFilter(deadline);
        LocalDate today = LocalDate.now();
        results = results.stream()
                .filter(item -> matchesDeadline(item.getDeadline(), deadlineFilter, today))
                .toList();

        return results;
    }

    public Opportunity getOpportunityById(Long id) {
        return opportunityRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Opportunity not found."));
    }

    public Opportunity createOpportunity(Opportunity opportunity) {
        validateOpportunity(opportunity);
        opportunity.setTitle(opportunity.getTitle().trim());
        opportunity.setOrganization(opportunity.getOrganization().trim());
        opportunity.setDescription(opportunity.getDescription().trim());
        opportunity.setType(AppConstants.requireType(opportunity.getType()));
        if (opportunity.getApplicationLink() != null) {
            opportunity.setApplicationLink(opportunity.getApplicationLink().trim());
        }
        return opportunityRepository.save(opportunity);
    }

    public Opportunity updateOpportunity(Long id, Opportunity updatedOpportunity) {
        Opportunity opportunity = getOpportunityById(id);
        validateOpportunity(updatedOpportunity);

        opportunity.setTitle(updatedOpportunity.getTitle().trim());
        opportunity.setOrganization(updatedOpportunity.getOrganization().trim());
        opportunity.setDescription(updatedOpportunity.getDescription().trim());
        opportunity.setType(AppConstants.requireType(updatedOpportunity.getType()));
        opportunity.setSkills(updatedOpportunity.getSkills());
        opportunity.setDeadline(updatedOpportunity.getDeadline());
        opportunity.setApplicationLink(updatedOpportunity.getApplicationLink() == null
                ? null
                : updatedOpportunity.getApplicationLink().trim());

        return opportunityRepository.save(opportunity);
    }

    @Transactional
    public void deleteOpportunity(Long id) {
        Opportunity opportunity = getOpportunityById(id);
        bookmarkRepository.deleteByOpportunityId(opportunity.getId());
        applicationRepository.deleteByOpportunityId(opportunity.getId());
        opportunityRepository.delete(opportunity);
    }

    public List<Opportunity> searchOpportunities(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return opportunityRepository.findAll();
        }
        return opportunityRepository.searchByKeyword(keyword.trim());
    }

    public List<Opportunity> filterByType(String type) {
        if (type == null || type.isBlank() || "ALL".equalsIgnoreCase(type)) {
            return opportunityRepository.findAll();
        }
        return opportunityRepository.findByTypeIgnoreCase(AppConstants.requireType(type));
    }

    private void validateOpportunity(Opportunity opportunity) {
        if (opportunity == null) {
            throw new BadRequestException("Opportunity details are required.");
        }
        if (opportunity.getTitle() == null || opportunity.getTitle().isBlank()) {
            throw new BadRequestException("Opportunity title cannot be empty.");
        }
        if (opportunity.getOrganization() == null || opportunity.getOrganization().isBlank()) {
            throw new BadRequestException("Organization cannot be empty.");
        }
        if (opportunity.getDescription() == null || opportunity.getDescription().isBlank()) {
            throw new BadRequestException("Description is required.");
        }
        if (opportunity.getDeadline() == null) {
            throw new BadRequestException("Deadline is required.");
        }
        AppConstants.requireType(opportunity.getType());
        validateApplicationLink(opportunity.getApplicationLink());
    }

    private void validateApplicationLink(String applicationLink) {
        if (applicationLink == null || applicationLink.isBlank()) {
            return;
        }
        String trimmed = applicationLink.trim();
        String lower = trimmed.toLowerCase(Locale.ROOT);
        if (!lower.startsWith("http://") && !lower.startsWith("https://")) {
            throw new BadRequestException("Application link must be a valid URL.");
        }
    }

    public List<String> getDistinctSkills() {
        return opportunityRepository.findAll().stream()
                .map(Opportunity::getSkills)
                .filter(skills -> skills != null && !skills.isBlank())
                .flatMap(skills -> Arrays.stream(skills.split(",")))
                .map(String::trim)
                .filter(skill -> !skill.isBlank())
                .distinct()
                .sorted(String.CASE_INSENSITIVE_ORDER)
                .toList();
    }

    private boolean matchesDeadline(LocalDate deadline, String filter, LocalDate today) {
        if (deadline == null) {
            return false;
        }
        return switch (filter) {
            case "NEXT_7_DAYS" -> !deadline.isBefore(today) && !deadline.isAfter(today.plusDays(7));
            case "NEXT_30_DAYS" -> !deadline.isBefore(today) && !deadline.isAfter(today.plusDays(30));
            case "LATER" -> deadline.isAfter(today.plusDays(30));
            case "EXPIRED" -> deadline.isBefore(today);
            default -> true;
        };
    }
}
