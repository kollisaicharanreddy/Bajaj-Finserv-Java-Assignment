package com.bajaj.finserv.dto;

import lombok.Data;

@Data
public class SubmissionRequest {
    private String finalQuery;

    public SubmissionRequest(String finalQuery) {
        this.finalQuery = finalQuery;
    }
}
