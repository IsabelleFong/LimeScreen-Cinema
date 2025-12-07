package com.isabelle.cinema.server.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatch;
import com.github.fge.jsonpatch.JsonPatchException;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import com.isabelle.cinema.common.exception.MovieDuplicateException;
import com.isabelle.cinema.common.exception.MovieNotFoundException;
import com.isabelle.cinema.pojo.dto.MovieDTO;
import com.isabelle.cinema.pojo.entity.MovieEntity;
import com.isabelle.cinema.server.mapper.MovieMapper;
import com.isabelle.cinema.server.mapper.struct.MovieMapperStruct;
import com.isabelle.cinema.server.service.MovieService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class MovieServiceImpl implements MovieService {

    @Autowired
    private MovieMapper movieMapper;

    @Autowired
    private MovieMapperStruct movieMapperStruct;

    @Autowired
    private ObjectMapper objectMapper;

    @Override
    public PageInfo<MovieDTO> findAll(int page, int size) {
        PageHelper.startPage(page, size);
        try {
            // get all the movie entities from the database using mapper
            List<MovieEntity> movieEntities = movieMapper.selectAll();
            // check if there are movies in the database
            if (movieEntities.isEmpty()) {
                throw new MovieNotFoundException("No movies found in database");
            } else {
                // Wrap entities into PageInfo first
                PageInfo<MovieEntity> pageInfo = new PageInfo<>(movieEntities);

                // convert list of movie entities to list of dtos
                List<MovieDTO> movieDTOs = movieMapperStruct.toDTOList(movieEntities);

                // Build a new PageInfo<MovieDTO> with the same metadata
                PageInfo<MovieDTO> dtoPageInfo = new PageInfo<>();
                BeanUtils.copyProperties(pageInfo, dtoPageInfo); // copies pagination metadata
                dtoPageInfo.setList(movieDTOs);

                return dtoPageInfo;
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to retrieve movies from database");
        }
    }

    @Override
    public MovieDTO findOne(Long movieId) {
        try {
            // get the movie with the provided movie id
            MovieEntity movieEntity = movieMapper.selectOne(movieId);
            if (movieEntity == null) {
                throw new MovieNotFoundException("Movie with movie id : " + movieId + " does not exists");
            } else {
                // convert movie entity to movie dto and return movie dto
                return movieMapperStruct.toDTO(movieEntity);
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to retrieve movie with movie id : " + movieId + " from database");
        }
    }

    @Override
    public MovieDTO create(MovieDTO movieDto) {
        try {
            // convert movie dto to movie entity
            MovieEntity movieEntity = movieMapperStruct.toEntity(movieDto);

            // check if the movie already exists in database
            int duplicateMovie = movieMapper.checkDuplicateMovie(movieEntity);
            if (duplicateMovie > 0) {
                throw new MovieDuplicateException("The movie already exists");
            } else {
                // set create date
                movieEntity.setCreateDate(LocalDate.now());
                // insert movie
                movieMapper.insert(movieEntity);
                return movieMapperStruct.toDTO(movieEntity);
            }
        } catch(DataAccessException e) {
            throw new RuntimeException("Failed to insert movie in database");
        }
    }

    @Override
    public MovieDTO update(Long movieId, JsonPatch patch) {
        try {
            // get the movie with the given movie id
            MovieEntity movieEntity = movieMapper.selectOne(movieId);
            // check if the movie with the given movie id exists in database
            if (movieEntity == null) {
                throw new MovieNotFoundException("Movie with movie id: " + movieId + " does not exists");
            } else {
                // convert movie entity to json node
                JsonNode movieNode = objectMapper.valueToTree(movieEntity);
                // apply patch to node
                JsonNode patchedMovieNode = patch.apply(movieNode);
                // convert movie node to movie entity
                MovieEntity patchedMovieEntity = objectMapper.treeToValue(patchedMovieNode, MovieEntity.class);
                // set modified date
                patchedMovieEntity.setModifyDate(LocalDate.now());
                // update movie in database
                movieMapper.update(patchedMovieEntity);
                // return updated movie dto
                return movieMapperStruct.toDTO(patchedMovieEntity);
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to update movie in the database");
        } catch (JsonPatchException e) {
            throw new RuntimeException("Failed to apply patch to json node");
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to convert movie node to movie entity");
        }
    }

    @Override
    public void delete(Long movieId) {
        try {
            // find movie with given movie id
            MovieEntity movieEntity = movieMapper.selectOne(movieId);
            // check if movie exists in database
            if (movieEntity == null) {
                throw new MovieNotFoundException("Movie with movie id: " + movieId + " does not exists");
            } else {
                // delete movie with given movie id in database
                movieMapper.delete(movieId);
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to delete movie in database");
        }
    }

    @Override
    public PageInfo<MovieDTO> findByTitleContainingIgnoreCase(String search, int page, int size) {
        PageHelper.startPage(page, size);
        try {
            // get all the movie entities from the database using mapper
            List<MovieEntity> movieEntities = movieMapper.selectByTitle(search);
            // check if there are movies in the database
            if (movieEntities.isEmpty()) {
                throw new MovieNotFoundException("No movies found in database with the search title");
            } else {
                // Wrap entities into PageInfo first
                PageInfo<MovieEntity> pageInfo = new PageInfo<>(movieEntities);

                // convert list of movie entities to list of dtos
                List<MovieDTO> movieDTOs = movieMapperStruct.toDTOList(movieEntities);

                // Build a new PageInfo<MovieDTO> with the same metadata
                PageInfo<MovieDTO> dtoPageInfo = new PageInfo<>();
                BeanUtils.copyProperties(pageInfo, dtoPageInfo); // copies pagination metadata
                dtoPageInfo.setList(movieDTOs);

                return dtoPageInfo;
            }
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to retrieve movies from database");
        }
    }
}
