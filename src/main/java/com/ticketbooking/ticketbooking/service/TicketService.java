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

import java.io.ByteArrayOutputStream;
import java.util.List;
import java.util.UUID;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;

    public TicketService(TicketRepository ticketRepository) {
        this.ticketRepository = ticketRepository;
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

    // Called from RegistrationService.cancel
    public void cancelFor(Registration registration) {
        ticketRepository.findByRegistration_Id(registration.getId()).ifPresent(ticket -> {
            if (ticket.getStatus() == TicketStatus.CHECKED_IN) {
                throw new ResponseStatusException(HttpStatus.CONFLICT,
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

    private TicketResponse toResponse(Ticket t) {
        return new TicketResponse(t.getId(), t.getCode(), t.getEvent().getId(),
                t.getEvent().getName(), t.getStatus(), t.getIssuedAt(), t.getCheckedInAt());
    }
}