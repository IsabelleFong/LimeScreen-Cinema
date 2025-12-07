package com.isabelle.cinema.pojo.entity;

public class PaymentEntity {
    private String id;
    private String billplzId;
    private String collectionId;
    private Long userId;
    private Double amount;
    private String paymentDatetime;

    public PaymentEntity(String billplzId, String collectionId, Long userId, Double amount, String paymentDatetime) {
        this.billplzId = billplzId;
        this.collectionId = collectionId;
        this.userId = userId;
        this.amount = amount;
        this.paymentDatetime = paymentDatetime;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getBillplzId() {
        return billplzId;
    }

    public void setBillplzId(String billplzId) {
        this.billplzId = billplzId;
    }

    public String getCollectionId() {
        return collectionId;
    }

    public void setCollectionId(String collectionId) {
        this.collectionId = collectionId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public String getPaymentDatetime() {
        return paymentDatetime;
    }

    public void setPaymentDatetime(String paymentDatetime) {
        this.paymentDatetime = paymentDatetime;
    }
}
