package pe.cineplus.api.dto;

import jakarta.validation.constraints.NotBlank;

/** checkIn=false solo consulta; checkIn=true registra el ingreso (la entrada pasa a UTILIZADA). */
public record ValidateTicketRequest(@NotBlank String code, boolean checkIn) {}