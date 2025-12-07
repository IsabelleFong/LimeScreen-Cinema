package com.isabelle.cinema.server.mapper;

import com.isabelle.cinema.pojo.dto.ShowtimeDTO;
import com.isabelle.cinema.pojo.entity.ShowtimeEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ShowtimeMapper {
    // get all showtime from the database
    @Select("select * from showtime")
    List<ShowtimeEntity> selectAll();

    // get showtime using showtime id
    @Select("select * from showtime where id = #{showtimeId}")
    ShowtimeEntity selectOne(Long showtimeId);

    // get showtime for movie with given movie id
    @Select("select * from showtime where movie_id = #{movieId}")
    List<ShowtimeEntity> selectByMovieId(Long movieId);

    // check for duplicate showtime in database
    @Select("select count(*) from showtime where movie_id = #{movieId} and hall_id = #{hallId} and show_date = #{showDate} and show_time = #{showTime}")
    int checkDuplicateShowtime(ShowtimeEntity showtimeEntity);

    // insert new showtime into database
    @Insert("insert into showtime (movie_id, hall_id, show_date, show_time, create_date, modify_date, create_id, modify_id) " +
            "values (#{movieId}, #{hallId}, #{showDate}, #{showTime}, #{createDate}, #{modifyDate} ,#{createId}, #{modifyId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(ShowtimeEntity showtimeEntity);

    // update showtime
    @Update("update showtime set movie_id = #{movieId}, hall_id = #{hallId}, show_date = #{showDate}, " +
            "show_time = #{showTime}, create_date = #{createDate}, modify_date = #{modifyDate}, create_id = #{createId}, " +
            "modify_id = #{modifyId} where id = #{id}")
    void update(ShowtimeEntity updatedShowtimeEntity);

    // delete showtime
    @Delete("delete from showtime where id = #{showtimeId}")
    void delete(Long showtimeId);
}
