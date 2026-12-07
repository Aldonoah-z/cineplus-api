package pe.cineplus.api.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.cineplus.api.dto.SeatResponse;
import pe.cineplus.api.dto.ShowtimeRequest;
import pe.cineplus.api.dto.ShowtimeResponse;
import pe.cineplus.api.service.RoomService;
import pe.cineplus.api.service.ShowtimeService;

import java.util.List;

@RestController
@RequestMapping("/api/showtimes")
public class ShowtimeController {
    private final ShowtimeService showtimes;
    private final RoomService rooms;

    public ShowtimeController(ShowtimeService showtimes, RoomService rooms) { this.showtimes = showtimes; this.rooms = rooms; }

    @GetMapping
    public List<ShowtimeResponse> list() { return showtimes.list(); }

    @GetMapping("/{id}")
    public ShowtimeResponse get(@PathVariable Long id) { return showtimes.get(id); }

    @GetMapping("/{id}/seats")
    public List<SeatResponse> seats(@PathVariable Long id) { return rooms.seatsOfShowtime(id); }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ShowtimeResponse> create(@Valid @RequestBody ShowtimeRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(showtimes.create(r));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ShowtimeResponse update(@PathVariable Long id, @Valid @RequestBody ShowtimeRequest r) { return showtimes.update(id, r); }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> cancel(@PathVariable Long id) {
        showtimes.cancel(id);
        return ResponseEntity.noContent().build();
    }
}