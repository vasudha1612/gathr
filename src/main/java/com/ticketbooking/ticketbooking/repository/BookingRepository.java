package com.ticketbooking.ticketbooking.repository;

import com.ticketbooking.ticketbooking.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import jakarta.persistence.LockModeType;
import jakarta.persistence.QueryHint;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
long countBySeat_Id(Long seatId);
java.util.List<Booking> findByUser_IdOrderByBookingTimeDesc(Long userId);

@Lock(LockModeType.PESSIMISTIC_WRITE)
@QueryHints({
        @QueryHint(
                name = "jakarta.persistence.lock.timeout",
                value ="3000"
        )
})
    @Query("SELECT b FROM Booking b WHERE b.id = :bookingId")
    Optional<Booking> findByIdWithLock(
            @Param("bookingId") Long bookingId
);
}