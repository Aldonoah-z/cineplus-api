package pe.cineplus.api.service;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.cineplus.api.dto.*;
import pe.cineplus.api.entity.AppUser;
import pe.cineplus.api.exception.ApiException;
import pe.cineplus.api.mapper.ApiMapper;
import pe.cineplus.api.repository.AppUserRepository;
import pe.cineplus.api.security.JwtService;

@Service
public class AuthService {
    private final AppUserRepository users;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwt;

    public AuthService(AppUserRepository users, PasswordEncoder encoder, AuthenticationManager authManager, JwtService jwt) {
        this.users = users; this.encoder = encoder; this.authManager = authManager; this.jwt = jwt;
    }

    @Transactional
    public AuthResponse register(RegisterRequest r) {
        String email = r.email().trim().toLowerCase();
        if (users.existsByEmailIgnoreCase(email)) throw ApiException.conflict("El correo ya está registrado");
        if (users.existsByDni(r.dni())) throw ApiException.conflict("El DNI ya está registrado");
        AppUser u = new AppUser();
        u.setName(r.name().trim()); u.setDni(r.dni()); u.setEmail(email); u.setPhone(r.phone());
        u.setPasswordHash(encoder.encode(r.password()));
        u.setRole("CLIENTE");           // registro público = siempre CLIENTE
        u.setActive(true);
        users.save(u);
        return new AuthResponse(jwt.generateToken(u.getEmail(), u.getRole()), ApiMapper.toResponse(u));
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest r) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(r.email().trim(), r.password()));
        AppUser u = users.findByEmailIgnoreCase(r.email().trim())
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado"));
        return new AuthResponse(jwt.generateToken(u.getEmail(), u.getRole()), ApiMapper.toResponse(u));
    }
}