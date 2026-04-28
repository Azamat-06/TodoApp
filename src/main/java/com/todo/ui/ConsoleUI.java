package com.todo.ui;

import com.todo.model.Task;
import com.todo.model.Task.Priority;
import com.todo.model.Task.Status;
import com.todo.service.TaskService;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;

public class ConsoleUI {

    private static final String RESET  = "\033[0m";
    private static final String BOLD   = "\033[1m";
    private static final String GREEN  = "\033[32m";
    private static final String YELLOW = "\033[33m";
    private static final String RED    = "\033[31m";
    private static final String CYAN   = "\033[36m";
    private static final String DIM    = "\033[2m";

    private final TaskService service;
    private final Scanner scanner;
    private static final DateTimeFormatter FMT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    public ConsoleUI(TaskService service) {
        this.service = service;
        this.scanner = new Scanner(System.in);
    }

    public void run() {
        printBanner();
        boolean running = true;
        while (running) {
            printMenu();
            String choice = prompt("Выберите действие").trim();
            System.out.println();
            switch (choice) {
                case "1" -> addTask();
                case "2" -> listTasks();
                case "3" -> viewTask();
                case "4" -> updateTask();
                case "5" -> markTask();
                case "6" -> deleteTask();
                case "7" -> filterByStatus();
                case "8" -> filterByPriority();
                case "9" -> showStats();
                case "0" -> running = false;
                default  -> warn("Неизвестная команда. Попробуйте снова.");
            }
        }
        System.out.println(CYAN + "\n  До свидания! 👋" + RESET);
    }

    // ── MENU ─────────────────────────────────────────────────────────────────

    private void printBanner() {
        System.out.println(CYAN + BOLD);
        System.out.println("  ╔══════════════════════════════════╗");
        System.out.println("  ║         📋  TODO  APP            ║");
        System.out.println("  ║    Java + PostgreSQL Console      ║");
        System.out.println("  ╚══════════════════════════════════╝");
        System.out.println(RESET);
    }

    private void printMenu() {
        System.out.println(BOLD + "  ─────────────── МЕНЮ ───────────────" + RESET);
        System.out.println("  1. ➕  Добавить задачу");
        System.out.println("  2. 📋  Все задачи");
        System.out.println("  3. 🔍  Просмотр задачи");
        System.out.println("  4. ✏️   Редактировать задачу");
        System.out.println("  5. ✅  Изменить статус");
        System.out.println("  6. 🗑️   Удалить задачу");
        System.out.println("  7. 🔎  Фильтр по статусу");
        System.out.println("  8. 🔎  Фильтр по приоритету");
        System.out.println("  9. 📊  Статистика");
        System.out.println("  0. 🚪  Выход");
        System.out.println(BOLD + "  ─────────────────────────────────────" + RESET);
    }

    // ── ACTIONS ──────────────────────────────────────────────────────────────

    private void addTask() {
        System.out.println(BOLD + "  ── Новая задача ──" + RESET);
        String title = prompt("Название");
        String desc  = prompt("Описание (Enter — пропустить)");
        Priority priority = choosePriority();

        Task created = service.addTask(title, desc.isBlank() ? null : desc, priority);
        success("Задача создана: " + created);
    }

    private void listTasks() {
        List<Task> tasks = service.getAllTasks();
        if (tasks.isEmpty()) {
            warn("  Задач пока нет.");
            return;
        }
        printTaskTable(tasks);
    }

    private void viewTask() {
        int id = promptInt("ID задачи");
        Optional<Task> opt = service.getTaskById(id);
        if (opt.isEmpty()) {
            warn("Задача #" + id + " не найдена.");
            return;
        }
        printTaskDetail(opt.get());
    }

    private void updateTask() {
        int id = promptInt("ID задачи для редактирования");
        Optional<Task> opt = service.getTaskById(id);
        if (opt.isEmpty()) { warn("Задача не найдена."); return; }

        Task current = opt.get();
        System.out.println("  Текущее название: " + current.getTitle());
        String title = prompt("Новое название (Enter — оставить)");
        String desc  = prompt("Новое описание  (Enter — оставить)");
        System.out.println("  Текущий приоритет: " + current.getPriority());
        String prioInput = prompt("Новый приоритет LOW/MEDIUM/HIGH (Enter — оставить)");

        Priority priority = null;
        if (!prioInput.isBlank()) {
            try { priority = Priority.valueOf(prioInput.toUpperCase()); }
            catch (Exception e) { warn("Неверный приоритет, оставлен прежний."); }
        }

        boolean ok = service.updateTask(id,
                title.isBlank()  ? null : title,
                desc.isBlank()   ? null : desc,
                priority, null);
        if (ok) success("Задача обновлена."); else warn("Ошибка обновления.");
    }

    private void markTask() {
        int id = promptInt("ID задачи");
        System.out.println("  1. В работе   2. Готово");
        String s = prompt("Выберите статус").trim();
        boolean ok = switch (s) {
            case "1" -> service.markInProgress(id);
            case "2" -> service.markDone(id);
            default  -> { warn("Неверный выбор."); yield false; }
        };
        if (ok) success("Статус обновлён.");
    }

    private void deleteTask() {
        int id = promptInt("ID задачи для удаления");
        String confirm = prompt("Удалить задачу #" + id + "? (y/n)").trim();
        if (!confirm.equalsIgnoreCase("y")) { System.out.println("  Отменено."); return; }
        if (service.deleteTask(id)) success("Задача удалена."); else warn("Задача не найдена.");
    }

    private void filterByStatus() {
        System.out.println("  PENDING / IN_PROGRESS / DONE");
        String s = prompt("Статус").trim().toUpperCase();
        try {
            Status status = Status.valueOf(s);
            printTaskTable(service.getTasksByStatus(status));
        } catch (Exception e) {
            warn("Неверный статус.");
        }
    }

    private void filterByPriority() {
        Priority p = choosePriority();
        printTaskTable(service.getTasksByPriority(p));
    }

    private void showStats() {
        System.out.println(BOLD + "  📊  Статистика:" + RESET);
        service.printStats();
        System.out.println();
    }

    // ── DISPLAY HELPERS ──────────────────────────────────────────────────────

    private void printTaskTable(List<Task> tasks) {
        if (tasks.isEmpty()) { warn("  Список пуст."); return; }
        System.out.println();
        System.out.printf(DIM + "  %-4s  %-30s  %-10s  %-12s  %s%n" + RESET,
                "ID", "Название", "Приоритет", "Статус", "Создана");
        System.out.println(DIM + "  " + "─".repeat(75) + RESET);
        for (Task t : tasks) {
            String statusColor = switch (t.getStatus()) {
                case DONE        -> GREEN;
                case IN_PROGRESS -> YELLOW;
                default          -> RESET;
            };
            String prioColor = switch (t.getPriority()) {
                case HIGH   -> RED;
                case MEDIUM -> YELLOW;
                default     -> RESET;
            };
            System.out.printf("  %-4d  %-30s  %s%-10s%s  %s%-12s%s  %s%n",
                    t.getId(),
                    truncate(t.getTitle(), 30),
                    prioColor,  t.getPriority(),  RESET,
                    statusColor, t.getStatus(),   RESET,
                    t.getCreatedAt().format(FMT));
        }
        System.out.println();
    }

    private void printTaskDetail(Task t) {
        System.out.println();
        System.out.println(BOLD + "  ── Задача #" + t.getId() + " ──" + RESET);
        System.out.println("  Название:   " + t.getTitle());
        System.out.println("  Описание:   " + (t.getDescription() != null ? t.getDescription() : "—"));
        System.out.println("  Приоритет:  " + t.getPriority());
        System.out.println("  Статус:     " + t.getStatus());
        System.out.println("  Создана:    " + t.getCreatedAt().format(FMT));
        System.out.println("  Обновлена:  " + t.getUpdatedAt().format(FMT));
        System.out.println();
    }

    // ── INPUT HELPERS ─────────────────────────────────────────────────────────

    private String prompt(String label) {
        System.out.print(CYAN + "  » " + label + ": " + RESET);
        return scanner.nextLine();
    }

    private int promptInt(String label) {
        while (true) {
            try { return Integer.parseInt(prompt(label).trim()); }
            catch (NumberFormatException e) { warn("Введите число."); }
        }
    }

    private Priority choosePriority() {
        while (true) {
            String s = prompt("Приоритет [LOW / MEDIUM / HIGH]").trim().toUpperCase();
            try { return Priority.valueOf(s); }
            catch (Exception e) { warn("Неверный приоритет. Попробуйте снова."); }
        }
    }

    private void success(String msg) { System.out.println(GREEN + "  ✓ " + msg + RESET + "\n"); }
    private void warn(String msg)    { System.out.println(YELLOW + "  ⚠ " + msg + RESET + "\n"); }

    private String truncate(String s, int max) {
        if (s == null) return "";
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }
}
