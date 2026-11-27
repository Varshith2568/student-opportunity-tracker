package com.opportunitytracker.studentopportunitytracker.repository;

import com.opportunitytracker.studentopportunitytracker.entity.Bookmark;
import com.opportunitytracker.studentopportunitytracker.entity.Opportunity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface BookmarkRepository extends JpaRepository<Bookmark, Long> {

    List<Bookmark> findByUserId(Long userId);

    boolean existsByUserIdAndOpportunityId(Long userId, Long opportunityId);

    Optional<Bookmark> findByUserIdAndOpportunityId(Long userId, Long opportunityId);

    long countByUserId(Long userId);

    long countByOpportunityId(Long opportunityId);

    void deleteByOpportunityId(Long opportunityId);

    @Query("""
            SELECT b.opportunity
            FROM Bookmark b
            GROUP BY b.opportunity
            ORDER BY COUNT(b) DESC
            """)
    List<Opportunity> findMostBookmarked(Pageable pageable);
}
