package com.isabelle.cinema.server.controller;

import com.isabelle.cinema.common.exception.HallNotFoundException;
import com.isabelle.cinema.common.result.Result;
import com.isabelle.cinema.pojo.dto.HallDTO;
import com.isabelle.cinema.server.service.HallService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/halls")
public class HallController {
    @Autowired
    private HallService hallService;

    @GetMapping("/{hallId}")
    public ResponseEntity<Result<HallDTO>> getHall(@PathVariable Long hallId) {
        try {
            HallDTO hallDTO = hallService.findOne(hallId);
            return ResponseEntity.ok(Result.success("200", hallDTO));
        } catch (HallNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Result.error("404", e.getMessage()));
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Result.error("500", e.getMessage()));
        }
    }
}
