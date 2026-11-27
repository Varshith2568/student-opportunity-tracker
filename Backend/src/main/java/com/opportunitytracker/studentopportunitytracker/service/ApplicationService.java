package com.opportunitytracker.studentopportunitytracker.service;

import com.opportunitytracker.studentopportunitytracker.dto.ApplicationRequest;
import com.opportunitytracker.studentopportunitytracker.entity.Application;
import com.opportunitytracker.studentopportunitytracker.entity.Opportunity;
import com.opportunitytracker.studentopportunitytracker.entity.User;
import com.opportunitytracker.studentopportunitytracker.exception.BadRequestException;
import com.opportunitytracker.studentopportunitytracker.exception.ConflictException;
import com.opportunitytracker.studentopportunitytracker.exception.ResourceNotFoundException;
import com.opportunitytracker.studentopportunitytracker.repository.ApplicationRepository;
import com.opportunitytracker.studentopportunitytracker.util.AppConstants;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final UserService userService;
    private final OpportunityService opportunityService;

    public ApplicationService(
            ApplicationRepository applicationRepository,
            UserService userService,
            OpportunityService opportunityService
    ) {
        this.applicationRepository = applicationRepository;
        this.userService = userService;
        this.opportunityService = opportunityService;
    }

    public Application createApplication(ApplicationRequest request) {
        if (request == null || request.getUserId() == null || request.getOpportunityId() == null) {
            throw new BadRequestException("User and opportunity are required.");
        }

        if (applicationRepository.existsByUserIdAndOpportunityId(request.getUserId(), request.getOpportunityId())) {
            throw new ConflictException("You are already tracking this opportunity.");
        }

        String status = request.getStatus() == null || request.getStatus().isBlank()
                ? "INTERESTED"
                : AppConstants.requireStatus(request.getStatus());

        User user = userService.getUserEntity(request.getUserId());
        Opportunity opportunity = opportunityService.getOpportunityById(request.getOpportunityId());
        return applicationRepository.save(new Application(user, opportunity, status));
    }

    public List<Application> getApplicationsByUser(Long userId) {
        userService.getUserEntity(userId);
        return applicationRepository.findByUserId(userId);
    }

    public Application updateStatus(Long id, String status) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));
        application.setStatus(AppConstants.requireStatus(status));
        return applicationRepository.save(application);
    }

    public void deleteApplication(Long id) {
        Application application = applicationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Application not found."));
        applicationRepository.delete(application);
    }

    public Application getByUserAndOpportunity(Long userId, Long opportunityId) {
        return applicationRepository.findByUserIdAndOpportunityId(userId, opportunityId).orElse(null);
    }
}
