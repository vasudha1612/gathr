package com.ticketbooking.ticketbooking.repository;
import com.ticketbooking.ticketbooking.entity.RegistrationStatus;
import com.ticketbooking.ticketbooking.entity.Registration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface RegistrationRepository extends JpaRepository<Registration,Long> {

    long countByEvent_IdAndStatus(Long eventId, RegistrationStatus status);

    Optional<Registration> findByUser_IdAndEvent_Id(Long userId, Long eventId);

    List<Registration> findByUser_IdOrderByCreatedAtDesc(Long userId);
}
