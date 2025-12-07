package com.isabelle.cinema.server.controller;

import com.isabelle.cinema.pojo.dto.BillplzCallbackDTO;
import com.isabelle.cinema.server.service.PaymentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/payments")
public class PaymentController {

    @Autowired
    private PaymentService paymentService;

    @Value("${billplz.sandbox.xsignature}")
    private String X_SIGNATURE_KEY;

    @PostMapping
    public ResponseEntity<String> handleCallback(@RequestParam Map<String, String> params) {
        // 1. Verify signature
        if (!verifySignature(params)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Invalid signature");
        }

        // 2. Convert Map → DTO
        BillplzCallbackDTO callback = new BillplzCallbackDTO();
        callback.setId(params.get("id"));
        callback.setCollection_id(params.get("collection_id"));
        callback.setPaid(params.get("paid"));
        callback.setState(params.get("state"));
        callback.setAmount(params.get("amount"));
        callback.setPaid_amount(params.get("paid_amount"));
        callback.setDue_at(params.get("due_at"));
        callback.setEmail(params.get("email"));
        callback.setMobile(params.get("mobile"));
        callback.setName(params.get("name"));
        callback.setUrl(params.get("url"));
        callback.setPaid_at(params.get("paid_at"));
        callback.setX_signature(params.get("x_signature"));

        // 3. Save/update payment in DB
        try {
            paymentService.create(callback);
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to process payment: " + e.getMessage());
        }

        // 4. Always respond 200 OK
        return ResponseEntity.ok("Callback received successfully");
    }


    /**
     * Verifies the Billplz callback using HMAC-SHA256 signature
     */
    private boolean verifySignature(Map<String, String> params) {
        try {
            // Remove x_signature
            Map<String, String> filtered = new LinkedHashMap<>(params);
            filtered.remove("x_signature");

            String[] fixedOrder = {
                    "amount", "collection_id", "due_at", "email", "id",
                    "mobile", "name", "paid_amount", "paid_at", "paid", "state", "url"
            };

            String source = Arrays.stream(fixedOrder)
                    .map(key -> key + (filtered.getOrDefault(key, "")))
                    .collect(Collectors.joining("|"));

            // Compute HMAC-SHA256
            Mac hmacSha256 = Mac.getInstance("HmacSHA256");
            SecretKeySpec secretKeySpec = new SecretKeySpec(X_SIGNATURE_KEY.getBytes(), "HmacSHA256");
            hmacSha256.init(secretKeySpec);
            byte[] hashBytes = hmacSha256.doFinal(source.getBytes());
            String computedSignature = bytesToHex(hashBytes);

            return computedSignature.equalsIgnoreCase(params.get("x_signature"));
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private static String bytesToHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }

    @GetMapping("/billplzId/{billplzId}")
    public ResponseEntity<String> checkPaymentExist(@PathVariable String billplzId) {
        try {
            Boolean paymentExist = paymentService.checkExist(billplzId);
            if (paymentExist) {
                return ResponseEntity.ok("Payment Found");
            } else {
                return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Payment Not Found");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
        }
    }
}
