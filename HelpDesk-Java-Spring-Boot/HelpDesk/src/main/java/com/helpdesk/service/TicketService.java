package com.helpdesk.service;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.Ticket.Priority;
import com.helpdesk.model.Ticket.Status;
import com.helpdesk.model.Category;
import com.helpdesk.repository.TicketRepository;
import com.helpdesk.repository.CategoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class TicketService {
    
    private final TicketRepository ticketRepository;
    private final CategoryRepository categoryRepository;
    
    @Autowired
    public TicketService(TicketRepository ticketRepository, CategoryRepository categoryRepository) {
        this.ticketRepository = ticketRepository;
        this.categoryRepository = categoryRepository;
    }
    
    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }
    
    public Optional<Ticket> getTicketById(Long id) {
        return ticketRepository.findById(id);
    }
    
    public List<Ticket> getTicketsByStatus(Status status) {
        return ticketRepository.findByStatus(status);
    }
    
    public List<Ticket> getTicketsByPriority(Priority priority) {
        return ticketRepository.findByPriority(priority);
    }
    
    public List<Ticket> getTicketsByCategory(Long categoryId) {
        return ticketRepository.findByCategoryId(categoryId);
    }
    
    public List<Ticket> getOverdueTickets() {
        return ticketRepository.findOverdueTickets(LocalDateTime.now(), List.of(Status.OPEN, Status.IN_PROGRESS));
    }
    
    public Ticket createTicket(Ticket ticket) {
        ticket.setId(null);
        // Validate category if provided
        if (ticket.getCategory() != null && ticket.getCategory().getId() != null) {
            Category category = categoryRepository.findById(ticket.getCategory().getId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + ticket.getCategory().getId()));
            ticket.setCategory(category);
        } else {
            ticket.setCategory(null);
        }
        
        return ticketRepository.saveAndFlush(ticket);
    }
    
    public Ticket updateTicket(Long id, Ticket ticketDetails) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Ticket not found with id: " + id));
        
        // Update fields from the ticket form
        if (ticketDetails.getTitle() != null && !ticketDetails.getTitle().trim().isEmpty()) {
            ticket.setTitle(ticketDetails.getTitle());
        }
        if (ticketDetails.getReporter() != null) {
            ticket.setReporter(ticketDetails.getReporter());
        }
        ticket.setAssignee(ticketDetails.getAssignee());
        ticket.setDescription(ticketDetails.getDescription());
        if (ticketDetails.getPriority() != null) {
            ticket.setPriority(ticketDetails.getPriority());
        }
        if (ticketDetails.getStatus() != null) {
            ticket.setStatus(ticketDetails.getStatus());
        }
        ticket.setDueDate(ticketDetails.getDueDate());
        
        // Update category if provided
        if (ticketDetails.getCategory() != null && ticketDetails.getCategory().getId() != null) {
            Category category = categoryRepository.findById(ticketDetails.getCategory().getId())
                .orElseThrow(() -> new IllegalArgumentException("Category not found with id: " + ticketDetails.getCategory().getId()));
            ticket.setCategory(category);
        } else if (ticketDetails.getCategory() != null && ticketDetails.getCategory().getId() == null) {
            // Explicitly set to null if category object provided but id is null
            ticket.setCategory(null);
        }
        
        return ticketRepository.saveAndFlush(ticket);
    }
    
    public Ticket updateTicketStatus(Long id, Status status) {
        Ticket ticket = ticketRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Ticket not found with id: " + id));
        
        ticket.setStatus(status);
        return ticketRepository.saveAndFlush(ticket);
    }
    
    public void deleteTicket(Long id) {
        if (!ticketRepository.existsById(id)) {
            throw new IllegalArgumentException("Ticket not found with id: " + id);
        }
        ticketRepository.deleteById(id);
    }
    
    public long getTicketCountByStatus(Status status) {
        return ticketRepository.countByStatus(status);
    }
}
