package org.example;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.stage.Stage;
import org.example.controller.MainController;
import org.example.util.LoggerUtil;

import java.util.logging.Logger;

public class Main extends Application {

    private static final Logger logger = Logger.getLogger(Main.class.getName());

    @Override
    public void start(Stage stage) {
        LoggerUtil.setupLogger();

        logger.info("Запуск програми");

        MainController controller = new MainController();

        Scene scene = new Scene(controller.createView(), 800, 600);

        stage.setTitle("ЛР10 — Система обліку заявок");
        stage.setScene(scene);
        stage.show();

        logger.info("Головне вікно програми відкрито");
    }

    public static void main(String[] args) {
        launch();
    }
}