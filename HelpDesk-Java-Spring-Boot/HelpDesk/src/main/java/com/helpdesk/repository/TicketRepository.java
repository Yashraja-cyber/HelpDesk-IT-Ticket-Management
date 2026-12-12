package com.helpdesk.repository;

import com.helpdesk.model.Ticket;
import com.helpdesk.model.Ticket.Priority;
import com.helpdesk.model.Ticket.Status;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface TicketRepository extends JpaRepository<Ticket, Long> {
    
    List<Ticket> findByStatus(Status status);
    
    List<Ticket> findByPriority(Priority priority);
    
    List<Ticket> findByCategoryId(Long categoryId);
    
    List<Ticket> findByStatusAndPriority(Status status, Priority priority);
    
    @Query("SELECT t FROM Ticket t WHERE t.dueDate < :now AND t.status in :activeStatuses")
    List<Ticket> findOverdueTickets(@Param("now") LocalDateTime now, @Param("activeStatuses") List<Status> activeStatuses);
    
    @Query("SELECT t FROM Ticket t WHERE t.category.id = :categoryId")
    List<Ticket> findByCategory(@Param("categoryId") Long categoryId);
    
    long countByStatus(Status status);
}
