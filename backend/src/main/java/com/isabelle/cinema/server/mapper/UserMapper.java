package com.isabelle.cinema.server.mapper;

import com.isabelle.cinema.pojo.entity.UserEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface UserMapper {

    // get all users from database
    @Select("select * from user")
    List<UserEntity> selectAll();

    // get specific user using the given user id from database
    @Select("select * from user where id = #{userId}")
    UserEntity selectOne(Long userId);

    // insert user into database
    @Insert("insert into user (username, password, name, email, sex, date_of_birth, role, create_date, modify_date, create_id, modify_id) values " +
            "(#{username}, #{password}, #{name}, #{email}, #{sex}, #{dateOfBirth}, #{role}, #{createDate}, " +
            "#{modifyDate}, #{createId}, #{modifyId})")
    @Options(useGeneratedKeys = true, keyProperty = "id") // Auto-generate ID
    void insert(UserEntity userEntity);

    // check whether username exists in database
    @Select("select count(*) from user where username = #{username}")
    int checkUsernameExists(String username);

    // check whether email exists in database
    @Select("select count(*) from user where email = #{email}")
    int checkEmailExists(String email);

    // update user in database
    @Update("update user set username = #{username}, password = #{password}, name = #{name}, email = #{email}, sex = #{sex}, " +
            "date_of_birth = #{dateOfBirth}, role = #{role}, create_date = #{createDate}, modify_date = #{modifyDate}, " +
            "create_id = #{createId}, modify_id = #{modifyId} where id = #{id}")
    void update(UserEntity userEntity);

    // delete user in database
    @Delete("delete from user where id = #{userId}")
    void delete(Long userId);

    // find user with given username
    @Select("select * from user where username = #{username}")
    UserEntity selectByUsername(String username);

    // get username based on user id
    @Select("select username from user where id = #{userId}")
    String selectUsernameByUserId(Long userId);

    // get password based on user id
    @Select("select password from user where id = #{userId}")
    String getPassword(Long userId);

    @Update("update user set password = #{newPassword} where id = #{userId}")
    void updatePassword(Long userId, String newPassword);

    // get specific user using email
    @Select("select * from user where email = #{email}")
    UserEntity selectByEmail(String email);
}
