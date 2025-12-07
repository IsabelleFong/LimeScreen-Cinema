package com.isabelle.cinema.server.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatch;
import com.github.fge.jsonpatch.JsonPatchException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.isabelle.cinema.common.exception.ShowtimeDuplicateException;
import com.isabelle.cinema.common.exception.ShowtimeNotFoundException;
import com.isabelle.cinema.pojo.dto.MovieDTO;
import com.isabelle.cinema.pojo.dto.ShowtimeDTO;
import com.isabelle.cinema.pojo.entity.MovieEntity;
import com.isabelle.cinema.pojo.entity.ShowtimeEntity;
import com.isabelle.cinema.pojo.entity.ShowtimeSeatEntity;
import com.isabelle.cinema.server.mapper.*;
import com.isabelle.cinema.server.mapper.struct.ShowtimeMapperStruct;
import com.isabelle.cinema.server.service.ShowtimeService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class ShowtimeServiceImpl implements ShowtimeService {

    @Autowired
    private ShowtimeMapper showtimeMapper;

    @Autowired
    private ShowtimeMapperStruct showtimeMapperStruct;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ShowtimeSeatMapper showtimeSeatMapper;

    @Autowired
    private SeatMapper seatMapper;

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private HallMapper hallMapper;

    @Override
    public PageInfo<ShowtimeDTO> findAll(int page, int size) {
        PageHelper.startPage(page, size);
        try {
            // get all showtime from database
            List<ShowtimeEntity> showtimeEntities = showtimeMapper.selectAll();
            // check if showtime exists in database
            if (showtimeEntities.isEmpty()) {
                throw new ShowtimeNotFoundException("No showtime found in database");
            } else {
                // Wrap entities into PageInfo first
                PageInfo<ShowtimeEntity> pageInfo = new PageInfo<>(showtimeEntities);

                // convert showtime entities list to dto list
                List<ShowtimeDTO> showtimeDTOs = showtimeMapperStruct.toDTOList(showtimeEntities);

                // set movie title and hall name
                for (ShowtimeDTO showtimeDTO : showtimeDTOs) {
                    showtimeDTO.setMovieTitle(movieMapper.selectTitleById(showtimeDTO.getMovieId()));
                    showtimeDTO.setHallName(hallMapper.selectHallNameById(showtimeDTO.getHallId()));
                }

                // Build a new PageInfo<ShowtimeDTO> with the same metadata
                PageInfo<ShowtimeDTO> dtoPageInfo = new PageInfo<>();
                BeanUtils.copyProperties(pageInfo, dtoPageInfo); // copies pagination metadata
                dtoPageInfo.setList(showtimeDTOs);

                return dtoPageInfo;
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to retrieve showtime from database" + e.getMessage());
        }
    }

    @Override
    public ShowtimeDTO findOne(Long showtimeId) {
        try {
            // get showtime with given showtime id
            ShowtimeEntity showtimeEntity = showtimeMapper.selectOne(showtimeId);
            // check if showtime exists in database
            if (showtimeEntity == null) {
                throw new ShowtimeNotFoundException("Showtime with showtime id: " + showtimeId + " does not exists");
            } else {
                // convert showtime entity to showtime dto and return it
                ShowtimeDTO showtimeDTO = showtimeMapperStruct.toDTO(showtimeEntity);
                showtimeDTO.setMovieTitle(movieMapper.selectTitleById(showtimeDTO.getMovieId()));
                showtimeDTO.setHallName(hallMapper.selectHallNameById(showtimeDTO.getHallId()));
                return showtimeDTO;

            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to retrieve showtime with showtime id: " + showtimeId + " from the database");
        }
    }

    @Override
    public List<ShowtimeDTO> findByMovieId(Long movieId) {
        try {
            // get all showtime of the movie with the given movie id
            List<ShowtimeEntity> showtimeEntities = showtimeMapper.selectByMovieId(movieId);
            // check if showtime of the movie with the given movie id exists in database
            if (showtimeEntities.isEmpty()) {
                throw new ShowtimeNotFoundException("No showtime found for movie with movie id: " + movieId
                        + " in database");
            } else {
                // convert showtime entities list ot showtime dto list
                List<ShowtimeDTO> showtimeDTOs = showtimeMapperStruct.toDTOList(showtimeEntities);
                // set movie title and hall name for each showtime dto
                String movieTitle = movieMapper.selectTitleById(movieId);
                for (ShowtimeDTO showtimeDTO : showtimeDTOs) {
                    showtimeDTO.setMovieTitle(movieTitle);
                    showtimeDTO.setHallName(hallMapper.selectHallNameById(showtimeDTO.getHallId()));
                }
                return showtimeDTOs;
            }
        } catch(DataAccessException e) {
            throw new RuntimeException("Failed to retrieve showtime for movie with movie id: " + movieId
                    + " from database");
        }
    }

    @Override
    @Transactional
    public ShowtimeDTO create(ShowtimeDTO showtimeDTO) {
        try {
            // convert showtime dto to showtime entity
            ShowtimeEntity showtimeEntity = showtimeMapperStruct.toEntity(showtimeDTO);
            // check for duplicate showtime in database
            int duplicateShowtime = showtimeMapper.checkDuplicateShowtime(showtimeEntity);
            if (duplicateShowtime > 0) {
                throw new ShowtimeDuplicateException("The showtime already exists in database");
            } else {
                // set create date
                showtimeEntity.setCreateDate(LocalDate.now());
                // create new showtime in database
                showtimeMapper.insert(showtimeEntity);

                // get all seat ids for the hall for the showtime
                Long hallId = showtimeEntity.getHallId();
                List<Long> seatIds = seatMapper.selectSeatIdsByHallId(hallId);

                // create showtime seats with status
                for (Long seatId: seatIds) {
                    ShowtimeSeatEntity showtimeSeatEntity = new ShowtimeSeatEntity();
                    showtimeSeatEntity.setShowtimeId(showtimeEntity.getId());
                    showtimeSeatEntity.setSeatId(seatId);
                    showtimeSeatEntity.setStatus("available");
                    showtimeSeatMapper.insert(showtimeSeatEntity);
                }

                // convert showtime entity to showtime dto and return it
                ShowtimeDTO createdShowtimeDTO = showtimeMapperStruct.toDTO(showtimeEntity);
                createdShowtimeDTO.setMovieTitle(movieMapper.selectTitleById(showtimeDTO.getMovieId()));
                createdShowtimeDTO.setHallName(hallMapper.selectHallNameById(showtimeDTO.getHallId()));
                return createdShowtimeDTO;
            }
        } catch(DataAccessException e) {
            throw new RuntimeException("Failed to create showtime in database" + e.getMessage());
        }
    }

    @Override
    public ShowtimeDTO update(Long showtimeId, JsonPatch patch) {
        try {
            // get showtime with given showtime id
            ShowtimeEntity showtimeEntity = showtimeMapper.selectOne(showtimeId);
            // check if showtime exists in database
            if (showtimeEntity == null) {
                throw new ShowtimeNotFoundException("Showtime with showtime id: " + showtimeId + " does not exists");
            } else {
                // convert showtime entity to json node
                JsonNode showtimeNode = objectMapper.valueToTree(showtimeEntity);
                // apply patch to json node
                JsonNode patchedShowtimeNode = patch.apply(showtimeNode);
                // convert json node to showtime entity
                ShowtimeEntity updatedShowtimeEntity = objectMapper.treeToValue(patchedShowtimeNode, ShowtimeEntity.class);
                // set modified date
                updatedShowtimeEntity.setModifyDate(LocalDate.now());
                // update showtime entity in database
                showtimeMapper.update(updatedShowtimeEntity);
                // convert showtime entity to showtime dto
                ShowtimeDTO showtimeDTO = showtimeMapperStruct.toDTO(updatedShowtimeEntity);
                // set movie title and hall name
                showtimeDTO.setMovieTitle(movieMapper.selectTitleById(showtimeDTO.getMovieId()));
                showtimeDTO.setHallName(hallMapper.selectHallNameById(showtimeDTO.getHallId()));
                return showtimeDTO;
            }
        } catch (JsonPatchException e) {
            throw new RuntimeException("Failed to apply patch to json node");
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert json node to showtime entity");
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to update showtime in database");
        }
    }

    @Override
    public void delete(Long showtimeId) {
        try {
            // get showtime with given showtime id
            ShowtimeEntity showtimeEntity = showtimeMapper.selectOne(showtimeId);
            // check if showtime exists in database
            if (showtimeEntity == null) {
                throw new ShowtimeNotFoundException("Showtime with showtime id: " + showtimeId + " does not exists");
            } else {
                // delete showtime in database
                showtimeMapper.delete(showtimeId);
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to delete showtime in database");
        }
    }
}
