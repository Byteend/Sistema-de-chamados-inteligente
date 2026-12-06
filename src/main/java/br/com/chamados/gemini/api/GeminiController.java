package br.com.chamados.gemini.api;

import br.com.chamados.gemini.service.GeminiService;
import br.com.chamados.gemini.service.TicketClassification;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/gemini")
public class GeminiController {

    private final GeminiService geminiService;

    public GeminiController(GeminiService geminiService) {
        this.geminiService = geminiService;
    }

    @PostMapping("/classify")
    public TicketClassification classify(@Valid @RequestBody ClassifyRequest request) {
        return geminiService.classify(request.getDescription());
    }

    public static class ClassifyRequest {

        @NotBlank
        private String description;

        public ClassifyRequest() {
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }
    }
}
