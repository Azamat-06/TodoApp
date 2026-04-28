package com.todo;

import com.todo.repository.DatabaseManager;
import com.todo.repository.TaskRepository;
import com.todo.service.TaskService;
import com.todo.ui.ConsoleUI;

public class Main {

    public static void main(String[] args) {
        System.out.println("  Подключение к базе данных...");
        try {
            DatabaseManager.init();

            TaskRepository repository = new TaskRepository();
            repository.createTableIfNotExists();

            TaskService service = new TaskService(repository);
            ConsoleUI   ui      = new ConsoleUI(service);

            ui.run();

        } catch (Exception e) {
            System.err.println("[ОШИБКА] " + e.getMessage());
            System.err.println("Убедитесь, что PostgreSQL запущен и настройки в application.properties верны.");
            System.exit(1);
        } finally {
            DatabaseManager.close();
        }
    }
}
