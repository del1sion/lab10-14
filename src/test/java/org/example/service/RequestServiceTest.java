package org.example.service;

import org.example.dao.InMemoryRequestDao;
import org.example.model.Request;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class RequestServiceTest {

    private RequestService requestService;

    @BeforeEach
    void setUp() {
        requestService = new RequestService(new InMemoryRequestDao());
    }

    @Test
    void testAddRequest() {
        requestService.addRequest("Проблема з входом", "Користувач не може увійти", "Нова");

        List<Request> requests = requestService.getAllRequests();

        assertEquals(1, requests.size());
        assertEquals("Проблема з входом", requests.get(0).getTopic());
        assertEquals("Користувач не може увійти", requests.get(0).getDescription());
        assertEquals("Нова", requests.get(0).getStatus());
    }

    @Test
    void testUpdateRequest() {
        requestService.addRequest("Стара тема", "Старий опис", "Нова");

        Request request = requestService.getAllRequests().get(0);

        requestService.updateRequest(
                request.getId(),
                "Нова тема",
                "Новий опис",
                "В обробці"
        );

        Request updated = requestService.getAllRequests().get(0);

        assertEquals("Нова тема", updated.getTopic());
        assertEquals("Новий опис", updated.getDescription());
        assertEquals("В обробці", updated.getStatus());
    }

    @Test
    void testDeleteRequest() {
        requestService.addRequest("Тест", "Опис", "Нова");

        Request request = requestService.getAllRequests().get(0);

        requestService.deleteRequest(request.getId());

        assertTrue(requestService.getAllRequests().isEmpty());
    }

    @Test
    void testAddRequestWithEmptyTopicThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                requestService.addRequest("", "Опис", "Нова")
        );
    }

    @Test
    void testAddRequestWithEmptyDescriptionThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                requestService.addRequest("Тема", "", "Нова")
        );
    }

    @Test
    void testAddRequestWithEmptyStatusThrowsException() {
        assertThrows(IllegalArgumentException.class, () ->
                requestService.addRequest("Тема", "Опис", "")
        );
    }
}