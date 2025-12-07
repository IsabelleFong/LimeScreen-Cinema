package com.isabelle.cinema.server.mapper;

import com.isabelle.cinema.pojo.entity.HallEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface HallMapper {
    // get all halls from database
    @Select("select * from hall")
    List<HallEntity> selectAll();

    // get hall with given hall id
    @Select("select * from hall where id = #{hallId}")
    HallEntity selectOne(Long hallId);

    // check for duplicate halls in the database
    @Select("select count(*) from hall where name = #{name}")
    int checkDuplicateHall(HallEntity hallEntity);

    // insert new hall into database
    @Insert("insert into hall(name,  total_rows, seats_per_row, create_date, modify_date, create_id, modify_id) values " +
            "(#{name}, #{totalRows}, #{seatsPerRow}, #{createDate}, #{modifyDate}, #{createId}, #{modifyId})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(HallEntity hallEntity);

    // update hall in database
    @Update("update hall set name = #{name}, total_rows = #{totalRows}, seats_per_row = #{seatsPerRow}, create_date = #{createDate}, " +
            "modify_date = #{modifyDate}, create_id = #{createId}, modify_id = #{modifyId} where id = #{id}")
    void update(HallEntity hallEntity);

    // delete hall from database
    @Delete("delete from hall where id = #{hallId}")
    void delete(Long hallId);

    // get hall name by id
    @Select("select name from hall where id = #{hallId}")
    String selectHallNameById(Long hallId);
}
