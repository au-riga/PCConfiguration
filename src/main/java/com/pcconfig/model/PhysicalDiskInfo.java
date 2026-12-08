package com.pcconfig.model;

// Класс для хранения информации
// об одном физическом накопителе
public class PhysicalDiskInfo {

    // Путь к устройству
    private final String devicePath;

    // Модель накопителя
    private final String model;

    // Тип накопителя: SSD, HDD или неизвестный
    private final String type;

    // Интерфейс подключения
    private final String busType;

    // Полный объём накопителя в байтах
    private final long sizeBytes;

    // Конструктор класса
    public PhysicalDiskInfo(
            String devicePath,
            String model,
            String type,
            String busType,
            long sizeBytes
    ) {
        this.devicePath = devicePath;
        this.model = model;
        this.type = type;
        this.busType = busType;
        this.sizeBytes = sizeBytes;
    }

    // Возвращаем путь к устройству
    public String getDevicePath() {
        return devicePath;
    }

    // Возвращаем модель накопителя
    public String getModel() {
        return model;
    }

    // Возвращаем тип накопителя
    public String getType() {
        return type;
    }

    // Возвращаем интерфейс подключения
    public String getBusType() {
        return busType;
    }

    // Возвращаем объём накопителя в байтах
    public long getSizeBytes() {
        return sizeBytes;
    }
}