package pe.cineplus.api.service;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ReservationExpirationJob {
    private final ReservationService reservations;

    public ReservationExpirationJob(ReservationService reservations) { this.reservations = reservations; }

    @Scheduled(fixedDelay = 60_000)
    public void run() { reservations.expirePending(); }
}