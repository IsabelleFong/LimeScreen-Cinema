package com.isabelle.cinema.pojo.dto;

public class BillUpdateRequestDTO {
    Long bookingId;
    String billplzId;

    public Long getBookingId() {
        return bookingId;
    }

    public void setBookingId(Long bookingId) {
        this.bookingId = bookingId;
    }

    public String getBillplzId() {
        return billplzId;
    }

    public void setBillplzId(String billplzId) {
        this.billplzId = billplzId;
    }
}
