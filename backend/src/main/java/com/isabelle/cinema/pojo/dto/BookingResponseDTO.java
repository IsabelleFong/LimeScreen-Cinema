package com.isabelle.cinema.pojo.dto;

import java.util.List;

public class BookingResponseDTO {
    private BookingDTO booking;
    private ShowtimeDTO showtime;
    private List<SeatDTO> seats;

    public BookingResponseDTO(BookingDTO booking, ShowtimeDTO showtime, List<SeatDTO> seats) {
        this.booking = booking;
        this.showtime = showtime;
        this.seats = seats;
    }

    public BookingDTO getBooking() {
        return booking;
    }

    public void setBooking(BookingDTO booking) {
        this.booking = booking;
    }

    public ShowtimeDTO getShowtime() {
        return showtime;
    }

    public void setShowtime(ShowtimeDTO showtime) {
        this.showtime = showtime;
    }

    public List<SeatDTO> getSeats() {
        return seats;
    }

    public void setSeats(List<SeatDTO> seats) {
        this.seats = seats;
    }
}
