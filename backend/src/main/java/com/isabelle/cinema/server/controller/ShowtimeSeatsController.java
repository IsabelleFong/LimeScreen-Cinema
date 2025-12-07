package com.isabelle.cinema.server.controller;

import com.isabelle.cinema.common.exception.ShowtimeSeatNotFoundException;
import com.isabelle.cinema.common.result.Result;
import com.isabelle.cinema.pojo.dto.LockRequestDTO;
import com.isabelle.cinema.pojo.dto.ShowtimeDTO;
import com.isabelle.cinema.pojo.dto.ShowtimeSeatDTO;
import com.isabelle.cinema.server.service.ShowtimeSeatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/seats")
public class ShowtimeSeatsController {

    @Autowired
    private ShowtimeSeatService showtimeSeatService;

    @RequestMapping("/{showtimeId}")
    public ResponseEntity<Result<List<ShowtimeSeatDTO>>> getShowtimeSeats(@PathVariable Long showtimeId) {
        try {
            List<ShowtimeSeatDTO> showtimeSeatDTOs = showtimeSeatService.findByShowtimeId(showtimeId);
            return ResponseEntity.ok(Result.success("200", showtimeSeatDTOs));
        } catch (ShowtimeSeatNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @PostMapping("/lock")
    public ResponseEntity<String> lockShowtimeSeat(@RequestBody LockRequestDTO lockRequestDTO) {
        try {
            boolean locked = showtimeSeatService.lockSeat(lockRequestDTO);
            return ResponseEntity.ok("Seat(s) locked successfully");
        } catch (ShowtimeSeatNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }

    @DeleteMapping("/unlock")
    public ResponseEntity<String> unlockShowTimeSeat(@RequestBody LockRequestDTO lockRequestDTO) {
        try {
            boolean unlocked = showtimeSeatService.unlockSeat(lockRequestDTO);
            return ResponseEntity.ok("Seat(s) unlocked successfully");
        } catch (ShowtimeSeatNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
