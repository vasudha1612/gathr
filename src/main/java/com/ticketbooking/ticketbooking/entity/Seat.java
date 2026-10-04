package com.ticketbooking.ticketbooking.entity;

import jakarta.persistence.*;

@Entity
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String seatNumber;

    private boolean booked;

    @Version
    private Long version;

    @ManyToOne
    @JoinColumn(name="event_id")
    private Event event;


    public Seat() {
    }

    public Seat(String seatNumber, boolean booked,Event event) {
        this.seatNumber = seatNumber;
        this.booked = booked;
        this.event=event;
    }

    public Long getId() {
        return id;
    }

    public String getSeatNumber() {
        return seatNumber;
    }

    public boolean isBooked() {
        return booked;
    }
    public Event getEvent(){
        return event;
    }

    public void setSeatNumber(String seatNumber) {
        this.seatNumber = seatNumber;
    }

    public void setBooked(boolean booked) {
        this.booked = booked;
    }

    public void setEvent(Event event){
        this.event=event;
    }
}