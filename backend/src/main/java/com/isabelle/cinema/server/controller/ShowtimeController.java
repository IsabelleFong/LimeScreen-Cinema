package com.isabelle.cinema.server.controller;

import com.isabelle.cinema.common.exception.MovieNotFoundException;
import com.isabelle.cinema.common.exception.ShowtimeNotFoundException;
import com.isabelle.cinema.common.result.Result;
import com.isabelle.cinema.pojo.dto.MovieDTO;
import com.isabelle.cinema.pojo.dto.ShowtimeDTO;
import com.isabelle.cinema.server.service.ShowtimeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/showtimes")
public class ShowtimeController {

    @Autowired
    private ShowtimeService showtimeService;

    @GetMapping
    public ResponseEntity<Result<List<ShowtimeDTO>>> getShowtimesByMovieId(@RequestParam Long movieId) {
        try {
            List<ShowtimeDTO> showtimeDTOs = showtimeService.findByMovieId(movieId);
            return ResponseEntity.ok(Result.success("200", showtimeDTOs));
        } catch (ShowtimeNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @GetMapping("/{showtimeId}")
    public ResponseEntity<Result<ShowtimeDTO>> getShowtime(@PathVariable Long showtimeId) {
        try {
            ShowtimeDTO showtimeDTO = showtimeService.findOne(showtimeId);
            return ResponseEntity.ok(Result.success("200", showtimeDTO));
        } catch (ShowtimeNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }
}


