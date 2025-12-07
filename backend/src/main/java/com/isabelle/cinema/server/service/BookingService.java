package com.isabelle.cinema.server.service;

import com.github.pagehelper.PageInfo;
import com.isabelle.cinema.pojo.dto.BillUpdateRequestDTO;
import com.isabelle.cinema.pojo.dto.BookingRequestDTO;
import com.isabelle.cinema.pojo.dto.BookingResponseDTO;
import com.isabelle.cinema.pojo.dto.BookingStatusUpdateRequestDTO;

public interface BookingService {
    BookingResponseDTO create(BookingRequestDTO bookingDTO);
    boolean updateBillId(BillUpdateRequestDTO billUpdateRequestDTO);
    BookingResponseDTO findOne(Long bookingId);
    PageInfo<BookingResponseDTO> findByUserId(Long userId, int page, int size);
    PageInfo<BookingResponseDTO> findAll(int page, int size);
    boolean updateBookingStatus(BookingStatusUpdateRequestDTO bookingStatusUpdateRequestDTO);
}
