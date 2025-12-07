package com.isabelle.cinema.server.service;

import com.isabelle.cinema.pojo.dto.LockRequestDTO;
import com.isabelle.cinema.pojo.dto.ShowtimeSeatDTO;

import java.util.List;

public interface ShowtimeSeatService {
    List<ShowtimeSeatDTO> findByShowtimeId(Long showtimeId);
    boolean lockSeat(LockRequestDTO lockRequestDTO);
    boolean unlockSeat(LockRequestDTO lockRequestDTO);
}
