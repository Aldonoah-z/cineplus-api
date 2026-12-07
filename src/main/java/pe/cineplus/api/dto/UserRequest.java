package pe.cineplus.api.dto;

import jakarta.validation.constraints.*;

/** password es opcional al editar (null o vacío = sin cambios). */
public record UserRequest(
        @NotBlank String name,
        @NotBlank @Pattern(regexp = "\\d{8}", message = "El DNI debe tener 8 dígitos") String dni,
        @NotBlank @Email String email,
        @Size(max = 20) String phone,
        @NotBlank @Pattern(regexp = "CLIENTE|VENDEDOR|ENCARGADO|GERENTE|ADMIN") String role,
        boolean active,
        String password) {}