package com.pcconfig.ui;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class MainController {

    // Заголовок текущей страницы
    @FXML
    private Label pageTitle;

    // Основная рабочая область
    @FXML
    private StackPane contentPane;

    // Выполняется после загрузки FXML
    @FXML
    private void initialize() {
        showOverview();
    }

    // Страница обзора
    @FXML
    private void showOverview() {
        showPage("Обзор", "Общая конфигурация компьютера");
    }

    // Страница процессора
    @FXML
    private void showProcessor() {
        showPage("Процессор", "Информация о процессоре");
    }

    // Страница видеокарт
    @FXML
    private void showGpus() {
        showPage("Видеокарты", "Информация о видеокартах");
    }

    // Страница оперативной памяти
    @FXML
    private void showMemory() {
        showPage("Оперативная память", "Информация об оперативной памяти");
    }

    // Страница накопителей
    @FXML
    private void showDisks() {
        showPage("Накопители", "Информация о физических накопителях");
    }

    // Страница сохранённых конфигураций
    @FXML
    private void showConfigurations() {
        showPage("Конфигурации", "Сохранённые конфигурации компьютеров");
    }

    // Страница сравнения
    @FXML
    private void showComparison() {
        showPage("Сравнение", "Сравнение конфигураций компьютеров");
    }

    // Универсальный метод переключения страниц
    private void showPage(String title, String description) {

        // Изменяем заголовок
        pageTitle.setText(title);

        // Очищаем содержимое предыдущей страницы
        contentPane.getChildren().clear();

        // Создаём содержимое новой страницы
        Label label = new Label(description);
        label.getStyleClass().add("placeholder-text");

        contentPane.getChildren().add(label);
    }
}