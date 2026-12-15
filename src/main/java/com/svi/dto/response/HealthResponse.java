package com.svi.dto.response;

public class HealthResponse extends MessageResponse {

    private String status;

    public HealthResponse() {
    }

    public HealthResponse(String status, String msg) {
        super(msg);
        this.status = status;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
