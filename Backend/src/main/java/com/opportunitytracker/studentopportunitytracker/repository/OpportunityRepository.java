package com.opportunitytracker.studentopportunitytracker.repository;

import com.opportunitytracker.studentopportunitytracker.entity.Opportunity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface OpportunityRepository extends JpaRepository<Opportunity, Long> {

    List<Opportunity> findByTypeIgnoreCase(String type);

    List<Opportunity> findBySkillsContainingIgnoreCase(String skill);

    List<Opportunity> findByTitleContainingIgnoreCase(String title);

    long countByTypeIgnoreCase(String type);

    long countByCreatedAtGreaterThanEqual(LocalDateTime since);

    List<Opportunity> findTop6ByOrderByCreatedAtDesc();

    List<Opportunity> findByCreatedAtIsNull();

    @Query("""
            SELECT o FROM Opportunity o
            WHERE LOWER(o.title) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(o.organization) LIKE LOWER(CONCAT('%', :keyword, '%'))
               OR LOWER(COALESCE(o.skills, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))
            """)
    List<Opportunity> searchByKeyword(@Param("keyword") String keyword);
}
