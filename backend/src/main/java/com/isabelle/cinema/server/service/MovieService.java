package com.isabelle.cinema.server.service;

import com.github.fge.jsonpatch.JsonPatch;
import com.github.pagehelper.PageInfo;
import com.isabelle.cinema.pojo.dto.MovieDTO;

public interface MovieService {
    PageInfo<MovieDTO> findAll(int page, int size);
    MovieDTO findOne(Long movieId);
    MovieDTO create(MovieDTO movieDto);
    MovieDTO update(Long movieId, JsonPatch patch);
    void delete(Long movieId);
    PageInfo<MovieDTO> findByTitleContainingIgnoreCase(String search, int page, int size);
}
