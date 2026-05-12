package org.example.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.concurrent.Task;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;

import org.example.dao.JdbcRequestDao;
import org.example.model.Request;
import org.example.service.RequestService;

import java.util.List;
import java.util.logging.Logger;

public class MainController {

    private static final Logger logger = Logger.getLogger(MainController.class.getName());

    private final RequestService requestService =
            new RequestService(new JdbcRequestDao());

    private final ObservableList<Request> requestList =
            FXCollections.observableArrayList();

    private TableView<Request> tableView;

    private TextField topicField;
    private TextArea descriptionArea;
    private ComboBox<String> statusComboBox;

    private ComboBox<String> filterFieldComboBox;
    private TextField filterValueField;

    private Button addButton;
    private Button updateButton;
    private Button deleteButton;
    private Button clearButton;
    private Button checkButton;
    private Button filterButton;
    private Button searchButton;
    private Button resetButton;

    private ProgressBar progressBar;
    private Label statusLabel;

    private Request selectedRequest;

    public BorderPane createView() {
        BorderPane root = new BorderPane();

        Label titleLabel = new Label("Система обліку заявок користувачів");
        titleLabel.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        VBox topBox = new VBox(titleLabel);
        topBox.setStyle("-fx-padding: 10;");
        root.setTop(topBox);

        GridPane formPane = createForm();
        HBox filterPane = createFilterPane();
        tableView = createTable();
        VBox buttonBox = createButtons();

        VBox centerBox = new VBox(10, formPane, filterPane, tableView, buttonBox);
        centerBox.setStyle("-fx-padding: 10;");

        root.setCenter(centerBox);

        loadData();
        addSelectionListener();

        logger.info("Інтерфейс програми створено");

        return root;
    }

    private GridPane createForm() {
        GridPane gridPane = new GridPane();
        gridPane.setHgap(10);
        gridPane.setVgap(10);

        Label topicLabel = new Label("Тема:");
        topicField = new TextField();
        topicField.setPromptText("Введіть тему заявки");

        Label descriptionLabel = new Label("Опис:");
        descriptionArea = new TextArea();
        descriptionArea.setPromptText("Введіть опис заявки");
        descriptionArea.setPrefRowCount(3);

        Label statusLabelText = new Label("Статус:");
        statusComboBox = new ComboBox<>();
        statusComboBox.getItems().addAll("Нова", "В обробці", "Виконана");
        statusComboBox.setValue("Нова");

        gridPane.add(topicLabel, 0, 0);
        gridPane.add(topicField, 1, 0);

        gridPane.add(descriptionLabel, 0, 1);
        gridPane.add(descriptionArea, 1, 1);

        gridPane.add(statusLabelText, 0, 2);
        gridPane.add(statusComboBox, 1, 2);

        return gridPane;
    }

    private HBox createFilterPane() {
        Label filterLabel = new Label("Поле:");

        filterFieldComboBox = new ComboBox<>();
        filterFieldComboBox.getItems().addAll("Тема", "Опис", "Статус");
        filterFieldComboBox.setValue("Тема");

        filterValueField = new TextField();
        filterValueField.setPromptText("Введіть значення");
        filterValueField.setPrefWidth(250);

        filterButton = new Button("Фільтр");
        searchButton = new Button("Пошук");
        resetButton = new Button("Скинути");

        filterButton.setOnAction(event -> filterExact());
        searchButton.setOnAction(event -> searchLike());
        resetButton.setOnAction(event -> resetFilter());

        HBox hBox = new HBox(10,
                filterLabel,
                filterFieldComboBox,
                filterValueField,
                filterButton,
                searchButton,
                resetButton
        );

        hBox.setStyle("-fx-padding: 10 0 10 0;");

        return hBox;
    }

    private TableView<Request> createTable() {
        TableView<Request> table = new TableView<>();

        TableColumn<Request, Integer> idColumn = new TableColumn<>("ID");
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        idColumn.setPrefWidth(60);

        TableColumn<Request, String> topicColumn = new TableColumn<>("Тема");
        topicColumn.setCellValueFactory(new PropertyValueFactory<>("topic"));
        topicColumn.setPrefWidth(200);

        TableColumn<Request, String> descriptionColumn = new TableColumn<>("Опис");
        descriptionColumn.setCellValueFactory(new PropertyValueFactory<>("description"));
        descriptionColumn.setPrefWidth(300);

        TableColumn<Request, String> statusColumn = new TableColumn<>("Статус");
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        statusColumn.setPrefWidth(150);

        table.getColumns().addAll(idColumn, topicColumn, descriptionColumn, statusColumn);
        table.setItems(requestList);

        return table;
    }

    private VBox createButtons() {
        addButton = new Button("Додати");
        updateButton = new Button("Редагувати");
        deleteButton = new Button("Видалити");
        clearButton = new Button("Очистити");
        checkButton = new Button("Перевірити заявки");

        progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(300);

        statusLabel = new Label("Очікування дії");

        addButton.setOnAction(event -> addRequest());
        updateButton.setOnAction(event -> updateRequest());
        deleteButton.setOnAction(event -> deleteRequest());
        clearButton.setOnAction(event -> clearForm());
        checkButton.setOnAction(event -> checkRequestsInBackground());

        HBox buttonBox = new HBox(10, addButton, updateButton, deleteButton, clearButton, checkButton);
        HBox progressBox = new HBox(10, progressBar, statusLabel);

        VBox vBox = new VBox(10, buttonBox, progressBox);
        vBox.setStyle("-fx-padding: 10 0 0 0;");

        return vBox;
    }

    private void addSelectionListener() {
        tableView.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    selectedRequest = newValue;

                    if (newValue != null) {
                        topicField.setText(newValue.getTopic());
                        descriptionArea.setText(newValue.getDescription());
                        statusComboBox.setValue(newValue.getStatus());

                        logger.info("Обрано заявку ID=" + newValue.getId());
                    }
                }
        );
    }

    private void addRequest() {
        try {
            String topic = topicField.getText();
            String description = descriptionArea.getText();
            String status = statusComboBox.getValue();

            requestService.addRequest(topic, description, status);

            logger.info("Додано нову заявку: " + topic);

            loadData();
            clearForm();

        } catch (IllegalArgumentException e) {
            logger.warning("Помилка додавання заявки: " + e.getMessage());
            showAlert(e.getMessage());
        }
    }

    private void updateRequest() {
        if (selectedRequest == null) {
            showAlert("Оберіть заявку для редагування");
            logger.warning("Спроба редагування без вибраної заявки");
            return;
        }

        try {
            String topic = topicField.getText();
            String description = descriptionArea.getText();
            String status = statusComboBox.getValue();

            requestService.updateRequest(
                    selectedRequest.getId(),
                    topic,
                    description,
                    status
            );

            logger.info("Оновлено заявку ID=" + selectedRequest.getId());

            loadData();
            clearForm();

        } catch (IllegalArgumentException e) {
            logger.warning("Помилка редагування заявки: " + e.getMessage());
            showAlert(e.getMessage());
        }
    }

    private void deleteRequest() {
        if (selectedRequest == null) {
            showAlert("Оберіть заявку для видалення");
            logger.warning("Спроба видалення без вибраної заявки");
            return;
        }

        int id = selectedRequest.getId();

        requestService.deleteRequest(id);

        logger.info("Видалено заявку ID=" + id);

        loadData();
        clearForm();
    }

    private void filterExact() {
        try {
            String field = mapComboBoxValueToField(filterFieldComboBox.getValue());
            String value = filterValueField.getText();

            List<Request> filtered = requestService.filterExact(field, value);
            requestList.setAll(filtered);

            logger.info("Виконано фільтр: " + field + " = " + value);

        } catch (IllegalArgumentException e) {
            logger.warning("Помилка фільтрації: " + e.getMessage());
            showAlert(e.getMessage());
        }
    }

    private void searchLike() {
        try {
            String field = mapComboBoxValueToField(filterFieldComboBox.getValue());
            String value = filterValueField.getText();

            List<Request> filtered = requestService.filterLike(field, value);
            requestList.setAll(filtered);

            logger.info("Виконано пошук: " + field + " LIKE " + value);

        } catch (IllegalArgumentException e) {
            logger.warning("Помилка пошуку: " + e.getMessage());
            showAlert(e.getMessage());
        }
    }

    private void resetFilter() {
        filterValueField.clear();
        loadData();

        logger.info("Фільтр скинуто");
    }

    private String mapComboBoxValueToField(String value) {
        return switch (value) {
            case "Тема" -> "topic";
            case "Опис" -> "description";
            case "Статус" -> "status";
            default -> "topic";
        };
    }

    private void loadData() {
        requestList.setAll(requestService.getAllRequests());
        logger.info("Дані завантажено з бази MySQL");
    }

    private void clearForm() {
        selectedRequest = null;

        topicField.clear();
        descriptionArea.clear();
        statusComboBox.setValue("Нова");

        if (tableView != null) {
            tableView.getSelectionModel().clearSelection();
        }
    }

    private void checkRequestsInBackground() {
        logger.info("Користувач запустив фонову перевірку заявок");

        Task<List<Request>> task = new Task<>() {
            @Override
            protected List<Request> call() throws Exception {
                logger.info("Початок перевірки заявок");

                List<Request> requests = requestService.getAllRequests();
                int total = requests.size();

                if (total == 0) {
                    updateProgress(0, 1);
                    updateMessage("Немає заявок для перевірки");
                    logger.info("Список заявок порожній");
                    return requests;
                }

                for (int i = 0; i < total; i++) {
                    Request request = requests.get(i);

                    if (request.getTopic() == null || request.getTopic().trim().isEmpty()) {
                        logger.warning("Заявка без теми. ID=" + request.getId());
                    }

                    if (request.getDescription() == null || request.getDescription().trim().isEmpty()) {
                        logger.warning("Заявка без опису. ID=" + request.getId());
                    }

                    if (request.getStatus() == null || request.getStatus().trim().isEmpty()) {
                        logger.warning("Заявка без статусу. ID=" + request.getId());
                    }

                    Thread.sleep(500);

                    updateProgress(i + 1, total);
                    updateMessage("Перевірено " + (i + 1) + " з " + total + " заявок");
                }

                logger.info("Фонова перевірка заявок завершена");
                return requests;
            }
        };

        progressBar.progressProperty().unbind();
        statusLabel.textProperty().unbind();

        progressBar.progressProperty().bind(task.progressProperty());
        statusLabel.textProperty().bind(task.messageProperty());

        checkButton.setDisable(true);

        task.setOnSucceeded(event -> {
            requestList.setAll(task.getValue());

            progressBar.progressProperty().unbind();
            statusLabel.textProperty().unbind();

            progressBar.setProgress(1);
            statusLabel.setText("Перевірку завершено");

            checkButton.setDisable(false);

            logger.info("Результат фонової перевірки передано в TableView");
        });

        task.setOnFailed(event -> {
            progressBar.progressProperty().unbind();
            statusLabel.textProperty().unbind();

            progressBar.setProgress(0);
            statusLabel.setText("Помилка під час перевірки");

            checkButton.setDisable(false);

            logger.severe("Помилка фонової перевірки: " + task.getException().getMessage());
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void showAlert(String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Помилка");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}