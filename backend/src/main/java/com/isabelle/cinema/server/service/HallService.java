package com.isabelle.cinema.server.service;

import com.github.fge.jsonpatch.JsonPatch;
import com.github.pagehelper.PageInfo;
import com.isabelle.cinema.pojo.dto.HallDTO;

public interface HallService {
    PageInfo<HallDTO> findAll(int page, int size);
    HallDTO findOne(Long hallId);
    HallDTO create(HallDTO hallDTO);
    HallDTO update(Long hallId, JsonPatch patch);
    void delete(Long hallId);
}
