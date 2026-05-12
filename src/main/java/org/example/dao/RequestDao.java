package org.example.dao;

import org.example.model.Request;
import java.util.List;

public interface RequestDao {
    void add(Request request);

    List<Request> getAll();

    void update(Request request);

    void delete(int id);

    List<Request> filterExact(String field, String value);

    List<Request> filterLike(String field, String value);
}