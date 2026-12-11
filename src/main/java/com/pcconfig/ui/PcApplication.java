package com.pcconfig.ui;

import atlantafx.base.theme.PrimerDark;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class PcApplication extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        Application.setUserAgentStylesheet(new PrimerDark().getUserAgentStylesheet());

        // Загружаем интерфейс из FXML-файла
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/main-view.fxml"));

        // Создаём сцену
        Scene scene = new Scene(loader.load(), 1200, 750);

        // Подключаем собственное оформление
        scene.getStylesheets().add(
                getClass().getResource("/css/style.css").toExternalForm());

        // Настраиваем главное окно
        stage.setTitle("PCConfiguration");
        stage.setMinWidth(900);
        stage.setMinHeight(600);
        stage.setScene(scene);

        // Показываем окно
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}