package com.opportunitytracker.studentopportunitytracker.controller;

import com.opportunitytracker.studentopportunitytracker.entity.Opportunity;
import com.opportunitytracker.studentopportunitytracker.service.OpportunityService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/opportunities")
public class OpportunityController {

    private final OpportunityService opportunityService;

    public OpportunityController(OpportunityService opportunityService) {
        this.opportunityService = opportunityService;
    }

    @GetMapping
    public List<Opportunity> getOpportunities(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) String deadline,
            @RequestParam(required = false) String keyword
    ) {
        return opportunityService.getFilteredOpportunities(type, skill, deadline, keyword);
    }

    @GetMapping("/skills")
    public List<String> getSkills() {
        return opportunityService.getDistinctSkills();
    }

    @GetMapping("/search")
    public List<Opportunity> searchOpportunities(@RequestParam String keyword) {
        return opportunityService.searchOpportunities(keyword);
    }

    @GetMapping("/filter")
    public List<Opportunity> filterOpportunities(
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String skill,
            @RequestParam(required = false) String deadline
    ) {
        return opportunityService.getFilteredOpportunities(type, skill, deadline, null);
    }

    @GetMapping("/{id}")
    public ResponseEntity<Opportunity> getOpportunityById(@PathVariable Long id) {
        return ResponseEntity.ok(opportunityService.getOpportunityById(id));
    }

    @PostMapping
    public ResponseEntity<Opportunity> createOpportunity(@RequestBody Opportunity opportunity) {
        return ResponseEntity.status(HttpStatus.CREATED).body(opportunityService.createOpportunity(opportunity));
    }

    @PutMapping("/{id}")
    public ResponseEntity<Opportunity> updateOpportunity(
            @PathVariable Long id,
            @RequestBody Opportunity opportunity
    ) {
        return ResponseEntity.ok(opportunityService.updateOpportunity(id, opportunity));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOpportunity(@PathVariable Long id) {
        opportunityService.deleteOpportunity(id);
        return ResponseEntity.noContent().build();
    }
}
