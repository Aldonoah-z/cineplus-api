package pe.cineplus.api.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cineplus.api.dto.UserRequest;
import pe.cineplus.api.dto.UserResponse;
import pe.cineplus.api.entity.AppUser;
import pe.cineplus.api.exception.ApiException;
import pe.cineplus.api.mapper.ApiMapper;
import pe.cineplus.api.repository.AppUserRepository;

@Service
public class UserService {
    private final AppUserRepository users;
    private final PasswordEncoder encoder;

    public UserService(AppUserRepository users, PasswordEncoder encoder) { this.users = users; this.encoder = encoder; }

    @Transactional(readOnly = true)
    public Page<UserResponse> list(String q, Pageable pageable) {
        Page<AppUser> page = (q == null || q.isBlank()) ? users.findAll(pageable) : users.search(q.trim(), pageable);
        return page.map(ApiMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public UserResponse get(Long id) { return ApiMapper.toResponse(find(id)); }

    @Transactional
    public UserResponse create(UserRequest r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) throw ApiException.conflict("El correo ya está registrado");
        if (users.existsByDni(r.dni())) throw ApiException.conflict("El DNI ya está registrado");
        if (r.password() == null || r.password().length() < 6) throw ApiException.badRequest("La contraseña debe tener al menos 6 caracteres");
        AppUser u = new AppUser();
        fill(u, r, email);
        u.setPasswordHash(encoder.encode(r.password()));
        return ApiMapper.toResponse(users.save(u));
    }

    @Transactional
    public UserResponse update(Long id, UserRequest r) {
        AppUser u = find(id);
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCaseAndIdNot(email, id)) throw ApiException.conflict("El correo ya está registrado");
        if (users.existsByDniAndIdNot(r.dni(), id)) throw ApiException.conflict("El DNI ya está registrado");
        fill(u, r, email);
        if (r.password() != null && !r.password().isBlank()) {
            if (r.password().length() < 6) throw ApiException.badRequest("La contraseña debe tener al menos 6 caracteres");
            u.setPasswordHash(encoder.encode(r.password()));
        }
        return ApiMapper.toResponse(u);
    }

    /** Desactivación lógica: se conserva el historial de reservas. */
    @Transactional
    public void deactivate(Long id, String currentEmail) {
        AppUser u = find(id);
        if (u.getEmail().equalsIgnoreCase(currentEmail)) throw ApiException.badRequest("No puedes desactivar tu propia cuenta");
        u.setActive(false);
    }

    private void fill(AppUser u, UserRequest r, String email) {
        u.setName(r.name().trim()); u.setDni(r.dni()); u.setEmail(email); u.setPhone(r.phone());
        u.setRole(r.role()); u.setActive(r.active());
    }

    private AppUser find(Long id) { return users.findById(id).orElseThrow(() -> ApiException.notFound("Usuario no encontrado")); }
}