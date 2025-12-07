package com.isabelle.cinema.server.service.impl;

import com.isabelle.cinema.pojo.dto.BillplzCallbackDTO;
import com.isabelle.cinema.pojo.dto.BillplzCallbackRequest;
import com.isabelle.cinema.pojo.entity.PaymentEntity;
import com.isabelle.cinema.pojo.entity.UserEntity;
import com.isabelle.cinema.server.mapper.PaymentMapper;
import com.isabelle.cinema.server.mapper.UserMapper;
import com.isabelle.cinema.server.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.parameters.P;
import org.springframework.stereotype.Service;

@Service
public class PaymentServiceImpl implements PaymentService {

    @Autowired
    private PaymentMapper paymentMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public String create(BillplzCallbackDTO callbackDTO) {
        if ("paid".equals(callbackDTO.getState())) {
            try {
                // get user details (id)
                UserEntity userEntity = userMapper.selectByEmail(callbackDTO.getEmail());

                // convert request into payment entity
                PaymentEntity paymentEntity = new PaymentEntity(callbackDTO.getId(), callbackDTO.getCollection_id(),
                        userEntity.getId(), Double.parseDouble(callbackDTO.getPaid_amount()) / 100,
                        callbackDTO.getPaid_at());

                // insert payment entity into database
                paymentMapper.insert(paymentEntity);

                return "Payment Added Successfully";
            } catch (DataAccessException e) {
                throw new RuntimeException("Failed to insert payment into database: " + e.getMessage());
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage());
            }

        } else {
            throw new RuntimeException("Incomplete Bill Object Returned");
        }
    }

    @Override
    public Boolean checkExist(String billplzId) {
        try {
            int paymentExist = paymentMapper.checkExist(billplzId);
            return paymentExist > 0;
        } catch (DataAccessException e) {
            throw new RuntimeException("Failed to check payment in database: " + e.getMessage());
        } catch (Exception e) {
            throw new RuntimeException(e.getMessage());
        }
    }
}
