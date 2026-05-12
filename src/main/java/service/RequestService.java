package org.example.service;

import org.example.dao.RequestDao;
import org.example.model.Request;

import java.util.List;

public class RequestService {
    private final RequestDao requestDao;

    public RequestService(RequestDao requestDao) {
        this.requestDao = requestDao;
    }

    public void addRequest(String topic, String description, String status) {
        validateRequestData(topic, description, status);

        Request request = new Request(topic, description, status);
        requestDao.add(request);
    }

    public List<Request> getAllRequests() {
        return requestDao.getAll();
    }

    public void updateRequest(int id, String topic, String description, String status) {
        validateRequestData(topic, description, status);

        Request request = new Request(id, topic, description, status);
        requestDao.update(request);
    }

    public void deleteRequest(int id) {
        requestDao.delete(id);
    }

    public List<Request> filterExact(String field, String value) {
        validateFilterData(field, value);
        return requestDao.filterExact(field, value);
    }

    public List<Request> filterLike(String field, String value) {
        validateFilterData(field, value);
        return requestDao.filterLike(field, value);
    }

    private void validateRequestData(String topic, String description, String status) {
        if (topic == null || topic.trim().isEmpty()) {
            throw new IllegalArgumentException("Тема не може бути порожньою");
        }

        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Опис не може бути порожнім");
        }

        if (status == null || status.trim().isEmpty()) {
            throw new IllegalArgumentException("Статус не може бути порожнім");
        }
    }

    private void validateFilterData(String field, String value) {
        if (field == null || field.trim().isEmpty()) {
            throw new IllegalArgumentException("Оберіть поле для пошуку");
        }

        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Введіть значення для пошуку");
        }
    }
}