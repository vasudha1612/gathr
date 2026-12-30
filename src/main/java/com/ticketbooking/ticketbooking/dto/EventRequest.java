package com.ticketbooking.ticketbooking.dto;

import com.ticketbooking.ticketbooking.entity.EventCategory;
import com.ticketbooking.ticketbooking.entity.SeatingType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public class EventRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 100, message = "Name must be 3 to 100 characters")
    private String name;

    @NotBlank(message = "Venue is required")
    @Size(min = 3, max = 150, message = "Venue must be 3 to 150 characters")
    private String venue;

    @Size(max = 2000, message = "Description must be at most 2000 characters")
    private String description;

    @NotNull(message = "Category is required")
    private EventCategory category;

    @NotNull(message = "Start time is required")
    private LocalDateTime startTime;

    @NotNull(message = "End time is required")
    private LocalDateTime endTime;

    private LocalDateTime registrationDeadline;

    @Positive(message = "Capacity must be greater than zero")
    @jakarta.validation.constraints.Max(value = 100000, message = "Capacity cannot be more than 100000")
    private Integer capacity;

    private SeatingType seatingType;

    public EventRequest() {
    }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public EventCategory getCategory() { return category; }
    public void setCategory(EventCategory category) { this.category = category; }

    public LocalDateTime getStartTime() { return startTime; }
    public void setStartTime(LocalDateTime startTime) { this.startTime = startTime; }

    public LocalDateTime getEndTime() { return endTime; }
    public void setEndTime(LocalDateTime endTime) { this.endTime = endTime; }

    public LocalDateTime getRegistrationDeadline() { return registrationDeadline; }
    public void setRegistrationDeadline(LocalDateTime registrationDeadline) { this.registrationDeadline = registrationDeadline; }

    public Integer getCapacity() { return capacity; }
    public void setCapacity(Integer capacity) { this.capacity = capacity; }

    public SeatingType getSeatingType() { return seatingType; }
    public void setSeatingType(SeatingType seatingType) { this.seatingType = seatingType; }
}
