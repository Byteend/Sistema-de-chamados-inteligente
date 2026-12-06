package br.com.chamados.gemini.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class TicketRequest {

    @NotBlank(message = "O título é obrigatório.")
    @Size(max = 160, message = "O título deve ter no máximo 160 caracteres.")
    private String title;

    @NotBlank(message = "A descrição é obrigatória.")
    private String description;

    public TicketRequest() {
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
