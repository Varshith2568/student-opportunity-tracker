package com.opportunitytracker.studentopportunitytracker.controller;

import com.opportunitytracker.studentopportunitytracker.dto.BookmarkRequest;
import com.opportunitytracker.studentopportunitytracker.entity.Bookmark;
import com.opportunitytracker.studentopportunitytracker.service.BookmarkService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookmarks")
public class BookmarkController {

    private final BookmarkService bookmarkService;

    public BookmarkController(BookmarkService bookmarkService) {
        this.bookmarkService = bookmarkService;
    }

    @PostMapping
    public ResponseEntity<Bookmark> createBookmark(@RequestBody BookmarkRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookmarkService.createBookmark(request));
    }

    @GetMapping("/user/{userId}")
    public List<Bookmark> getBookmarksByUser(@PathVariable Long userId) {
        return bookmarkService.getBookmarksByUser(userId);
    }

    @GetMapping("/check")
    public Map<String, Object> checkBookmark(
            @RequestParam Long userId,
            @RequestParam Long opportunityId
    ) {
        return bookmarkService.checkBookmark(userId, opportunityId);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBookmark(@PathVariable Long id) {
        bookmarkService.deleteBookmark(id);
        return ResponseEntity.noContent().build();
    }
}
