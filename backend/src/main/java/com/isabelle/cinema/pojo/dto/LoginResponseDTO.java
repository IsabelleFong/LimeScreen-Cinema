package com.isabelle.cinema.pojo.dto;


public class LoginResponseDTO {
    private Long userid;
    private String token;
    private String role;

    public LoginResponseDTO(Long userid, String token, String role) {
        this.userid = userid;
        this.token = token;
        this.role = role;
    }

    public Long getUserid() {
        return userid;
    }

    public void setUserid(Long userid) {
        this.userid = userid;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getRole() {
        return role;
    }

    public void setRole() {
        this.role = role;
    }
}
