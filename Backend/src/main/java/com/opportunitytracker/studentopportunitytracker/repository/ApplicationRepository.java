package com.opportunitytracker.studentopportunitytracker.repository;

import com.opportunitytracker.studentopportunitytracker.entity.Application;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByUserId(Long userId);

    List<Application> findByStatus(String status);

    boolean existsByUserIdAndOpportunityId(Long userId, Long opportunityId);

    Optional<Application> findByUserIdAndOpportunityId(Long userId, Long opportunityId);

    long countByUserIdAndStatus(Long userId, String status);

    void deleteByOpportunityId(Long opportunityId);
}
