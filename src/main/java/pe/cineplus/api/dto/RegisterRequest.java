package pe.cineplus.api.dto;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank String name,
        @NotBlank @Pattern(regexp = "\\d{8}", message = "El DNI debe tener 8 dígitos") String dni,
        @NotBlank @Email String email,
        @Size(max = 20) String phone,
        @NotBlank @Size(min = 6, message = "La contraseña debe tener al menos 6 caracteres") String password) {}