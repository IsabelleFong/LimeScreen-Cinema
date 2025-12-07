package com.isabelle.cinema.pojo.dto;

public class BookingStatusUpdateRequestDTO {
    String billplzId;
    String bookingStatus;

    public String getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(String bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    public String getBillplzId() {
        return billplzId;
    }

    public void setBillplzId(String billplzId) {
        this.billplzId = billplzId;
    }
}
