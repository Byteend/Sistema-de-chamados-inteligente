package br.com.chamados.gemini.service;

public class TicketClassification {

    private Department department;
    private Priority priority;

    public TicketClassification() {
    }

    public TicketClassification(Department department, Priority priority) {
        this.department = department;
        this.priority = priority;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public Priority getPriority() {
        return priority;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public enum Department {
        TI, RH, FINANCEIRO, ADMINISTRATIVO, INFRAESTRUTURA, COMERCIAL, OUTRO
    }

    public enum Priority {
        BAIXA, MEDIA, ALTA, CRITICA
    }
}
