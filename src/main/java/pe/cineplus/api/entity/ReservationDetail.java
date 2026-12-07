package pe.cineplus.api.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "reservation_details", uniqueConstraints =
        @UniqueConstraint(name = "uk_active_seat", columnNames = {"showtime_id", "seat_id", "hold_flag"}))
public class ReservationDetail {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "reservation_id")
    private Reservation reservation;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "showtime_id")
    private Showtime showtime;
    @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "seat_id")
    private Seat seat;
    @Column(nullable = false, precision = 10, scale = 2) private BigDecimal unitPrice;
    /** 1 = asiento tomado; null = liberado (cancelada/expirada). Evita doble reserva a nivel de BD. */
    @Column(name = "hold_flag") private Integer holdFlag = 1;
    @OneToOne(mappedBy = "detail", cascade = CascadeType.ALL)
    private Ticket ticket;

    public ReservationDetail() {}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public Reservation getReservation() {
		return reservation;
	}

	public void setReservation(Reservation reservation) {
		this.reservation = reservation;
	}

	public Showtime getShowtime() {
		return showtime;
	}

	public void setShowtime(Showtime showtime) {
		this.showtime = showtime;
	}

	public Seat getSeat() {
		return seat;
	}

	public void setSeat(Seat seat) {
		this.seat = seat;
	}

	public BigDecimal getUnitPrice() {
		return unitPrice;
	}

	public void setUnitPrice(BigDecimal unitPrice) {
		this.unitPrice = unitPrice;
	}

	public Integer getHoldFlag() {
		return holdFlag;
	}

	public void setHoldFlag(Integer holdFlag) {
		this.holdFlag = holdFlag;
	}

	public Ticket getTicket() {
		return ticket;
	}

	public void setTicket(Ticket ticket) {
		this.ticket = ticket;
	}
    
    
}