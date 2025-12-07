package com.isabelle.cinema.server.controller;

import com.github.pagehelper.PageInfo;
import com.isabelle.cinema.common.exception.MovieNotFoundException;
import com.isabelle.cinema.common.result.Result;
import com.isabelle.cinema.pojo.dto.MovieDTO;
import com.isabelle.cinema.server.service.MovieService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/movies")
public class MovieController {

    @Autowired
    private MovieService movieService;

    @GetMapping
    public ResponseEntity<Result<PageInfo<MovieDTO>>> getMovies(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) String search) {

        try {
            PageInfo<MovieDTO> movieDTOs;
            if (search != null && !search.isEmpty()) {
                movieDTOs = movieService.findByTitleContainingIgnoreCase(search, page, size);
            } else {
                movieDTOs = movieService.findAll(page, size);
            }
            return ResponseEntity.ok(Result.success("200", movieDTOs));
        } catch (MovieNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Result.error("500", e.getMessage()));
        }
    }

    @GetMapping("/{movieId}")
    public ResponseEntity<Result<MovieDTO>> getMovie(@PathVariable Long movieId) {
        try {
            MovieDTO movieDTO = movieService.findOne(movieId);
            return ResponseEntity.ok(Result.success("200", movieDTO));
        } catch (MovieNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Result.error("500",
                    e.getMessage()));
        }
    }
}
