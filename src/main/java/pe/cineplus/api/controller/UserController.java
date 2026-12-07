package pe.cineplus.api.controller;

import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PagedModel;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import pe.cineplus.api.dto.UserRequest;
import pe.cineplus.api.dto.UserResponse;
import pe.cineplus.api.service.UserService;

@RestController
@RequestMapping("/api/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {
    private final UserService users;

    public UserController(UserService users) { this.users = users; }

    @GetMapping
    public PagedModel<UserResponse> list(@RequestParam(required = false) String q, Pageable pageable) {
        return new PagedModel<>(users.list(q, pageable));
    }

    @GetMapping("/{id}")
    public UserResponse get(@PathVariable Long id) { return users.get(id); }

    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody UserRequest r) {
        return ResponseEntity.status(HttpStatus.CREATED).body(users.create(r));
    }

    @PutMapping("/{id}")
    public UserResponse update(@PathVariable Long id, @Valid @RequestBody UserRequest r) { return users.update(id, r); }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivate(@PathVariable Long id, Authentication auth) {
        users.deactivate(id, auth.getName());
        return ResponseEntity.noContent().build();
    }
}