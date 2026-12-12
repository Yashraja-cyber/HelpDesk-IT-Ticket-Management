package com.helpdesk.controller;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.Ticket.Priority;
import com.helpdesk.model.Ticket.Status;
import com.helpdesk.service.TicketService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/tickets")
public class TicketController {
    
    private final TicketService ticketService;
    
    @Autowired
    public TicketController(TicketService ticketService) {
        this.ticketService = ticketService;
    }
    
    @GetMapping
    public ResponseEntity<List<Ticket>> getAllTickets() {
        return ResponseEntity.ok(ticketService.getAllTickets());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Ticket> getTicketById(@PathVariable Long id) {
        return ticketService.getTicketById(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Ticket>> getTicketsByStatus(@PathVariable Status status) {
        return ResponseEntity.ok(ticketService.getTicketsByStatus(status));
    }
    
    @GetMapping("/priority/{priority}")
    public ResponseEntity<List<Ticket>> getTicketsByPriority(@PathVariable Priority priority) {
        return ResponseEntity.ok(ticketService.getTicketsByPriority(priority));
    }
    
    @GetMapping("/category/{categoryId}")
    public ResponseEntity<List<Ticket>> getTicketsByCategory(@PathVariable Long categoryId) {
        return ResponseEntity.ok(ticketService.getTicketsByCategory(categoryId));
    }
    
    @GetMapping("/overdue")
    public ResponseEntity<List<Ticket>> getOverdueTickets() {
        return ResponseEntity.ok(ticketService.getOverdueTickets());
    }
    
    @PostMapping
    public ResponseEntity<?> createTicket(@Valid @RequestBody Ticket ticket) {
        try {
            Ticket created = ticketService.createTicket(ticket);
            return ResponseEntity.status(HttpStatus.CREATED).body(created);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateTicket(@PathVariable Long id, 
                                           @Valid @RequestBody Ticket ticket) {
        try {
            Ticket updated = ticketService.updateTicket(id, ticket);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            if (e.getMessage().contains("not found")) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.badRequest().body(error);
        }
    }
    
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateTicketStatus(@PathVariable Long id, 
                                                 @RequestBody Status status) {
        if (status == null) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Status is required");
            return ResponseEntity.badRequest().body(error);
        }
        try {
            Ticket updated = ticketService.updateTicketStatus(id, status);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteTicket(@PathVariable Long id) {
        try {
            ticketService.deleteTicket(id);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }
    
    @GetMapping("/stats")
    public ResponseEntity<TicketStats> getTicketStats() {
        TicketStats stats = new TicketStats(
            ticketService.getTicketCountByStatus(Status.OPEN),
            ticketService.getTicketCountByStatus(Status.IN_PROGRESS),
            ticketService.getTicketCountByStatus(Status.RESOLVED),
            ticketService.getTicketCountByStatus(Status.CANCELLED)
        );
        return ResponseEntity.ok(stats);
    }
    
    // Inner class for stats response
    public static class TicketStats {
        private final long open;
        private final long inProgress;
        private final long resolved;
        private final long cancelled;
        
        public TicketStats(long open, long inProgress, long resolved, long cancelled) {
            this.open = open;
            this.inProgress = inProgress;
            this.resolved = resolved;
            this.cancelled = cancelled;
        }
        
        public long getOpen() { return open; }
        public long getInProgress() { return inProgress; }
        public long getResolved() { return resolved; }
        public long getCancelled() { return cancelled; }
    }
}
