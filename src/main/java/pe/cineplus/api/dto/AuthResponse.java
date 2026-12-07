package pe.cineplus.api.dto;

public record AuthResponse(String token, UserResponse user) {}