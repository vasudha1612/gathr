package com.ticketbooking.ticketbooking.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.ticketbooking.ticketbooking.dto.TicketResponse;
import com.ticketbooking.ticketbooking.entity.Registration;
import com.ticketbooking.ticketbooking.entity.Ticket;
import com.ticketbooking.ticketbooking.entity.TicketStatus;
import com.ticketbooking.ticketbooking.repository.TicketRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import com.ticketbooking.ticketbooking.dto.CheckInResponse;
import com.ticketbooking.ticketbooking.entity.Event;
import com.ticketbooking.ticketbooking.entity.EventStatus;
import java.time.LocalDateTime;
import com.ticketbooking.ticketbooking.repository.EventRepository;
import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.UUID;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;

    public TicketService(TicketRepository ticketRepository,EventRepository eventRepository) {
        this.ticketRepository = ticketRepository;
        this.eventRepository = eventRepository;
    }

    // Called from RegistrationService.register, inside the same transaction
    public void issueFor(Registration registration) {
        Ticket ticket = ticketRepository.findByRegistration_Id(registration.getId())
                .orElseGet(() -> {
                    Ticket t = new Ticket();
                    t.setCode(UUID.randomUUID().toString());   // random, unguessable
                    t.setUser(registration.getUser());
                    t.setEvent(registration.getEvent());
                    t.setRegistration(registration);
                    return t;
                });
        ticket.setStatus(TicketStatus.VALID);
        ticketRepository.save(ticket);
    }

    @Transactional
    public void cancelFor(Registration registration) {
        ticketRepository.findByRegistrationIdForUpdate(registration.getId())
                .ifPresent(ticket -> {
                    if (ticket.getStatus() == TicketStatus.CHECKED_IN) {
                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "You have already checked in, so this cannot be cancelled");
                    }

                    ticket.setStatus(TicketStatus.CANCELLED);
                    ticketRepository.save(ticket);
                });
    }


    @Transactional(readOnly = true)
    public List<TicketResponse> myTickets(Long userId) {
        return ticketRepository.findByUser_IdOrderByIssuedAtDesc(userId)
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public byte[] qrPng(Long ticketId, Long userId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .filter(t -> t.getUser().getId().equals(userId))   // only the owner
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Ticket not found"));
        try {
            BitMatrix matrix = new QRCodeWriter()
                    .encode(ticket.getCode(), BarcodeFormat.QR_CODE, 300, 300);
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            MatrixToImageWriter.writeToStream(matrix, "PNG", out);
            return out.toByteArray();
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not create QR code");
        }
    }
    @Transactional
    public CheckInResponse checkIn(String code, Long scannerId, boolean isAdmin){
        Ticket ticket = ticketRepository.findByCode(code.trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Invalid ticket"));

        Event event = eventRepository.findByIdForUpdate(ticket.getEvent().getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Event not found"));

        boolean ownsEvent = event.getOrganiser() != null
                && event.getOrganiser().getId().equals(scannerId);
        if (!ownsEvent && !isAdmin) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "This ticket is for an event you do not manage");
        }
        if (event.getStatus() == EventStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This event was cancelled");
        }
        if (ticket.getStatus() == TicketStatus.CANCELLED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This ticket was cancelled");
        }

        // One atomic update: only succeeds if the ticket is still VALID
        LocalDateTime now = LocalDateTime.now();
        int updated = ticketRepository.checkIn(
                ticket.getCode(), TicketStatus.VALID, TicketStatus.CHECKED_IN, now);
        if (updated == 0) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ticket already used");
        }
        return new CheckInResponse("Checked in", ticket.getUser().getName(),
                event.getName(), now);
    }

    private TicketResponse toResponse(Ticket t) {
        TicketStatus status = t.getStatus();
        if (status == TicketStatus.VALID && t.getEvent().getStatus() == EventStatus.CANCELLED) {
            status = TicketStatus.CANCELLED;   // the event was cancelled, so the ticket can no longer be used
        }
        return new TicketResponse(t.getId(), t.getCode(), t.getEvent().getId(),
                t.getEvent().getName(), status, t.getIssuedAt(), t.getCheckedInAt());
    }
}
