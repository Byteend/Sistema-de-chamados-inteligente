package br.com.chamados.gemini.service;

public record TicketClassification(Department department, Priority priority) {

    public enum Department {
        TI, RH, FINANCEIRO, ADMINISTRATIVO, INFRAESTRUTURA, COMERCIAL, OUTRO
    }

    public enum Priority {
        BAIXA, MEDIA, ALTA, CRITICA
    }
}
