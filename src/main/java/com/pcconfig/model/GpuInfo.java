package com.pcconfig.model;

public class GpuInfo {

    // Модель видеокарты
    private final String model;

    // Объём видеопамяти в байтах
    private final long memoryBytes;


    public GpuInfo(String model, long memoryBytes) {
        this.model = model;
        this.memoryBytes = memoryBytes;
    }

    // Получаем модель
    public String getModel() {
        return model;
    }

    // Получаем объём видеопамяти
    public long getMemoryBytes() {
        return memoryBytes;
    }
}