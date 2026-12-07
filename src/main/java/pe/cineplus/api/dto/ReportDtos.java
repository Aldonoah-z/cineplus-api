package pe.cineplus.api.dto;

import java.math.BigDecimal;

public final class ReportDtos {
    private ReportDtos() {}
    public record SalesReport(long tickets, long reservations, BigDecimal revenue) {}
    public record RevenuePoint(String period, BigDecimal amount) {}
    public record PopularMovie(String title, long tickets, BigDecimal revenue) {}
    public record RoomOccupancy(String room, long sold, long capacity, int percent) {}
}