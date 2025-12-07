package com.isabelle.cinema.server.service;

import com.isabelle.cinema.pojo.dto.BillplzCallbackDTO;

public interface PaymentService {
    String create(BillplzCallbackDTO request);
    Boolean checkExist(String billId);
}
