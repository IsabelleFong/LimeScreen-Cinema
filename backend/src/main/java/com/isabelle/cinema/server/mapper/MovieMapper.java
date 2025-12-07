package com.isabelle.cinema.server.mapper;

import com.isabelle.cinema.pojo.entity.MovieEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MovieMapper {

    // get all movies from database
    @Select("select * from movie")
    List<MovieEntity> selectAll();

    // get movie with the provided movie id
    @Select("select * from movie where id = #{movieId}")
    MovieEntity selectOne(Long movieId);

    // insert new movie into database
    @Insert("insert into movie (title, genre, duration, release_date, description, poster_url, ticket_price, " +
            "create_date, modify_date, create_id, modify_id) values " +
            "(#{title}, #{genre}, #{duration}, #{releaseDate}, #{description}, #{posterURL}, #{ticketPrice}, " +
            "#{createDate}, #{modifyDate}, #{createId}, #{modifyId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(MovieEntity movieEntity);

    // check duplicate movie entry using movie title and release date
    @Select("select count(*) from movie where title = #{title} and release_date = #{releaseDate}")
    int checkDuplicateMovie(MovieEntity movieEntity);

    // update movie
    @Update("update movie set title = #{title}, genre = #{genre}, duration = #{duration}, release_date = #{releaseDate}, " +
            "description = #{description}, poster_url = #{posterURL}, ticket_price = #{ticketPrice}, " +
            "create_date = #{createDate}, modify_date = #{modifyDate}, create_id = #{createId}, modify_id = #{modifyId} " +
            "where id = #{id}")
    void update(MovieEntity patchedMovieEntity);

    // delete movie
    @Delete("delete from movie where id = #{movieId}")
    void delete(Long movieId);

    // get movie title by id
    @Select("select title from movie where id = #{movieId}")
    String selectTitleById(Long movieId);

    @Select("select * from movie where lower(title) like concat('%', lower(#{title}), '%')")
    List<MovieEntity> selectByTitle(String search);

    // get posterURL by id
    @Select("select poster_url from movie where id = #{movieId}")
    String selectPosterURLById(Long movieId);
}