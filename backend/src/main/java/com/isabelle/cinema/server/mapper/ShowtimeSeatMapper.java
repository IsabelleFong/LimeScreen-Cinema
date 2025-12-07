package com.isabelle.cinema.server.mapper;

import com.isabelle.cinema.pojo.entity.SeatEntity;
import com.isabelle.cinema.pojo.entity.ShowtimeSeatEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ShowtimeSeatMapper {
    // insert showtime seat
    @Insert("insert into showtime_seat (showtime_id, seat_id, status) values (#{showtimeId}, #{seatId}, #{status})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(ShowtimeSeatEntity showtimeSeatEntity);

    // get seats by showtime id
    @Select("select * from showtime_seat where showtime_id = #{showtimeId}")
    List<ShowtimeSeatEntity> selectByShowtimeId(Long showtimeId);

    // get seat by id
    @Select("select * from showtime_seat where id = #{showtimeSeatId}")
    ShowtimeSeatEntity selectOne(Long showtimeSeatId);

    // update status of seat to locked
    @Update("update showtime_seat set status = 'locked' where id = #{showtimeSeatId}")
    void updateStatusToLocked(Long showtimeSeatId);

    // update status of seat to available
    @Update("update showtime_seat set status = 'available' where id = #{showtimeSeatId}")
    void updateStatusToAvailable(Long showtimeSeatId);

    // update status of seat to booked
    @Update("update showtime_seat set status = 'booked' where id = #{showtimeSeatId}")
    void updateStatusToBooked(Long showtimeSeatId);

    // get seat details from by showtime seat id
    @Select("select * from seat inner join showtime_seat on seat.id = showtime_seat.seat_id " +
            "where showtime_seat.id = #{showtimeSeatId}")
    SeatEntity selectSeatByShowtimeSeatId(Long showtimeSeatId);

    // get showtime seat by seat id
    @Select("select * from showtime_seat inner join seat on showtime_seat.seat_id = seat.id where showtime_seat.seat_id = #{seatId}")
    ShowtimeSeatEntity selectShowtimeSeatBySeatId(Long seatId);

    @Update("update showtime_seat set status = 'locked', locked_at = NOW() where id = #{showtimeSeatId}")
    void updateLockedAt(Long showtimeSeatId);

    @Update("update showtime_seat set status = 'available', locked_at = NULL where status = 'locked' AND locked_at <= NOW() - INTERVAL 5 MINUTE")
    void unlockExpiredSeats();
}
