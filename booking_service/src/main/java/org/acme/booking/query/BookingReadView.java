package org.acme.booking.query;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "booking_read_view")
public class BookingReadView {

    @Id
    private Long bookingId;
    private Long userId;
    private Long roomId;
    private String roomNumber;
    private Double pricePerNight;
    private LocalDate checkIn;
    private LocalDate checkOut;
    private Double totalPrice;
    private String lraId;
    @Enumerated(EnumType.STRING)
    private BookingReadStatus status;

    public BookingReadView() {
    }

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getRoomId() {
        return roomId;
    }

    public void setRoomId(Long roomId) {
        this.roomId = roomId;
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

    public LocalDate getCheckIn() {
        return checkIn;
    }

    public void setCheckIn(LocalDate checkIn) {
        this.checkIn = checkIn;
    }

    public LocalDate getCheckOut() {
        return checkOut;
    }

    public void setCheckOut(LocalDate checkOut) {
        this.checkOut = checkOut;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public String getLraId() {
        return lraId;
    }

    public void setLraId(String lraId) {
        this.lraId = lraId;
    }

    public BookingReadStatus getStatus() {
        return status;
    }

    public void setStatus(BookingReadStatus status) {
        this.status = status;
    }
}
