package com.isabelle.cinema.pojo.entity;


public class SeatEntity {
    private Long id;
    private Long hallId;
    private Character seatRow;
    private Integer seatNumber;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getHallId() {
        return hallId;
    }

    public void setHallId(Long hallId) {
        this.hallId = hallId;
    }

    public Character getSeatRow() {
        return seatRow;
    }

    public void setSeatRow(Character seatRow) {
        this.seatRow = seatRow;
    }

    public Integer getSeatNumber() {
        return seatNumber;
    }

    public void setSeatNumber(Integer seatNumber) {
        this.seatNumber = seatNumber;
    }
}
