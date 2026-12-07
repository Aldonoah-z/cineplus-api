
package pe.cineplus.api.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import pe.cineplus.api.dto.RoomRequest;
import pe.cineplus.api.dto.RoomResponse;
import pe.cineplus.api.dto.SeatResponse;
import pe.cineplus.api.service.RoomService;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {

    private final RoomService rooms;

    public RoomController(RoomService rooms) {
        this.rooms = rooms;
    }

    // PUBLICO: Listar salas
    @GetMapping
    public List<RoomResponse> list() {
        return rooms.list();
    }

    // PUBLICO: Consultar sala por ID
    @GetMapping("/{id}")
    public RoomResponse get(@PathVariable Long id) {
        return rooms.get(id);
    }

    // PUBLICO: Consultar asientos de una sala
    @GetMapping("/{id}/seats")
    public List<SeatResponse> seats(@PathVariable Long id) {
        return rooms.seatsOfRoom(id);
    }

    // ADMIN: Crear sala
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoomResponse> create(
            @Valid @RequestBody RoomRequest r) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(rooms.create(r));
    }

    // ADMIN: Actualizar sala
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public RoomResponse update(
            @PathVariable Long id,
            @Valid @RequestBody RoomRequest r) {

        return rooms.update(id, r);
    }

    // ADMIN: Desactivar sala
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {

        rooms.deactivate(id);
        return ResponseEntity.noContent().build();
    }
}
