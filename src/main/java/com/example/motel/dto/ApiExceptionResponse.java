package com.example.motel.dto;

public class ApiExceptionResponse {

    private int statusCode;
    private String errorDetail;

    public ApiExceptionResponse(int statusCode, String errorDetail) {
        this.statusCode = statusCode;
        this.errorDetail = errorDetail;
    }

    public int getStatusCode() {
        return statusCode;
    }

    public void setStatusCode(int statusCode) {
        this.statusCode = statusCode;
    }

    public String getErrorDetail() {
        return errorDetail;
    }

    public void setErrorDetail(String errorDetail) {
        this.errorDetail = errorDetail;
    }
}
