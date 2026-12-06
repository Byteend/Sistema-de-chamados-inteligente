package br.com.chamados.gemini.service;

import br.com.chamados.gemini.api.TicketRequest;
import br.com.chamados.gemini.model.Ticket;
import br.com.chamados.gemini.repository.TicketRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class TicketService {

    private static final Set<String> VALID_STATUSES = Set.of(
            "ABERTO", "EM_ANDAMENTO", "RESOLVIDO", "CANCELADO"
    );

    private final TicketRepository ticketRepository;
    private final GeminiService geminiService;

    public TicketService(TicketRepository ticketRepository, GeminiService geminiService) {
        this.ticketRepository = ticketRepository;
        this.geminiService = geminiService;
    }

    public Ticket create(TicketRequest request) {
        Ticket ticket = new Ticket();
        ticket.setTitle(request.getTitle().trim());
        ticket.setDescription(request.getDescription().trim());
        classify(ticket);
        return ticketRepository.save(ticket);
    }

    public List<Ticket> findAll() {
        return ticketRepository.findAll();
    }

    public Ticket findById(Long id) {
        return ticketRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Chamado não encontrado."
                ));
    }

    public Ticket update(Long id, TicketRequest request) {
        Ticket ticket = findById(id);
        ticket.setTitle(request.getTitle().trim());
        ticket.setDescription(request.getDescription().trim());
        classify(ticket);
        return ticketRepository.save(ticket);
    }

    public Ticket updateStatus(Long id, String status) {
        String normalizedStatus = status.trim().toUpperCase();
        if (!VALID_STATUSES.contains(normalizedStatus)) {
            String validStatuses = VALID_STATUSES.stream()
                    .sorted()
                    .collect(Collectors.joining(", "));
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Status inválido. Use um destes valores: " + validStatuses + "."
            );
        }

        Ticket ticket = findById(id);
        ticket.setStatus(normalizedStatus);
        return ticketRepository.save(ticket);
    }

    public void delete(Long id) {
        Ticket ticket = findById(id);
        ticketRepository.delete(ticket);
    }

    private void classify(Ticket ticket) {
        TicketClassification classification = geminiService.classify(ticket.getDescription());
        ticket.setDepartment(classification.getDepartment().name());
        ticket.setPriority(classification.getPriority().name());
    }
}
