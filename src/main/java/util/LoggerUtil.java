package org.example.util;

import java.io.IOException;
import java.util.logging.*;

public class LoggerUtil {
    private static boolean initialized = false;

    public static void setupLogger() {
        if (initialized) {
            return;
        }

        try {
            Logger rootLogger = Logger.getLogger("");

            for (Handler handler : rootLogger.getHandlers()) {
                rootLogger.removeHandler(handler);
            }

            FileHandler fileHandler = new FileHandler("app.log", true);
            fileHandler.setFormatter(new SimpleFormatter());

            ConsoleHandler consoleHandler = new ConsoleHandler();
            consoleHandler.setFormatter(new SimpleFormatter());

            rootLogger.addHandler(fileHandler);
            rootLogger.addHandler(consoleHandler);

            rootLogger.setLevel(Level.INFO);

            initialized = true;

        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}