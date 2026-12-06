package br.com.chamados.gemini.service;

import br.com.chamados.gemini.api.TicketRequest;
import br.com.chamados.gemini.model.Ticket;
import br.com.chamados.gemini.repository.TicketRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TicketServiceTest {

    @Mock
    private TicketRepository ticketRepository;

    @Mock
    private GeminiService geminiService;

    @InjectMocks
    private TicketService ticketService;

    @Test
    void createsTicketWithGeminiClassification() {
        TicketRequest request = new TicketRequest();
        request.setTitle("Computador desligado");
        request.setDescription("Meu computador não liga.");
        when(geminiService.classify(request.getDescription())).thenReturn(
                new TicketClassification(
                        TicketClassification.Department.TI,
                        TicketClassification.Priority.ALTA
                )
        );
        when(ticketRepository.save(any(Ticket.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Ticket ticket = ticketService.create(request);

        assertEquals("Computador desligado", ticket.getTitle());
        assertEquals("Meu computador não liga.", ticket.getDescription());
        assertEquals("TI", ticket.getDepartment());
        assertEquals("ALTA", ticket.getPriority());
        assertEquals("ABERTO", ticket.getStatus());
        verify(ticketRepository).save(ticket);
    }
}
