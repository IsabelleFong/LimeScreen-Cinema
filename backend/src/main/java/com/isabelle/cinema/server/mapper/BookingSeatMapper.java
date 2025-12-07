package com.isabelle.cinema.server.mapper;

import com.isabelle.cinema.pojo.entity.BookingSeatEntity;
import com.isabelle.cinema.pojo.entity.SeatEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface BookingSeatMapper {

    // insert booking seat into database
    @Insert("insert into booking_seat (booking_id, seat_id) values (#{bookingId}, #{seatId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void create(BookingSeatEntity bookingSeatEntity);

    // get all seats
    @Select("select * from seat inner join booking_seat on seat.id = booking_seat.seat_id " +
            "where booking_seat.booking_id = #{bookingId}")
    List<SeatEntity> selectSeatByBookingId(Long bookingId);
}
