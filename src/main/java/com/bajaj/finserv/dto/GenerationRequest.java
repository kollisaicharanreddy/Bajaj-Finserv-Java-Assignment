package com.bajaj.finserv.dto;

import lombok.Data;

@Data
public class GenerationRequest {
    private String name;
    private String regNo;
    private String email;

    public GenerationRequest(String name, String regNo, String email) {
        this.name = name;
        this.regNo = regNo;
        this.email = email;
    }
}
