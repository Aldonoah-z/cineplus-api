package pe.cineplus.api.dto;

public record UserResponse(Long id, String name, String dni, String email, String phone, String role, boolean active) {}