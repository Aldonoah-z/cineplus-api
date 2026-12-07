package pe.cineplus.api.dto;

public record RoomResponse(Long id, String name, String roomType, int totalRows, int seatsPerRow, int capacity, boolean active) {}