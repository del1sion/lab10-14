package org.example.dao;

import org.example.model.Request;
import org.example.util.DBUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class JdbcRequestDao implements RequestDao {

    @Override
    public void add(Request request) {
        String sql = "INSERT INTO requests (topic, description, status) VALUES (?, ?, ?)";

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, request.getTopic());
            statement.setString(2, request.getDescription());
            statement.setString(3, request.getStatus());

            statement.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Request> getAll() {
        List<Request> requests = new ArrayList<>();
        String sql = "SELECT * FROM requests";

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                Request request = new Request(
                        resultSet.getInt("id"),
                        resultSet.getString("topic"),
                        resultSet.getString("description"),
                        resultSet.getString("status")
                );

                requests.add(request);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return requests;
    }

    @Override
    public void update(Request request) {
        String sql = "UPDATE requests SET topic = ?, description = ?, status = ? WHERE id = ?";

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, request.getTopic());
            statement.setString(2, request.getDescription());
            statement.setString(3, request.getStatus());
            statement.setInt(4, request.getId());

            statement.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void delete(int id) {
        String sql = "DELETE FROM requests WHERE id = ?";

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @Override
    public List<Request> filterExact(String field, String value) {
        List<Request> requests = new ArrayList<>();

        String column = mapFieldToColumn(field);
        String sql = "SELECT * FROM requests WHERE " + column + " = ?";

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, value);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Request request = new Request(
                            resultSet.getInt("id"),
                            resultSet.getString("topic"),
                            resultSet.getString("description"),
                            resultSet.getString("status")
                    );

                    requests.add(request);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return requests;
    }

    @Override
    public List<Request> filterLike(String field, String value) {
        List<Request> requests = new ArrayList<>();

        String column = mapFieldToColumn(field);
        String sql = "SELECT * FROM requests WHERE " + column + " LIKE ?";

        try (Connection connection = DBUtil.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, "%" + value + "%");

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    Request request = new Request(
                            resultSet.getInt("id"),
                            resultSet.getString("topic"),
                            resultSet.getString("description"),
                            resultSet.getString("status")
                    );

                    requests.add(request);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return requests;
    }

    private String mapFieldToColumn(String field) {
        return switch (field) {
            case "topic" -> "topic";
            case "description" -> "description";
            case "status" -> "status";
            default -> "topic";
        };
    }
}