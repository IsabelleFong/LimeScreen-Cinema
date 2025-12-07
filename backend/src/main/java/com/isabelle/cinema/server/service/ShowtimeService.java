package com.isabelle.cinema.server.service;

import com.github.fge.jsonpatch.JsonPatch;
import com.github.pagehelper.PageInfo;
import com.isabelle.cinema.pojo.dto.ShowtimeDTO;

import java.util.List;

public interface ShowtimeService {
    PageInfo<ShowtimeDTO> findAll(int page, int size);
    ShowtimeDTO findOne(Long showtimeId);
    List<ShowtimeDTO> findByMovieId(Long movieId);
    ShowtimeDTO create(ShowtimeDTO showtimeDTO);
    ShowtimeDTO update(Long showtimeId, JsonPatch patch);
    void delete(Long showtimeId);
}
