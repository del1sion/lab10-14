<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="org.example.model.Request" %>

<%
    List<Request> requests = (List<Request>) request.getAttribute("requests");
    Request editRequest = (Request) request.getAttribute("editRequest");

    boolean isEdit = editRequest != null;
%>

<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <title>Система обліку заявок</title>

    <style>
        body {
            font-family: Arial, sans-serif;
            margin: 30px;
            background-color: #f5f5f5;
        }

        h1 {
            color: #222;
        }

        form {
            background: white;
            padding: 15px;
            border: 1px solid #ddd;
            margin-bottom: 20px;
            width: 500px;
        }

        label {
            display: block;
            margin-top: 10px;
            font-weight: bold;
        }

        input, textarea, select {
            width: 100%;
            padding: 7px;
            margin-top: 5px;
            box-sizing: border-box;
        }

        button {
            margin-top: 15px;
            padding: 8px 15px;
            cursor: pointer;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            background: white;
        }

        th, td {
            border: 1px solid #ccc;
            padding: 8px;
            text-align: left;
        }

        th {
            background-color: #e9e9e9;
        }

        a {
            margin-right: 10px;
        }

        .delete {
            color: red;
        }
    </style>
</head>
<body>

<h1>Система обліку заявок користувачів</h1>

<form method="post" action="${pageContext.request.contextPath}/requests">
    <% if (isEdit) { %>
        <input type="hidden" name="action" value="update">
        <input type="hidden" name="id" value="<%= editRequest.getId() %>">
    <% } %>

    <label>Тема:</label>
    <input type="text" name="topic"
           value="<%= isEdit ? editRequest.getTopic() : "" %>"
           required>

    <label>Опис:</label>
    <textarea name="description" required><%= isEdit ? editRequest.getDescription() : "" %></textarea>

    <label>Статус:</label>
    <select name="status">
        <option value="Нова" <%= isEdit && "Нова".equals(editRequest.getStatus()) ? "selected" : "" %>>Нова</option>
        <option value="В обробці" <%= isEdit && "В обробці".equals(editRequest.getStatus()) ? "selected" : "" %>>В обробці</option>
        <option value="Виконана" <%= isEdit && "Виконана".equals(editRequest.getStatus()) ? "selected" : "" %>>Виконана</option>
    </select>

    <button type="submit">
        <%= isEdit ? "Зберегти зміни" : "Додати заявку" %>
    </button>

    <% if (isEdit) { %>
        <a href="requests">Скасувати</a>
    <% } %>
</form>

<table>
    <thead>
    <tr>
        <th>ID</th>
        <th>Тема</th>
        <th>Опис</th>
        <th>Статус</th>
        <th>Дії</th>
    </tr>
    </thead>

    <tbody>
    <% if (requests != null && !requests.isEmpty()) { %>
        <% for (Request r : requests) { %>
            <tr>
                <td><%= r.getId() %></td>
                <td><%= r.getTopic() %></td>
                <td><%= r.getDescription() %></td>
                <td><%= r.getStatus() %></td>
                <td>
                    <a href="requests?action=edit&id=<%= r.getId() %>">Редагувати</a>
                    <a class="delete" href="requests?action=delete&id=<%= r.getId() %>">Видалити</a>
                </td>
            </tr>
        <% } %>
    <% } else { %>
        <tr>
            <td colspan="5">Заявок немає</td>
        </tr>
    <% } %>
    </tbody>
</table>

</body>
</html>