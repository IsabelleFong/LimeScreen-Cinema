package com.isabelle.cinema.server.controller;

import com.isabelle.cinema.pojo.dto.BillDTO;
import com.isabelle.cinema.pojo.dto.BillplzResponseDTO;
import com.isabelle.cinema.server.service.BillService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Path;

@RestController
@RequestMapping("/bills")
public class BillController {

    @Autowired
    private BillService billService;

    @PostMapping
    public ResponseEntity<BillplzResponseDTO> createBill(@RequestBody BillDTO billDTO) {
        try {
            BillplzResponseDTO billplzResponseDTO = billService.createBill(billDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(billplzResponseDTO);
        } catch (RuntimeException e) {
            BillplzResponseDTO billplzResponseDTO = null;
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(billplzResponseDTO);
        }
    }

    @GetMapping("/{billId}")
    public ResponseEntity<BillplzResponseDTO> getBill(@PathVariable String billId) {
        try {
            BillplzResponseDTO billplzResponseDTO = billService.getBill(billId);
            return ResponseEntity.status(HttpStatus.OK).body(billplzResponseDTO);
        } catch (RuntimeException e) {
            BillplzResponseDTO billplzResponseDTO = null;
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(billplzResponseDTO);
        }
    }
}
