package com.helpdesk.controller;

import com.helpdesk.repository.CategoryRepository;
import com.helpdesk.repository.TicketRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class HealthController {
    
    private final TicketRepository ticketRepository;
    private final CategoryRepository categoryRepository;
    
    @Autowired
    public HealthController(TicketRepository ticketRepository, CategoryRepository categoryRepository) {
        this.ticketRepository = ticketRepository;
        this.categoryRepository = categoryRepository;
    }
    
    @GetMapping("/health")
    public ResponseEntity<Map<String, Object>> health() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("database", "connected");
        health.put("tickets_count", ticketRepository.count());
        health.put("categories_count", categoryRepository.count());
        return ResponseEntity.ok(health);
    }
}
