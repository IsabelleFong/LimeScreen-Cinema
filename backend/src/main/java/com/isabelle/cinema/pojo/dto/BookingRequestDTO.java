package com.isabelle.cinema.pojo.dto;

import java.util.List;

public class BookingRequestDTO {
    private Long id;
    private Long userId;
    private Long showtimeId;
    private Double totalPrice;
    private List<Long> showtimeSeatIds;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getShowtimeId() {
        return showtimeId;
    }

    public void setShowtimeId(Long showtimeId) {
        this.showtimeId = showtimeId;
    }

    public Double getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(Double totalPrice) {
        this.totalPrice = totalPrice;
    }

    public List<Long> getShowtimeSeatIds() {
        return showtimeSeatIds;
    }

    public void setShowtimeSeatIds(List<Long> showtimeSeatIds) {
        this.showtimeSeatIds = showtimeSeatIds;
    }
}
