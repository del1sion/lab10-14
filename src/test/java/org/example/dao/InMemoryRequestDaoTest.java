package org.example.dao;

import org.example.model.Request;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryRequestDaoTest {

    private InMemoryRequestDao requestDao;

    @BeforeEach
    void setUp() {
        requestDao = new InMemoryRequestDao();
    }

    @Test
    void testAdd() {
        Request request = new Request("Тема", "Опис", "Нова");

        requestDao.add(request);

        List<Request> requests = requestDao.getAll();

        assertEquals(1, requests.size());
        assertEquals(1, requests.get(0).getId());
        assertEquals("Тема", requests.get(0).getTopic());
    }

    @Test
    void testGetAll() {
        requestDao.add(new Request("Тема 1", "Опис 1", "Нова"));
        requestDao.add(new Request("Тема 2", "Опис 2", "В обробці"));

        List<Request> requests = requestDao.getAll();

        assertEquals(2, requests.size());
    }

    @Test
    void testUpdate() {
        Request request = new Request("Стара тема", "Старий опис", "Нова");
        requestDao.add(request);

        Request updatedRequest = new Request(
                request.getId(),
                "Нова тема",
                "Новий опис",
                "Виконана"
        );

        requestDao.update(updatedRequest);

        Request result = requestDao.getAll().get(0);

        assertEquals("Нова тема", result.getTopic());
        assertEquals("Новий опис", result.getDescription());
        assertEquals("Виконана", result.getStatus());
    }

    @Test
    void testDelete() {
        Request request = new Request("Тема", "Опис", "Нова");
        requestDao.add(request);

        requestDao.delete(request.getId());

        assertTrue(requestDao.getAll().isEmpty());
    }
}