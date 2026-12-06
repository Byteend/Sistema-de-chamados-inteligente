package br.com.chamados.gemini.api;

import jakarta.validation.constraints.NotBlank;

public class TicketStatusRequest {

    @NotBlank(message = "O status é obrigatório.")
    private String status;

    public TicketStatusRequest() {
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
