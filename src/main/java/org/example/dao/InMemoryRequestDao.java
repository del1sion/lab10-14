package org.example.dao;

import org.example.model.Request;

import java.util.ArrayList;
import java.util.List;

public class InMemoryRequestDao implements RequestDao {
    private final List<Request> requests = new ArrayList<>();
    private int nextId = 1;

    @Override
    public void add(Request request) {
        request.setId(nextId++);
        requests.add(request);
    }

    @Override
    public List<Request> getAll() {
        return new ArrayList<>(requests);
    }

    @Override
    public void update(Request updatedRequest) {
        for (int i = 0; i < requests.size(); i++) {
            Request current = requests.get(i);

            if (current.getId() == updatedRequest.getId()) {
                requests.set(i, updatedRequest);
                return;
            }
        }
    }

    @Override
    public void delete(int id) {
        requests.removeIf(request -> request.getId() == id);
    }

    @Override
    public List<Request> filterExact(String field, String value) {
        List<Request> result = new ArrayList<>();

        for (Request request : requests) {
            String fieldValue = getFieldValue(request, field);

            if (fieldValue != null && fieldValue.equalsIgnoreCase(value)) {
                result.add(request);
            }
        }

        return result;
    }

    @Override
    public List<Request> filterLike(String field, String value) {
        List<Request> result = new ArrayList<>();

        for (Request request : requests) {
            String fieldValue = getFieldValue(request, field);

            if (fieldValue != null &&
                    fieldValue.toLowerCase().contains(value.toLowerCase())) {
                result.add(request);
            }
        }

        return result;
    }

    private String getFieldValue(Request request, String field) {
        return switch (field) {
            case "topic" -> request.getTopic();
            case "description" -> request.getDescription();
            case "status" -> request.getStatus();
            default -> "";
        };
    }
}