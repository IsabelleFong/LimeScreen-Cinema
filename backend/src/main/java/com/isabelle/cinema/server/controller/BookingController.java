package com.isabelle.cinema.server.controller;

import com.github.pagehelper.PageInfo;
import com.isabelle.cinema.common.exception.BookingNotFoundException;
import com.isabelle.cinema.common.exception.ShowtimeSeatNotFoundException;
import com.isabelle.cinema.common.result.Result;
import com.isabelle.cinema.pojo.dto.BillUpdateRequestDTO;
import com.isabelle.cinema.pojo.dto.BookingRequestDTO;
import com.isabelle.cinema.pojo.dto.BookingResponseDTO;
import com.isabelle.cinema.pojo.dto.BookingStatusUpdateRequestDTO;
import com.isabelle.cinema.server.service.BookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/bookings")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @PostMapping
    public ResponseEntity<Result<BookingResponseDTO>> createBooking(@RequestBody BookingRequestDTO bookingRequestDTO) {
        try {
            BookingResponseDTO createdBookingDTO = bookingService.create(bookingRequestDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(Result.success("201", createdBookingDTO));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @PatchMapping("/billplzId")
    public ResponseEntity<String> updateBillIdtoBooking(@RequestBody BillUpdateRequestDTO billUpdateRequestDTO) {
        try {
            boolean updatedBillId = bookingService.updateBillId(billUpdateRequestDTO);
            return ResponseEntity.ok("Billplz Id Updated Successfully");
        } catch (BookingNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @PatchMapping()
    public ResponseEntity<String> updateBookingStatus(@RequestBody BookingStatusUpdateRequestDTO bookingStatusUpdateRequestDTO) {
        try {
            boolean updatedBookingStatus = bookingService.updateBookingStatus(bookingStatusUpdateRequestDTO);
            return ResponseEntity.ok("Booking Status Updated Successfully");
        } catch (BookingNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<Result<PageInfo<BookingResponseDTO>>> getBookingByUserId(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
            ) {
        try {
            PageInfo<BookingResponseDTO> bookingDTOs = bookingService.findByUserId(userId, page, size);
            return ResponseEntity.ok(Result.success("200", bookingDTOs));
        } catch (BookingNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }
}
