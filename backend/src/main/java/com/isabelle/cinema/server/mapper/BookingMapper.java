package com.isabelle.cinema.server.mapper;

import com.isabelle.cinema.pojo.entity.BookingEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface BookingMapper {
    // insert new booking
    @Insert("insert into booking (user_id, showtime_id, total_price, create_date, create_id) values " +
            "(#{userId}, #{showtimeId}, #{totalPrice}, #{createDate}, #{createId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void create(BookingEntity bookingEntity);

    // get booking by booking id
    @Select("select * from booking where id = #{bookingId}")
    BookingEntity selectOne(Long bookingId);

    // get booking by user id
    @Select("select * from booking where user_id = #{userId}")
    List<BookingEntity> selectByUserId(Long userId);

    // get all bookings
    @Select("select * from booking")
    List<BookingEntity> selectAll();

    // update bill id to booking
    @Update("update booking SET billplz_id = #{billplzId} where id = #{bookingId}")
    void updateBillId(Long bookingId, String billplzId);

    // update booking status using billplz id
    @Update("update booking SET status = #{bookingStatus} where billplz_id = #{billplzId}")
    void updateBookingStatus(String billplzId, String bookingStatus);

    // get booking by billplz id
    @Select("select * from booking where billplz_id = #{billId}")
    BookingEntity selectByBillplzId(String billplzId);
}
