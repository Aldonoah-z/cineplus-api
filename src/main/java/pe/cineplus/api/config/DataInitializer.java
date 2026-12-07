package pe.cineplus.api.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import pe.cineplus.api.dto.*;
import pe.cineplus.api.entity.*;
import pe.cineplus.api.repository.*;
import pe.cineplus.api.service.ReservationService;
import pe.cineplus.api.service.RoomService;
import pe.cineplus.api.service.ShowtimeService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

@Component
public class DataInitializer implements CommandLineRunner {
    private final AppUserRepository users;
    private final GenreRepository genres;
    private final MovieRepository movies;
    private final CinemaRoomRepository rooms;
    private final SeatRepository seats;
    private final ProductRepository products;
    private final RoomService roomService;
    private final ShowtimeService showtimeService;
    private final ReservationService reservationService;
    private final PasswordEncoder encoder;

    public DataInitializer(AppUserRepository users, GenreRepository genres, MovieRepository movies, CinemaRoomRepository rooms,
                           SeatRepository seats, ProductRepository products, RoomService roomService,
                           ShowtimeService showtimeService, ReservationService reservationService, PasswordEncoder encoder) {
        this.users = users; this.genres = genres; this.movies = movies; this.rooms = rooms; this.seats = seats;
        this.products = products; this.roomService = roomService; this.showtimeService = showtimeService;
        this.reservationService = reservationService; this.encoder = encoder;
    }

    @Override
    public void run(String... args) {
        if (users.count() > 0) return;      // idempotente: no duplica datos en cada arranque

        String hash = encoder.encode("Cine1234");
        String[][] people = {
            {"Carlos Pérez Rojas", "70123456", "cliente@cineplus.com", "987654321", "CLIENTE"},
            {"María Quispe Salas", "70234567", "vendedor@cineplus.com", "987654322", "VENDEDOR"},
            {"Luis Torres Vega", "70345678", "encargado@cineplus.com", "987654323", "ENCARGADO"},
            {"Ana Flores Díaz", "70456789", "gerente@cineplus.com", "987654324", "GERENTE"},
            {"Admin CinePlus", "70567890", "admin@cineplus.com", "987654325", "ADMIN"}};
        for (String[] p : people) {
            AppUser u = new AppUser();
            u.setName(p[0]); u.setDni(p[1]); u.setEmail(p[2]); u.setPhone(p[3]); u.setRole(p[4]);
            u.setPasswordHash(hash); u.setActive(true);
            users.save(u);
        }

        List<Genre> gl = new ArrayList<>();
        for (String n : List.of("Acción", "Drama", "Comedia", "Terror", "Animación", "Ciencia ficción")) {
            Genre g = new Genre();
            g.setName(n); g.setDescription("Películas de " + n.toLowerCase()); g.setActive(true);
            gl.add(genres.save(g));
        }

        Object[][] md = {
            {"Eclipse Final", 128, "+14", 5, "EN_ESTRENO"}, {"La Última Frontera", 115, "+14", 0, "EN_ESTRENO"},
            {"Noche en Lima", 102, "+14", 1, "EN_ESTRENO"}, {"Risas en Familia", 96, "TP", 2, "EN_ESTRENO"},
            {"El Gran Escape", 124, "+14", 0, "EN_ESTRENO"}, {"Sombras del Pasado", 108, "+18", 3, "EN_ESTRENO"},
            {"Aventura Andina", 92, "TP", 4, "EN_ESTRENO"}, {"Galaxia Cero", 135, "+14", 5, "PROXIMAMENTE"},
            {"Corazón de Barrio", 111, "+14", 1, "PROXIMAMENTE"}, {"Mundo Pequeño", 89, "TP", 4, "PROXIMAMENTE"}};
        List<Movie> ml = new ArrayList<>();
        for (int i = 0; i < md.length; i++) {
            Movie m = new Movie();
            m.setTitle((String) md[i][0]); m.setSynopsis("Una historia cinematográfica ideal para disfrutar en pantalla grande.");
            m.setDuration((Integer) md[i][1]); m.setClassification((String) md[i][2]);
            m.setGenre(gl.get((Integer) md[i][3])); m.setStatus((String) md[i][4]);
            m.setReleaseDate(LocalDate.now().plusDays("EN_ESTRENO".equals(md[i][4]) ? -7L * i : 14L * (i - 6)));
            m.setPosterUrl("poster" + (i + 1));
            ml.add(movies.save(m));
        }

        Object[][] rd = {{"Sala 1", "2D", 8, 10, "16.00"}, {"Sala 2", "3D", 8, 10, "22.00"},
                         {"Sala 3", "VIP", 4, 6, "35.00"}, {"Sala 4", "IMAX", 10, 12, "28.00"}};
        List<Long> roomIds = new ArrayList<>();
        for (Object[] r : rd) {
            roomIds.add(roomService.create(new RoomRequest((String) r[0], (String) r[1], (Integer) r[2], (Integer) r[3], true)).id());
        }

        int[][] slots = {{1, 15}, {1, 18}, {1, 21}, {2, 16}, {2, 19}};
        for (int i = 0; i < 20; i++) {
            int[] slot = slots[i / 4];
            Object[] room = rd[i % 4];
            LocalDateTime start = LocalDate.now().plusDays(slot[0]).atTime(slot[1], 0);
            String fmt = "VIP".equals(room[1]) ? "2D" : (String) room[1];
            showtimeService.create(new ShowtimeRequest(ml.get(i % 7).getId(), roomIds.get(i % 4), start,
                    new BigDecimal((String) room[4]), fmt, "PROGRAMADA"));
        }

        List<ShowtimeResponse> sts = showtimeService.list();
        String client = "cliente@cineplus.com";
        reservationService.create(new ReservationRequest(sts.get(0).id(), seatIds(sts.get(0).roomId(), "A5", "A6"), null, null, "TARJETA", false), client);
        reservationService.create(new ReservationRequest(sts.get(1).id(), seatIds(sts.get(1).roomId(), "C3"), null, null, "YAPE", false), client);
        reservationService.create(new ReservationRequest(sts.get(2).id(), seatIds(sts.get(2).roomId(), "B2"), null, null, null, true), client);

        Object[][] pd = {{"Combo Mediano", "Canchita mediana + gaseosa 16 oz", "Combos", "24.00", 100},
            {"Combo Grande", "Canchita grande + 2 gaseosas 16 oz", "Combos", "32.00", 100}, {"Canchita Dulce", "Porción mediana", "Canchita", "14.00", 150},
            {"Canchita Salada", "Porción grande", "Canchita", "16.00", 150}, {"Nachos con queso", "Nachos + salsa de queso", "Snacks", "16.00", 80},
            {"Hot Dog", "Hot dog clásico", "Snacks", "12.00", 60}, {"Chocolates", "Surtido de golosinas", "Golosinas", "8.00", 200},
            {"Gaseosa 22 oz", "Bebida grande", "Bebidas", "9.00", 200}, {"Agua mineral", "Botella 500 ml", "Bebidas", "5.00", 200}};
        for (Object[] p : pd) {
            Product pr = new Product();
            pr.setName((String) p[0]); pr.setDescription((String) p[1]); pr.setCategory((String) p[2]);
            pr.setPrice(new BigDecimal((String) p[3])); pr.setStock((Integer) p[4]); pr.setActive(true);
            products.save(pr);
        }
    }

    private List<Long> seatIds(Long roomId, String... codes) {
        Set<String> wanted = Set.of(codes);
        return seats.findByRoomIdOrderByRowLabelAscSeatNumberAsc(roomId).stream()
                .filter(s -> wanted.contains(s.getSeatCode())).map(Seat::getId).toList();
    }
}