package com.isabelle.cinema.server.controller;

import com.github.fge.jsonpatch.JsonPatch;
import com.github.pagehelper.PageInfo;
import com.isabelle.cinema.common.exception.*;
import com.isabelle.cinema.common.result.Result;
import com.isabelle.cinema.pojo.dto.*;
import com.isabelle.cinema.server.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private UserService userService;

    @Autowired
    private MovieService movieService;

    @Autowired
    private HallService hallService;

    @Autowired
    private ShowtimeService showtimeService;

    @Autowired
    private BookingService bookingService;

    @GetMapping("/users")
    public ResponseEntity<Result<PageInfo<UserResponseDTO>>> getUsers(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            PageInfo<UserResponseDTO> userResponseDTOs = userService.findAll(page, size);
            return ResponseEntity.ok(Result.success("200", userResponseDTOs));
        } catch(UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch(RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @GetMapping("/users/{userId}")
    public ResponseEntity<Result<UserResponseDTO>> getUser(@PathVariable Long userId) {
        try {
            UserResponseDTO userResponseDTO = userService.findOne(userId);
            return ResponseEntity.ok(Result.success("200", userResponseDTO));
        } catch(UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch(RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @PostMapping("/users")
    public ResponseEntity<Result<UserResponseDTO>> addUser(@RequestBody UserDTO userDTO) {
        try {
            UserResponseDTO createdUserDTO = userService.create(userDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(Result.success("201", createdUserDTO));
        } catch (UserDuplicateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Result.error("400", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @PatchMapping("/users/{userId}")
    public ResponseEntity<Result<UserResponseDTO>> updateUser(@PathVariable Long userId, @RequestBody JsonPatch patch) {
        try {
            UserResponseDTO updatedUserDTO = userService.update(userId, patch);
            return ResponseEntity.ok(Result.success("200", updatedUserDTO));
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("505", e.getMessage()));
        }
    }

    @DeleteMapping("/users/{userId}")
    public ResponseEntity<Result<UserDTO>> deleteUser(@PathVariable Long userId) {
        try {
            userService.delete(userId);
            return ResponseEntity.noContent().build();
        } catch (UserNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @PostMapping("/movies")
    public ResponseEntity<Result<MovieDTO>> addMovie(@RequestBody MovieDTO movieDTO) {
        try {
            MovieDTO createdMovieDTO = movieService.create(movieDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(Result.success("201", createdMovieDTO));
        } catch (MovieDuplicateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Result.error("400", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @PatchMapping("/movies/{movieId}")
    public ResponseEntity<Result<MovieDTO>> updateMovie(@PathVariable Long movieId, @RequestBody JsonPatch patch) {
        try {
            MovieDTO movieDTO = movieService.update(movieId, patch);
            return ResponseEntity.ok(Result.success("200", movieDTO));
        } catch (MovieNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @DeleteMapping("/movies/{movieId}")
    public ResponseEntity<Result<MovieDTO>> deleteMovie(@PathVariable Long movieId) {
        try {
            movieService.delete(movieId);
            return ResponseEntity.noContent().build();
        } catch (MovieNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @GetMapping("/halls")
    public ResponseEntity<Result<PageInfo<HallDTO>>> getHalls(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        try {
            PageInfo<HallDTO> hallDTOs = hallService.findAll(page, size);
            return ResponseEntity.ok(Result.success("200", hallDTOs));
        } catch (HallNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

//    @GetMapping("/halls/{hallId}")
//    public ResponseEntity<Result<HallDTO>> getHall(@PathVariable Long hallId) {
//        try {
//            HallDTO hallDTO = hallService.findOne(hallId);
//            return ResponseEntity.ok(Result.success("200", hallDTO));
//        } catch (HallNotFoundException e) {
//            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
//        } catch (RuntimeException e) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(Result.error("500", e.getMessage()));
//        }
//    }

    @PostMapping("/halls")
    public ResponseEntity<Result<HallDTO>> addHall(@RequestBody HallDTO hallDTO) {
        try {
            HallDTO createdHallDTO = hallService.create(hallDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(Result.success("201", createdHallDTO));
        } catch (HallDuplicateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Result.error("400", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @PatchMapping("/halls/{hallId}")
    public ResponseEntity<Result<HallDTO>> updateHall(@PathVariable Long hallId, @RequestBody JsonPatch patch) {
        try {
            HallDTO hallDTO = hallService.update(hallId, patch);
            return ResponseEntity.ok(Result.success("200", hallDTO));
        } catch (HallNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @DeleteMapping("/halls/{hallId}")
    public ResponseEntity<Result<HallDTO>> deleteHall(@PathVariable Long hallId) {
        try {
            hallService.delete(hallId);
            return ResponseEntity.noContent().build();
        } catch (HallNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @GetMapping("/showtimes")
    public ResponseEntity<Result<PageInfo<ShowtimeDTO>>> getShowtimes (
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            PageInfo<ShowtimeDTO> showtimeDTOs = showtimeService.findAll(page, size);
            return ResponseEntity.ok(Result.success("200", showtimeDTOs));
        } catch (ShowtimeNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @PostMapping("/showtimes")
    public ResponseEntity<Result<ShowtimeDTO>> addShowtime(@RequestBody ShowtimeDTO showtimeDTO) {
        try {
            ShowtimeDTO createdShowtimeDTO = showtimeService.create(showtimeDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(Result.success("201", createdShowtimeDTO));
        } catch (ShowtimeDuplicateException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Result.error("400", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @PatchMapping("/showtimes/{showtimeId}")
    public ResponseEntity<Result<ShowtimeDTO>> updateShowtime(@PathVariable Long showtimeId,
                                                              @RequestBody JsonPatch patch)
    {
        try {
            ShowtimeDTO showtimeDTO = showtimeService.update(showtimeId, patch);
            return ResponseEntity.ok(Result.success("200", showtimeDTO));
        } catch (ShowtimeNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @DeleteMapping("/showtimes/{showtimeId}")
    public ResponseEntity<Result<ShowtimeDTO>> deleteShowtime(@PathVariable Long showtimeId) {
        try {
            showtimeService.delete(showtimeId);
            return ResponseEntity.noContent().build();
        } catch (ShowtimeNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @GetMapping("/bookings")
    public ResponseEntity<Result<PageInfo<BookingResponseDTO>>> getBookings(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        try {
            PageInfo<BookingResponseDTO> bookingResponseDTOs = bookingService.findAll(page, size);
            return ResponseEntity.ok(Result.success("200", bookingResponseDTOs));
        } catch (BookingNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }

    @GetMapping("/bookings/{bookingId}")
    public ResponseEntity<Result<BookingResponseDTO>> getBooking(@PathVariable Long bookingId) {
        try {
            BookingResponseDTO bookingResponseDTO = bookingService.findOne(bookingId);
            return ResponseEntity.ok(Result.success("200", bookingResponseDTO));
        } catch (BookingNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }
}
