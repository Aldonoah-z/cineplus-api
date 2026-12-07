package pe.cineplus.api.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "cinema_rooms", uniqueConstraints = @UniqueConstraint(columnNames = "name"))
public class CinemaRoom {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 60) private String name;
    @Column(nullable = false, length = 20) private String roomType;   // 2D, 3D, IMAX, VIP
    @Column(nullable = false) private int totalRows;
    @Column(nullable = false) private int seatsPerRow;
    @Column(nullable = false) private int capacity;
    @Column(nullable = false) private boolean active = true;

    public CinemaRoom() {}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getRoomType() {
		return roomType;
	}

	public void setRoomType(String roomType) {
		this.roomType = roomType;
	}

	public int getTotalRows() {
		return totalRows;
	}

	public void setTotalRows(int totalRows) {
		this.totalRows = totalRows;
	}

	public int getSeatsPerRow() {
		return seatsPerRow;
	}

	public void setSeatsPerRow(int seatsPerRow) {
		this.seatsPerRow = seatsPerRow;
	}

	public int getCapacity() {
		return capacity;
	}

	public void setCapacity(int capacity) {
		this.capacity = capacity;
	}

	public boolean isActive() {
		return active;
	}

	public void setActive(boolean active) {
		this.active = active;
	}
    
    
}