package pe.cineplus.api.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cineplus.api.dto.RoomRequest;
import pe.cineplus.api.dto.RoomResponse;
import pe.cineplus.api.dto.SeatResponse;
import pe.cineplus.api.entity.CinemaRoom;
import pe.cineplus.api.entity.Seat;
import pe.cineplus.api.exception.ApiException;
import pe.cineplus.api.mapper.ApiMapper;
import pe.cineplus.api.repository.CinemaRoomRepository;
import pe.cineplus.api.repository.ReservationDetailRepository;
import pe.cineplus.api.repository.SeatRepository;
import pe.cineplus.api.repository.ShowtimeRepository;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
public class RoomService {
    private final CinemaRoomRepository rooms;
    private final SeatRepository seats;
    private final ShowtimeRepository showtimes;
    private final ReservationDetailRepository details;

    public RoomService(CinemaRoomRepository rooms, SeatRepository seats, ShowtimeRepository showtimes, ReservationDetailRepository details) {
        this.rooms = rooms; this.seats = seats; this.showtimes = showtimes; this.details = details;
    }

    @Transactional(readOnly = true)
    public List<RoomResponse> list() { return rooms.findAll().stream().map(ApiMapper::toResponse).toList(); }

    @Transactional(readOnly = true)
    public RoomResponse get(Long id) { return ApiMapper.toResponse(find(id)); }

    @Transactional
    public RoomResponse create(RoomRequest r) {
        if (rooms.existsByNameIgnoreCase(r.name().trim())) throw ApiException.conflict("Ya existe una sala con ese nombre");
        CinemaRoom room = new CinemaRoom();
        fill(room, r);
        rooms.save(room);
        generateSeats(room);          // los asientos se generan automáticamente al registrar la sala
        return ApiMapper.toResponse(room);
    }

    @Transactional
    public RoomResponse update(Long id, RoomRequest r) {
        CinemaRoom room = find(id);
        if (rooms.existsByNameIgnoreCaseAndIdNot(r.name().trim(), id)) throw ApiException.conflict("Ya existe una sala con ese nombre");
        boolean resized = room.getTotalRows() != r.totalRows() || room.getSeatsPerRow() != r.seatsPerRow();
        if (resized && showtimes.existsByRoomId(id)) {
            throw ApiException.conflict("No se pueden cambiar las dimensiones de una sala con funciones registradas");
        }
        fill(room, r);
        if (resized) {
            seats.deleteAll(seats.findByRoomIdOrderByRowLabelAscSeatNumberAsc(id));
            generateSeats(room);
        }
        return ApiMapper.toResponse(room);
    }

    @Transactional
    public void deactivate(Long id) { find(id).setActive(false); }

    @Transactional(readOnly = true)
    public List<SeatResponse> seatsOfRoom(Long roomId) {
        find(roomId);
        return seats.findByRoomIdOrderByRowLabelAscSeatNumberAsc(roomId).stream().map(s -> ApiMapper.toResponse(s, false)).toList();
    }

    /** Asientos de la sala con su estado (ocupado/libre) para una función concreta. */
    @Transactional(readOnly = true)
    public List<SeatResponse> seatsOfShowtime(Long showtimeId) {
        var showtime = showtimes.findById(showtimeId).orElseThrow(() -> ApiException.notFound("Función no encontrada"));
        Set<Long> taken = new HashSet<>(details.findTakenSeatIds(showtimeId));
        return seats.findByRoomIdOrderByRowLabelAscSeatNumberAsc(showtime.getRoom().getId()).stream()
                .filter(Seat::isActive)
                .map(s -> ApiMapper.toResponse(s, taken.contains(s.getId()))).toList();
    }

    private void fill(CinemaRoom room, RoomRequest r) {
        room.setName(r.name().trim()); room.setRoomType(r.roomType());
        room.setTotalRows(r.totalRows()); room.setSeatsPerRow(r.seatsPerRow());
        room.setCapacity(r.totalRows() * r.seatsPerRow()); room.setActive(r.active());
    }

    private void generateSeats(CinemaRoom room) {
        List<Seat> list = new ArrayList<>();
        for (int row = 0; row < room.getTotalRows(); row++) {
            String label = String.valueOf((char) ('A' + row));
            for (int n = 1; n <= room.getSeatsPerRow(); n++) {
                Seat s = new Seat();
                s.setRoom(room); s.setRowLabel(label); s.setSeatNumber(n); s.setSeatCode(label + n); s.setActive(true);
                list.add(s);
            }
        }
        seats.saveAll(list);
    }

    private CinemaRoom find(Long id) { return rooms.findById(id).orElseThrow(() -> ApiException.notFound("Sala no encontrada")); }
}