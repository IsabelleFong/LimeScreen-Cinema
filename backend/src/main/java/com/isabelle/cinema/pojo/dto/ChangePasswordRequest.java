package com.isabelle.cinema.pojo.dto;

public class ChangePasswordRequest {
    private String oldPassword;
    private String newPassword;

    public String getNewPassword() {
        return newPassword;
    }

    public String getOldPassword() {
        return oldPassword;
    }
}