package pe.cineplus.api.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "tickets", uniqueConstraints = @UniqueConstraint(columnNames = "ticketCode"))
public class Ticket {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @OneToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "detail_id", unique = true)
    private ReservationDetail detail;
    @Column(nullable = false, length = 30) private String ticketCode;
    @Column(nullable = false, length = 120) private String qrContent;
    @Column(nullable = false) private LocalDateTime issuedAt = LocalDateTime.now();
    @Column(nullable = false) private boolean used = false;
    private LocalDateTime usedAt;
    @Column(nullable = false, length = 20) private String status;     // VALIDA, UTILIZADA, ANULADA

    public Ticket() {}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public ReservationDetail getDetail() {
		return detail;
	}

	public void setDetail(ReservationDetail detail) {
		this.detail = detail;
	}

	public String getTicketCode() {
		return ticketCode;
	}

	public void setTicketCode(String ticketCode) {
		this.ticketCode = ticketCode;
	}

	public String getQrContent() {
		return qrContent;
	}

	public void setQrContent(String qrContent) {
		this.qrContent = qrContent;
	}

	public LocalDateTime getIssuedAt() {
		return issuedAt;
	}

	public void setIssuedAt(LocalDateTime issuedAt) {
		this.issuedAt = issuedAt;
	}

	public boolean isUsed() {
		return used;
	}

	public void setUsed(boolean used) {
		this.used = used;
	}

	public LocalDateTime getUsedAt() {
		return usedAt;
	}

	public void setUsedAt(LocalDateTime usedAt) {
		this.usedAt = usedAt;
	}

	public String getStatus() {
		return status;
	}

	public void setStatus(String status) {
		this.status = status;
	}
    
    
}