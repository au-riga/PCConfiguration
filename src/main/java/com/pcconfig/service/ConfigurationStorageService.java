package com.pcconfig.service;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.pcconfig.model.ComputerInfo;

import java.nio.file.Files;
import java.nio.file.Path;
import java.io.IOException;

public class ConfigurationStorageService {

    // Создаём объект Gson для работы с JSON
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    // Сохраняем конфигурацию компьютера в файл
    public void save(ComputerInfo computer, String filePath) throws IOException {

        // Преобразуем объект Java в JSON
        String json = gson.toJson(computer);

        // Записываем JSON в файл
        Files.writeString(Path.of(filePath), json);
    }

    // Загружаем конфигурацию компьютера из файла
    public ComputerInfo load(String filePath) throws IOException {

        // Читаем содержимое файла
        String json = Files.readString(Path.of(filePath));

        // Преобразуем JSON обратно в объект Java
        return gson.fromJson(json, ComputerInfo.class);
    }
}