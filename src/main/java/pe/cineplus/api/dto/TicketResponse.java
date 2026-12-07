package pe.cineplus.api.dto;

import java.time.LocalDateTime;

public record TicketResponse(Long id, String ticketCode, String qrContent, String seatCode, String movieTitle,
                             String roomName, LocalDateTime startDateTime, String status, boolean used,
                             LocalDateTime issuedAt, LocalDateTime usedAt) {}