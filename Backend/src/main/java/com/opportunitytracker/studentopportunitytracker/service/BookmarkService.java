package com.opportunitytracker.studentopportunitytracker.service;

import com.opportunitytracker.studentopportunitytracker.dto.BookmarkRequest;
import com.opportunitytracker.studentopportunitytracker.entity.Bookmark;
import com.opportunitytracker.studentopportunitytracker.entity.Opportunity;
import com.opportunitytracker.studentopportunitytracker.entity.User;
import com.opportunitytracker.studentopportunitytracker.exception.BadRequestException;
import com.opportunitytracker.studentopportunitytracker.exception.ConflictException;
import com.opportunitytracker.studentopportunitytracker.exception.ResourceNotFoundException;
import com.opportunitytracker.studentopportunitytracker.repository.BookmarkRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
public class BookmarkService {

    private final BookmarkRepository bookmarkRepository;
    private final UserService userService;
    private final OpportunityService opportunityService;

    public BookmarkService(
            BookmarkRepository bookmarkRepository,
            UserService userService,
            OpportunityService opportunityService
    ) {
        this.bookmarkRepository = bookmarkRepository;
        this.userService = userService;
        this.opportunityService = opportunityService;
    }

    public Bookmark createBookmark(BookmarkRequest request) {
        if (request == null || request.getUserId() == null || request.getOpportunityId() == null) {
            throw new BadRequestException("User and opportunity are required.");
        }

        if (bookmarkRepository.existsByUserIdAndOpportunityId(request.getUserId(), request.getOpportunityId())) {
            throw new ConflictException("This opportunity is already bookmarked.");
        }

        User user = userService.getUserEntity(request.getUserId());
        Opportunity opportunity = opportunityService.getOpportunityById(request.getOpportunityId());
        return bookmarkRepository.save(new Bookmark(user, opportunity));
    }

    public List<Bookmark> getBookmarksByUser(Long userId) {
        userService.getUserEntity(userId);
        return bookmarkRepository.findByUserId(userId);
    }

    public void deleteBookmark(Long id) {
        Bookmark bookmark = bookmarkRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Bookmark not found."));
        bookmarkRepository.delete(bookmark);
    }

    public Map<String, Object> checkBookmark(Long userId, Long opportunityId) {
        if (userId == null || opportunityId == null) {
            throw new BadRequestException("User and opportunity are required.");
        }
        return bookmarkRepository.findByUserIdAndOpportunityId(userId, opportunityId)
                .map(bookmark -> Map.<String, Object>of(
                        "bookmarked", true,
                        "bookmarkId", bookmark.getId()
                ))
                .orElse(Map.of("bookmarked", false));
    }
}
