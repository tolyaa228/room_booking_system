package org.acme.room.query;

import jakarta.persistence.*;
import org.acme.room.Status;

@Entity
@Table(name = "room_read_view")
public class RoomReadView {

    @Id
    private Long id;
    private String roomNumber;
    private Double pricePerNight;
    @Enumerated(EnumType.STRING)
    private Status status;

    public RoomReadView() {
    }

    public RoomReadView(Long id, String roomNumber, Double pricePerNight, Status status) {
        this.id = id;
        this.roomNumber = roomNumber;
        this.pricePerNight = pricePerNight;
        this.status = status;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getRoomNumber() {
        return roomNumber;
    }

    public void setRoomNumber(String roomNumber) {
        this.roomNumber = roomNumber;
    }

    public Double getPricePerNight() {
        return pricePerNight;
    }

    public void setPricePerNight(Double pricePerNight) {
        this.pricePerNight = pricePerNight;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }
}
