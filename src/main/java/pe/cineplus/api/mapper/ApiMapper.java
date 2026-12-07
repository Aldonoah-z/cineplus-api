package pe.cineplus.api.mapper;

import pe.cineplus.api.dto.*;
import pe.cineplus.api.entity.*;

public final class ApiMapper {
    private ApiMapper() {}

    public static UserResponse toResponse(AppUser u) {
        return new UserResponse(u.getId(), u.getName(), u.getDni(), u.getEmail(), u.getPhone(), u.getRole(), u.isActive());
    }

    public static GenreResponse toResponse(Genre g) {
        return new GenreResponse(g.getId(), g.getName(), g.getDescription(), g.isActive());
    }

    public static MovieResponse toResponse(Movie m) {
        return new MovieResponse(m.getId(), m.getTitle(), m.getSynopsis(), m.getDuration(), m.getClassification(),
                m.getReleaseDate(), m.getPosterUrl(), m.getStatus(), m.getGenre().getId(), m.getGenre().getName());
    }

    public static RoomResponse toResponse(CinemaRoom r) {
        return new RoomResponse(r.getId(), r.getName(), r.getRoomType(), r.getTotalRows(), r.getSeatsPerRow(),
                r.getCapacity(), r.isActive());
    }

    public static SeatResponse toResponse(Seat s, boolean occupied) {
        return new SeatResponse(s.getId(), s.getRowLabel(), s.getSeatNumber(), s.getSeatCode(), occupied);
    }

    public static ShowtimeResponse toResponse(Showtime s, int availableSeats) {
        return new ShowtimeResponse(s.getId(), s.getMovie().getId(), s.getMovie().getTitle(), s.getRoom().getId(),
                s.getRoom().getName(), s.getStartDateTime(), s.getEndDateTime(), s.getPrice(), s.getFormat(),
                s.getStatus(), availableSeats);
    }

    public static ReservationResponse toResponse(Reservation r) {
        var seats = r.getDetails().stream().map(d -> d.getSeat().getSeatCode()).sorted().toList();
        Showtime s = r.getShowtime();
        return new ReservationResponse(r.getId(), r.getReservationCode(), r.getUser().getId(), r.getUser().getName(),
                r.getUser().getDni(), s.getId(), s.getMovie().getTitle(), s.getRoom().getName(), s.getStartDateTime(),
                seats, r.getTotalAmount(), r.getStatus(), r.getReservationDate(), r.getExpirationDate());
    }

    public static PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(p.getId(), p.getReservation().getId(), p.getPaymentDate(), p.getAmount(),
                p.getMethod(), p.getStatus(), p.getTransactionCode());
    }

    public static TicketResponse toResponse(Ticket t) {
        ReservationDetail d = t.getDetail();
        Showtime s = d.getShowtime();
        return new TicketResponse(t.getId(), t.getTicketCode(), t.getQrContent(), d.getSeat().getSeatCode(),
                s.getMovie().getTitle(), s.getRoom().getName(), s.getStartDateTime(), t.getStatus(), t.isUsed(),
                t.getIssuedAt(), t.getUsedAt());
    }

    public static ProductResponse toResponse(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getDescription(), p.getCategory(), p.getPrice(),
                p.getStock(), p.isActive());
    }
}