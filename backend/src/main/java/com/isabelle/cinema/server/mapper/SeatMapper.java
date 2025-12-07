package com.isabelle.cinema.server.mapper;

import com.isabelle.cinema.pojo.entity.SeatEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SeatMapper {
    // insert seat into database
    @Insert("insert into seat (hall_id, seat_row, seat_number) values (#{hallId}, #{seatRow}, #{seatNumber})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(SeatEntity seatEntity);

    // get seat ids by hall id
    @Select("select id from seat where hall_id = #{hallId}")
    List<Long> selectSeatIdsByHallId(Long hallId);

    // get seat row by seat id
    @Select("select seat_row from seat where id = #{seatId}")
    Character selectSeatRowBySeatId(Long seatId);

    // get seat number by seat id
    @Select("select seat_number from seat where id = #{seatId}")
    Integer selectSeatNumberBySeatId(Long seatId);
}
