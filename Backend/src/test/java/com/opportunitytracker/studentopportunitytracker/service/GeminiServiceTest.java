package com.opportunitytracker.studentopportunitytracker.service;

import com.opportunitytracker.studentopportunitytracker.entity.Opportunity;
import com.opportunitytracker.studentopportunitytracker.entity.User;
import com.opportunitytracker.studentopportunitytracker.exception.AIServiceException;
import com.opportunitytracker.studentopportunitytracker.exception.BadRequestException;
import com.opportunitytracker.studentopportunitytracker.repository.OpportunityRepository;
import com.opportunitytracker.studentopportunitytracker.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.lang.reflect.Proxy;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GeminiServiceTest {

    private OpportunityRepository opportunityRepository;
    private UserRepository userRepository;
    private RestClient.Builder restClientBuilder;
    private MockRestServiceServer mockServer;

    @BeforeEach
    void setUp() {
        User student = new User("Demo Student", "student@gmail.com", "1234", "STUDENT", "Java, Spring Boot");
        student.setId(2L);
        User admin = new User("Admin", "admin@gmail.com", "admin123", "ADMIN");
        admin.setId(1L);

        Map<Long, User> users = Map.of(1L, admin, 2L, student);
        userRepository = (UserRepository) Proxy.newProxyInstance(
                UserRepository.class.getClassLoader(),
                new Class<?>[]{UserRepository.class},
                (proxy, methodObj, args) -> {
                    if ("findById".equals(methodObj.getName()) && args != null && args.length == 1) {
                        return Optional.ofNullable(users.get(args[0]));
                    }
                    throw new UnsupportedOperationException(methodObj.getName());
                }
        );

        Opportunity opportunity = new Opportunity(
                "Java Backend Developer Internship",
                "Infosys",
                "Build Spring Boot REST APIs",
                "INTERNSHIP",
                "Java, Spring Boot",
                LocalDate.now().plusDays(10),
                "https://www.infosys.com/careers"
        );
        List<Opportunity> opportunities = List.of(opportunity);
        opportunityRepository = (OpportunityRepository) Proxy.newProxyInstance(
                OpportunityRepository.class.getClassLoader(),
                new Class<?>[]{OpportunityRepository.class},
                (proxy, methodObj, args) -> {
                    if ("findAll".equals(methodObj.getName())) {
                        return opportunities;
                    }
                    throw new UnsupportedOperationException(methodObj.getName());
                }
        );

        restClientBuilder = RestClient.builder();
        mockServer = MockRestServiceServer.bindTo(restClientBuilder).build();
    }

    @Test
    void askGeminiFallsBackWhenPrimaryModelReturns503() {
        GeminiService service = new GeminiService(
                restClientBuilder,
                "test-api-key",
                "gemini-3.8-flash",
                List.of("gemini-3.5-flash-lite"),
                opportunityRepository,
                userRepository
        );

        mockServer.expect(requestTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("x-goog-api-key", "test-api-key"))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        mockServer.expect(requestTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash-lite:generateContent"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("x-goog-api-key", "test-api-key"))
                .andRespond(withSuccess(
                        """
                        {
                          "candidates": [
                            {
                              "content": {
                                "parts": [
                                  { "text": "Focus on Spring Boot and REST APIs." }
                                ]
                              }
                            }
                          ]
                        }
                        """,
                        MediaType.APPLICATION_JSON
                ));

        String answer = service.askGemini("How can I prepare Java for internship?", 2L);

        assertEquals("Focus on Spring Boot and REST APIs.", answer);
        mockServer.verify();
    }

    @Test
    void askGeminiThrowsClear503WhenAllModelsUnavailable() {
        GeminiService service = new GeminiService(
                restClientBuilder,
                "test-api-key",
                "gemini-3.8-flash",
                List.of("gemini-3.7-flash"),
                opportunityRepository,
                userRepository
        );

        mockServer.expect(requestTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent"))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));
        mockServer.expect(requestTo("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.7-flash:generateContent"))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        AIServiceException ex = assertThrows(
                AIServiceException.class,
                () -> service.askGemini("Help me prepare", 2L)
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatus());
        assertTrue(ex.getMessage().contains("high demand"));
        mockServer.verify();
    }

    @Test
    void askGeminiRejectsMissingApiKey() {
        GeminiService service = new GeminiService(
                restClientBuilder,
                "",
                "gemini-3.5-flash-lite",
                List.of(),
                opportunityRepository,
                userRepository
        );

        AIServiceException ex = assertThrows(
                AIServiceException.class,
                () -> service.askGemini("Help me prepare", 2L)
        );

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, ex.getStatus());
        assertTrue(ex.getMessage().contains("GEMINI_API_KEY"));
    }

    @Test
    void askGeminiRejectsNonStudentUsers() {
        GeminiService service = new GeminiService(
                restClientBuilder,
                "test-api-key",
                "gemini-3.5-flash-lite",
                List.of(),
                opportunityRepository,
                userRepository
        );

        assertThrows(BadRequestException.class, () -> service.askGemini("Help me prepare", 1L));
    }
}
