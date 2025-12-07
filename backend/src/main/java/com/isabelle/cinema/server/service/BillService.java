package com.isabelle.cinema.server.service;

import com.isabelle.cinema.pojo.dto.BillDTO;
import com.isabelle.cinema.pojo.dto.BillplzResponseDTO;

public interface BillService {
    BillplzResponseDTO createBill(BillDTO billDTO);
    BillplzResponseDTO getBill(String billId);
}
