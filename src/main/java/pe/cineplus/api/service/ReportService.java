package pe.cineplus.api.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cineplus.api.dto.ReportDtos.*;
import pe.cineplus.api.entity.Reservation;
import pe.cineplus.api.entity.Showtime;
import pe.cineplus.api.repository.CinemaRoomRepository;
import pe.cineplus.api.repository.ReservationDetailRepository;
import pe.cineplus.api.repository.ReservationRepository;
import pe.cineplus.api.repository.ShowtimeRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;

@Service
public class ReportService {
    private final ReservationRepository reservations;
    private final ShowtimeRepository showtimes;
    private final ReservationDetailRepository details;
    private final CinemaRoomRepository rooms;

    public ReportService(ReservationRepository reservations, ShowtimeRepository showtimes,
                         ReservationDetailRepository details, CinemaRoomRepository rooms) {
        this.reservations = reservations; this.showtimes = showtimes; this.details = details; this.rooms = rooms;
    }

    @Transactional(readOnly = true)
    public SalesReport sales(LocalDate from, LocalDate to) {
        List<Reservation> list = confirmed(from, to);
        long tickets = list.stream().mapToLong(r -> r.getDetails().size()).sum();
        BigDecimal revenue = list.stream().map(Reservation::getTotalAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        return new SalesReport(tickets, list.size(), revenue);
    }

    @Transactional(readOnly = true)
    public List<RevenuePoint> revenue(LocalDate from, LocalDate to, String period) {
        Map<String, BigDecimal> grouped = new TreeMap<>();
        for (Reservation r : confirmed(from, to)) {
            LocalDate d = r.getReservationDate().toLocalDate();
            String key = "MONTH".equalsIgnoreCase(period) ? YearMonth.from(d).toString() : d.toString();
            grouped.merge(key, r.getTotalAmount(), BigDecimal::add);
        }
        return grouped.entrySet().stream().map(e -> new RevenuePoint(e.getKey(), e.getValue())).toList();
    }

    @Transactional(readOnly = true)
    public List<PopularMovie> popular(LocalDate from, LocalDate to, int limit) {
        Map<String, long[]> tickets = new HashMap<>();
        Map<String, BigDecimal> money = new HashMap<>();
        for (Reservation r : confirmed(from, to)) {
            String title = r.getShowtime().getMovie().getTitle();
            tickets.computeIfAbsent(title, k -> new long[1])[0] += r.getDetails().size();
            money.merge(title, r.getTotalAmount(), BigDecimal::add);
        }
        return tickets.entrySet().stream()
                .map(e -> new PopularMovie(e.getKey(), e.getValue()[0], money.get(e.getKey())))
                .sorted(Comparator.comparingLong(PopularMovie::tickets).reversed())
                .limit(limit).toList();
    }

    @Transactional(readOnly = true)
    public List<RoomOccupancy> occupancy() {
        List<RoomOccupancy> out = new ArrayList<>();
        for (var room : rooms.findAll()) {
            List<Showtime> list = showtimes.findAll().stream()
                    .filter(s -> s.getRoom().getId().equals(room.getId()) && "PROGRAMADA".equals(s.getStatus())).toList();
            long capacity = (long) room.getCapacity() * list.size();
            long sold = list.stream().mapToLong(s -> details.countTaken(s.getId())).sum();
            out.add(new RoomOccupancy(room.getName(), sold, capacity, capacity == 0 ? 0 : (int) (sold * 100 / capacity)));
        }
        return out;
    }

    private List<Reservation> confirmed(LocalDate from, LocalDate to) {
        LocalDate end = to == null ? LocalDate.now() : to;
        LocalDate start = from == null ? end.minusDays(30) : from;
        return reservations.findByStatusAndReservationDateBetween("CONFIRMADA", start.atStartOfDay(), end.plusDays(1).atStartOfDay());
    }
}