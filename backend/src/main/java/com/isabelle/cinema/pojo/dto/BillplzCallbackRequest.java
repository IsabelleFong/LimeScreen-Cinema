package com.isabelle.cinema.pojo.dto;

import java.time.ZonedDateTime;

public class BillplzCallbackRequest {
    private String id; // Bill ID
    private String collection_id;
    private Boolean paid;
    private String state;
    private Double amount;
    private Double paid_amount;
    private String due_at;
    private String email;
    private String mobile;
    private String name;
    private String url;
    private String reference_1_label;
    private Long reference_1;
    private String reference_2_label;
    private String reference_2;
    private String redirect_url;
    private String callback_url;
    private String description;
    private ZonedDateTime paid_at;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getCollection_id() {
        return collection_id;
    }

    public void setCollection_id(String collection_id) {
        this.collection_id = collection_id;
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

    public Double getPaid_amount() {
        return paid_amount;
    }

    public void setPaid_amount(Double paid_amount) {
        this.paid_amount = paid_amount;
    }

    public String getDue_at() {
        return due_at;
    }

    public void setDue_at(String due_at) {
        this.due_at = due_at;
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

    public String getReference_1_label() {
        return reference_1_label;
    }

    public void setReference_1_label(String reference_1_label) {
        this.reference_1_label = reference_1_label;
    }

    public Long getReference_1() {
        return reference_1;
    }

    public void setReference_1(Long reference_1) {
        this.reference_1 = reference_1;
    }

    public String getReference_2_label() {
        return reference_2_label;
    }

    public void setReference_2_label(String reference_2_label) {
        this.reference_2_label = reference_2_label;
    }

    public String getReference_2() {
        return reference_2;
    }

    public void setReference_2(String reference_2) {
        this.reference_2 = reference_2;
    }

    public String getRedirect_url() {
        return redirect_url;
    }

    public void setRedirect_url(String redirect_url) {
        this.redirect_url = redirect_url;
    }

    public String getCallback_url() {
        return callback_url;
    }

    public void setCallback_url(String callback_url) {
        this.callback_url = callback_url;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ZonedDateTime getPaid_at() {
        return paid_at;
    }

    public void setPaid_at(ZonedDateTime paid_at) {
        this.paid_at = paid_at;
    }
}

