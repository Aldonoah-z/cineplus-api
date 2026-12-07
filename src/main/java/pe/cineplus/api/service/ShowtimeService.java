package pe.cineplus.api.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cineplus.api.dto.ShowtimeRequest;
import pe.cineplus.api.dto.ShowtimeResponse;
import pe.cineplus.api.entity.CinemaRoom;
import pe.cineplus.api.entity.Movie;
import pe.cineplus.api.entity.Showtime;
import pe.cineplus.api.exception.ApiException;
import pe.cineplus.api.mapper.ApiMapper;
import pe.cineplus.api.repository.CinemaRoomRepository;
import pe.cineplus.api.repository.MovieRepository;
import pe.cineplus.api.repository.ReservationDetailRepository;
import pe.cineplus.api.repository.ShowtimeRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ShowtimeService {
    private static final int CLEANING_MINUTES = 15;

    private final ShowtimeRepository showtimes;
    private final MovieRepository movies;
    private final CinemaRoomRepository rooms;
    private final ReservationDetailRepository details;
    private final ReservationService reservationService;

    public ShowtimeService(ShowtimeRepository showtimes, MovieRepository movies, CinemaRoomRepository rooms,
                           ReservationDetailRepository details, ReservationService reservationService) {
        this.showtimes = showtimes; this.movies = movies; this.rooms = rooms;
        this.details = details; this.reservationService = reservationService;
    }

    @Transactional(readOnly = true)
    public List<ShowtimeResponse> list() {
        return showtimes.findAllByOrderByStartDateTimeAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public List<ShowtimeResponse> byMovie(Long movieId) {
        return showtimes.findByMovieIdAndStatusAndStartDateTimeAfterOrderByStartDateTimeAsc(movieId, "PROGRAMADA", LocalDateTime.now())
                .stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ShowtimeResponse get(Long id) { return toResponse(find(id)); }

    @Transactional
    public ShowtimeResponse create(ShowtimeRequest r) { return save(new Showtime(), r); }

    @Transactional
    public ShowtimeResponse update(Long id, ShowtimeRequest r) { return save(find(id), r); }

    /** DELETE = cancelar la función: no admite nuevas reservas y se liberan/anulan las existentes. */
    @Transactional
    public void cancel(Long id) {
        Showtime s = find(id);
        s.setStatus("CANCELADA");
        reservationService.cancelAllForShowtime(s);
    }

    private ShowtimeResponse save(Showtime s, ShowtimeRequest r) {
        Movie m = movies.findById(r.movieId()).orElseThrow(() -> ApiException.badRequest("La película no existe"));
        CinemaRoom room = rooms.findById(r.roomId()).orElseThrow(() -> ApiException.badRequest("La sala no existe"));
        if (!room.isActive()) throw ApiException.badRequest("La sala está desactivada");
        if ("INACTIVA".equals(m.getStatus())) throw ApiException.badRequest("La película está inactiva");
        LocalDateTime end = r.startDateTime().plusMinutes(m.getDuration() + CLEANING_MINUTES);
        if (!"CANCELADA".equals(r.status())) {
            long clashes = s.getId() == null
                    ? showtimes.countOverlap(room.getId(), r.startDateTime(), end)
                    : showtimes.countOverlapExcluding(room.getId(), r.startDateTime(), end, s.getId());
            if (clashes > 0) throw ApiException.conflict("La sala ya tiene una función que se superpone con ese horario");
        }
        s.setMovie(m); s.setRoom(room); s.setStartDateTime(r.startDateTime()); s.setEndDateTime(end);
        s.setPrice(r.price()); s.setFormat(r.format()); s.setStatus(r.status());
        Showtime saved = showtimes.save(s);
        if ("CANCELADA".equals(r.status())) reservationService.cancelAllForShowtime(saved);
        return toResponse(saved);
    }

    private ShowtimeResponse toResponse(Showtime s) {
        int free = Math.max(s.getRoom().getCapacity() - (int) details.countTaken(s.getId()), 0);
        return ApiMapper.toResponse(s, free);
    }

    private Showtime find(Long id) { return showtimes.findById(id).orElseThrow(() -> ApiException.notFound("Función no encontrada")); }
}