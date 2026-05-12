package org.example.web;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.example.dao.JdbcRequestDao;
import org.example.model.Request;
import org.example.service.RequestService;

import java.io.IOException;
import java.util.List;

public class RequestServlet extends HttpServlet {

    private final RequestService requestService =
            new RequestService(new JdbcRequestDao());

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String action = request.getParameter("action");

        if (action == null) {
            listRequests(request, response);
            return;
        }

        switch (action) {
            case "delete":
                deleteRequest(request, response);
                break;

            case "edit":
                showEditForm(request, response);
                break;

            default:
                listRequests(request, response);
                break;
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        request.setCharacterEncoding("UTF-8");

        String action = request.getParameter("action");

        if ("update".equals(action)) {
            updateRequest(request, response);
        } else {
            addRequest(request, response);
        }
    }

    private void listRequests(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        List<Request> requests = requestService.getAllRequests();
        request.setAttribute("requests", requests);

        request.getRequestDispatcher("/WEB-INF/views/requests.jsp")
                .forward(request, response);
    }

    private void addRequest(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        String topic = request.getParameter("topic");
        String description = request.getParameter("description");
        String status = request.getParameter("status");

        requestService.addRequest(topic, description, status);

        response.sendRedirect("requests");
    }

    private void deleteRequest(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int id = Integer.parseInt(request.getParameter("id"));

        requestService.deleteRequest(id);

        response.sendRedirect("requests");
    }

    private void showEditForm(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        int id = Integer.parseInt(request.getParameter("id"));

        List<Request> requests = requestService.getAllRequests();

        Request selectedRequest = null;

        for (Request r : requests) {
            if (r.getId() == id) {
                selectedRequest = r;
                break;
            }
        }

        request.setAttribute("editRequest", selectedRequest);
        request.setAttribute("requests", requests);

        request.getRequestDispatcher("/WEB-INF/views/requests.jsp")
                .forward(request, response);
    }

    private void updateRequest(HttpServletRequest request, HttpServletResponse response)
            throws IOException {

        int id = Integer.parseInt(request.getParameter("id"));
        String topic = request.getParameter("topic");
        String description = request.getParameter("description");
        String status = request.getParameter("status");

        requestService.updateRequest(id, topic, description, status);

        response.sendRedirect("requests");
    }
}