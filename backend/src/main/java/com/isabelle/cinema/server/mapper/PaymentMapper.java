package com.isabelle.cinema.server.mapper;

import com.isabelle.cinema.pojo.entity.PaymentEntity;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface PaymentMapper {

    // insert new payment into database
    @Insert("insert into payment (billplz_id, collection_id, user_id, amount, payment_datetime) VALUES " +
            "(#{billplzId}, #{collectionId}, #{userId}, #{amount}, #{paymentDatetime})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(PaymentEntity paymentEntity);

    // check if payment exists
    @Select("select count(*) from payment where billplz_id = #{billplzId}")
    int checkExist(String billplzId);
}