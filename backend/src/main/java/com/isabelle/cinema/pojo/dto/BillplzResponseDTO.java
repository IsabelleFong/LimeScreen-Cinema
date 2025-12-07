package com.isabelle.cinema.pojo.dto;

public class BillplzResponseDTO {
    private String id;
    private String collectionId;
    private Boolean paid;
    private String state;
    private Double amount;
    private Double paidAmount;
    private String email;
    private String mobile;
    private String name;
    private String url;
    private String redirectUrl;
    private String callbackUrl;
    private String reference1Label;
    private Long reference1;
    private String reference2Label;
    private String reference2;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCollectionId() {
        return collectionId;
    }

    public void setCollectionId(String collectionId) {
        this.collectionId = collectionId;
    }

    public Boolean getPaid() {
        return paid;
    }

    public void setPaid(Boolean paid) {
        this.paid = paid;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public Double getAmount() {
        return amount;
    }

    public void setAmount(Double amount) {
        this.amount = amount;
    }

    public Double getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(Double paidAmount) {
        this.paidAmount = paidAmount;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getMobile() {
        return mobile;
    }

    public void setMobile(String mobile) {
        this.mobile = mobile;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getRedirectUrl() {
        return redirectUrl;
    }

    public void setRedirectUrl(String redirectUrl) {
        this.redirectUrl = redirectUrl;
    }

    public String getCallbackUrl() {
        return callbackUrl;
    }

    public void setCallbackUrl(String callbackUrl) {
        this.callbackUrl = callbackUrl;
    }

    public String getReference1Label() {
        return reference1Label;
    }

    public void setReference1Label(String reference1Label) {
        this.reference1Label = reference1Label;
    }

    public Long getReference1() {
        return reference1;
    }

    public void setReference1(Long reference1) {
        this.reference1 = reference1;
    }

    public String getReference2Label() {
        return reference2Label;
    }

    public void setReference2Label(String reference2Label) {
        this.reference2Label = reference2Label;
    }

    public String getReference2() {
        return reference2;
    }

    public void setReference2(String reference2) {
        this.reference2 = reference2;
    }
}
