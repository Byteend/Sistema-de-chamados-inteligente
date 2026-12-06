package br.com.chamados.gemini.repository;

import br.com.chamados.gemini.model.Ticket;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {
}
