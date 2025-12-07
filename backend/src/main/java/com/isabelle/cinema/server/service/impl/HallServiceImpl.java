package com.isabelle.cinema.server.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatch;
import com.github.fge.jsonpatch.JsonPatchException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.isabelle.cinema.common.exception.HallDuplicateException;
import com.isabelle.cinema.common.exception.HallNotFoundException;
import com.isabelle.cinema.pojo.dto.HallDTO;
import com.isabelle.cinema.pojo.dto.UserResponseDTO;
import com.isabelle.cinema.pojo.entity.HallEntity;
import com.isabelle.cinema.pojo.entity.SeatEntity;
import com.isabelle.cinema.pojo.entity.UserEntity;
import com.isabelle.cinema.server.mapper.HallMapper;
import com.isabelle.cinema.server.mapper.SeatMapper;
import com.isabelle.cinema.server.mapper.struct.HallMapperStruct;
import com.isabelle.cinema.server.service.HallService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class HallServiceImpl implements HallService {

    @Autowired
    private HallMapper hallMapper;

    @Autowired
    private HallMapperStruct hallMapperStruct;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Override
    public PageInfo<HallDTO> findAll(int page, int size) {
        PageHelper.startPage(page, size);
        try {
            // get all hall entities from database using mapper
            List<HallEntity> hallEntities = hallMapper.selectAll();
            // check if there are any hall entities in the database
            if (hallEntities.isEmpty()) {
                throw new HallNotFoundException("No halls found in database");
            } else {
                // Wrap entities into PageInfo first
                PageInfo<HallEntity> pageInfo = new PageInfo<>(hallEntities);

                // convert hall entities to hall dtos
                List<HallDTO> hallDTOs = hallMapperStruct.toDTOList(hallEntities);

                // Build a new PageInfo<HallDTO> with the same metadata
                PageInfo<HallDTO> dtoPageInfo = new PageInfo<>();
                BeanUtils.copyProperties(pageInfo, dtoPageInfo); // copies pagination metadata
                dtoPageInfo.setList(hallDTOs);

                return dtoPageInfo;
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to retrieve halls from database");
        }
    }

    @Override
    public HallDTO findOne(Long hallId) {
        try {
            // get the hall with the given hall id form the database
            HallEntity hallEntity = hallMapper.selectOne(hallId);
            // check if hall exists in database
            if (hallEntity == null) {
                throw new HallNotFoundException("Hall with hall id: " + hallId + " does not exists");
            } else {
                // convert hall entity to hall dto and return it
                return hallMapperStruct.toDTO(hallEntity);
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to retrieve hall with hall id: " + hallId + " from database");
        }
    }

    @Override
    @Transactional
    public HallDTO create(HallDTO hallDTO) {
        try {
            // convert hall dto to hall entity
            HallEntity hallEntity = hallMapperStruct.toEntity(hallDTO);
            // check for duplicate halls in the database
            int duplicateHall = hallMapper.checkDuplicateHall(hallEntity);
            if (duplicateHall > 0) {
                throw new HallDuplicateException("The hall already exists");
            } else {
                // set create date
                hallEntity.setCreateDate(LocalDate.now());
                // create new hall entity in database
                hallMapper.insert(hallEntity);

                // create seats for hall
                char startRow = 'A';
                for (int i = 0; i < hallEntity.getTotalRows(); i++) {
                    char seatRow = (char) (startRow + i);
                    for (int j = 1; j <= hallEntity.getSeatsPerRow(); j++) {
                        SeatEntity seatEntity = new SeatEntity();
                        seatEntity.setHallId(hallEntity.getId());
                        seatEntity.setSeatRow(seatRow);
                        seatEntity.setSeatNumber(j);
                        seatMapper.insert(seatEntity);
                    }
                }

                // convert hall entity to hall dto and return it
                return hallMapperStruct.toDTO(hallEntity);
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to create new hall in database" + e.getMessage());
        }
    }

    @Override
    public HallDTO update(Long hallId, JsonPatch patch) {
        try {
            // get the hall with the given hall id
            HallEntity hallEntity = hallMapper.selectOne(hallId);
            // check if hall exists in database
            if (hallEntity == null) {
                throw new HallNotFoundException("Hall with hall id: " + hallId + " does not exists");
            } else {
                // convert hall entity to json node
                JsonNode hallNode = objectMapper.valueToTree(hallEntity);
                // apply patch to json node
                JsonNode patchedHallNode = patch.apply(hallNode);
                // convert json node to entity
                HallEntity patchedHallEntity = objectMapper.treeToValue(patchedHallNode, HallEntity.class);
                // set modified date
                patchedHallEntity.setModifyDate(LocalDate.now());
                // update hall in database
                hallMapper.update(patchedHallEntity);
                // convert hall entity to hall dto and return it
                return hallMapperStruct.toDTO(patchedHallEntity);
            }
        } catch (JsonPatchException e) {
            throw new RuntimeException("Failed to apply patch to json node" + e.getMessage());
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert json node to hall entity");
        }
    }

    @Override
    @Transactional
    public void delete(Long hallId) {
        try {
            // get hall with given hall id
            HallEntity hallEntity = hallMapper.selectOne(hallId);
            // check if hall exists in database
            if (hallEntity == null) {
                throw new HallNotFoundException("Hall with hall id: " + hallId + " does not exists");
            } else {
                // delete hall
                hallMapper.delete(hallId);
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to delete hall from database" + e.getMessage());
        }
    }
}
