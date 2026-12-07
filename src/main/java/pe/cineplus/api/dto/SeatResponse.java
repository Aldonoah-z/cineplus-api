package pe.cineplus.api.dto;

/** occupied solo aplica cuando se consulta por función. */
public record SeatResponse(Long id, String rowLabel, int seatNumber, String seatCode, boolean occupied) {}