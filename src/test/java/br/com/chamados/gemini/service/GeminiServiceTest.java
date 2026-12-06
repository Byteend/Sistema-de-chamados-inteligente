package br.com.chamados.gemini.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.jsonPath;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withBadRequest;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GeminiServiceTest {

    private MockRestServiceServer server;
    private GeminiService service;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        service = new GeminiService(builder, new ObjectMapper(), "test-key", "gemini-3.5-flash-lite");
    }

    @Test
    void requestsJsonAndReturnsTicketClassification() {
        server.expect(requestTo(
                        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent"))
                .andExpect(header("x-goog-api-key", "test-key"))
                .andExpect(jsonPath("$.contents[0].parts[0].text")
                        .value("Meu computador não liga"))
                .andExpect(jsonPath("$.generationConfig.responseMimeType")
                        .value("application/json"))
                .andExpect(jsonPath("$.generationConfig.responseSchema.properties.department.enum[0]")
                        .value("TI"))
                .andExpect(jsonPath("$.generationConfig.responseSchema.properties.priority.enum[3]")
                        .value("CRITICA"))
                .andRespond(withSuccess(
                        """
                        {"candidates":[{"content":{"parts":[{"text":"{\\"department\\":\\"TI\\",\\"priority\\":\\"ALTA\\"}"}]}}]}
                        """,
                        MediaType.APPLICATION_JSON
                ));

        assertEquals(
                new TicketClassification(
                        TicketClassification.Department.TI,
                        TicketClassification.Priority.ALTA
                ),
                service.classify("Meu computador não liga")
        );
        server.verify();
    }

    @Test
    void reportsWhenGeminiReturnsNoCandidates() {
        server.expect(requestTo(
                        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent"))
                .andRespond(withSuccess("{\"candidates\":[]}", MediaType.APPLICATION_JSON));

        GeminiException exception = assertThrows(
                GeminiException.class,
                () -> service.classify("Meu computador não liga")
        );

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatus());
        server.verify();
    }

    @Test
    void includesGeminiErrorMessageWhenTheUpstreamRequestFails() {
        server.expect(requestTo(
                        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent"))
                .andRespond(withBadRequest()
                        .contentType(MediaType.APPLICATION_JSON)
                        .body("""
                                {"error":{"code":400,"message":"API key not valid"}}
                                """));

        GeminiException exception = assertThrows(
                GeminiException.class,
                () -> service.classify("Meu computador não liga")
        );

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatus());
        assertEquals(
                "Gemini respondeu HTTP 400: API key not valid",
                exception.getMessage()
        );
        server.verify();
    }

    @Test
    void reportsInvalidClassificationJson() {
        server.expect(requestTo(
                        "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent"))
                .andRespond(withSuccess(
                        """
                        {"candidates":[{"content":{"parts":[{"text":"não é JSON"}]}}]}
                        """,
                        MediaType.APPLICATION_JSON
                ));

        GeminiException exception = assertThrows(
                GeminiException.class,
                () -> service.classify("Meu computador não liga")
        );

        assertEquals(HttpStatus.BAD_GATEWAY, exception.getStatus());
        server.verify();
    }

    @Test
    void reportsMissingApiKeyWithoutMakingARequest() {
        GeminiService serviceWithoutKey = new GeminiService(
                RestClient.builder(), new ObjectMapper(), "", "gemini-3.5-flash-lite"
        );

        GeminiException exception = assertThrows(
                GeminiException.class,
                () -> serviceWithoutKey.classify("Meu computador não liga")
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, exception.getStatus());
        server.verify();
    }
}
