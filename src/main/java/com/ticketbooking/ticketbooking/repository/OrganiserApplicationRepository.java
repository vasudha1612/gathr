
package com.ticketbooking.ticketbooking.repository;

import com.ticketbooking.ticketbooking.entity.ApplicationStatus;
import com.ticketbooking.ticketbooking.entity.OrganiserApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.List;

public interface OrganiserApplicationRepository
        extends JpaRepository<OrganiserApplication, Long> {

    boolean existsByUser_IdAndStatus(
            Long userId,
            ApplicationStatus status
    );

    List<OrganiserApplication> findByStatusOrderBySubmittedAtAsc(
            ApplicationStatus status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT a FROM OrganiserApplication a WHERE a.id = :id")
    Optional<OrganiserApplication> findByIdWithLock(@Param("id") Long id);
}
