package com.isabelle.cinema.server.service.impl;

import com.isabelle.cinema.pojo.dto.BillDTO;
import com.isabelle.cinema.pojo.dto.BillplzResponseDTO;
import com.isabelle.cinema.server.service.BillService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
public class BillServiceImpl implements BillService {

    @Value("${billplz.sandbox.secret}")
    private String secret;

    @Value("${billplz.sandbox.collection}")
    private String collection;

    private static final String callBackURL = "https://cinema-payments.loca.lt/payments";
    private static final String redirectURL = "http://localhost:5173/booking-status";

    @Override
    public BillplzResponseDTO createBill(BillDTO billDTO) {

        // set url & authentication
        WebClient webClient = WebClient.builder()
                .baseUrl("https://www.billplz-sandbox.com/api/v3/bills")
                .defaultHeaders(headers -> headers.setBasicAuth(secret, ""))
                .build();

        // Call Billplz API
        try {
            BillplzResponseDTO billplzResponseDTO = webClient.post()
                    .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                    .bodyValue("collection_id=" + collection +
                            "&email=" + billDTO.getEmail() +
                            "&name=" + billDTO.getName() +
                            "&amount=" + billDTO.getAmount() +
                            "&description=" + "Cinema Sdn Bhd" +
                            "&callback_url=" + callBackURL +
                            "&redirect_url=" + redirectURL +
                            "&reference_1_label=User ID" +
                            "&reference_1=" + billDTO.getUserId() +
                            "&reference_2_label=Username" +
                            "&reference_2=" + billDTO.getUsername())
                    .retrieve()
                    .bodyToMono(BillplzResponseDTO.class)
                    .block(); // Blocking call for simplicity

            return billplzResponseDTO;
        } catch (RuntimeException e) {
            throw new RuntimeException("Failed to create billplz bill: " + e.getMessage());
        }
    }

    @Override
    public BillplzResponseDTO getBill(String billId) {

        // set url & authentication
        WebClient webClient = WebClient.builder()
                .baseUrl("https://www.billplz-sandbox.com/api/v3/bills")
                .defaultHeaders(headers -> headers.setBasicAuth(secret, ""))
                .build();

        // Call Billplz API
        try {
            BillplzResponseDTO billplzResponseDTO = webClient.get()
                .uri("/{billId}", billId)
                .retrieve()
                .bodyToMono(BillplzResponseDTO.class)
                .block(); // wait for response (sync)
            return billplzResponseDTO;
        } catch (RuntimeException e) {
            throw new RuntimeException("Failed to retrieve billplz bill: " + e.getMessage());
        }
    }
}
