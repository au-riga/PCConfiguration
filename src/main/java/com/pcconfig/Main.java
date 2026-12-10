package com.pcconfig;

import com.pcconfig.model.ComputerInfo;
import com.pcconfig.model.PhysicalDiskInfo;
import com.pcconfig.model.GpuInfo;
import com.pcconfig.service.ComputerInfoService;
import com.pcconfig.util.MemoryUtils;
import com.pcconfig.service.ConfigurationStorageService;
import com.pcconfig.model.ComparisonResult;
import com.pcconfig.service.ComparisonService;

import java.util.List;

import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        // Создаём сервис сбора конфигурации
        ComputerInfoService service = new ComputerInfoService();

        // Получаем всю информацию о компьютере
        ComputerInfo pc = service.collect();

        // Системная информация
        System.out.println("=== КОНФИГУРАЦИЯ ПК ===");

        System.out.println("Имя компьютера: " + pc.computerName());

        // Процессор
        System.out.println("\n=== ПРОЦЕССОР ===");

        System.out.println("Модель: " + pc.processorName());

        System.out.println("Физические ядра: " + pc.physicalCoreCount());

        System.out.println("Логические процессоры: " + pc.logicalProcessorCount());

        System.out.printf("Частота по реестру: %.2f ГГц%n", pc.processorFrequency() / 1000.0);

        // Оперативная память
        System.out.println("\n=== ОПЕРАТИВНАЯ ПАМЯТЬ ===");

        System.out.printf("Всего ОЗУ: %.2f ГиБ%n", MemoryUtils.bytesToGiB(pc.totalMemory()));

        System.out.printf("Доступно ОЗУ: %.2f ГиБ%n", MemoryUtils.bytesToGiB(pc.availableMemory()));

        System.out.println("Использование ОЗУ: " + pc.memoryLoad() + "%");

        // Физические накопители
        System.out.println("\n=== НАКОПИТЕЛИ ===");

        for (PhysicalDiskInfo disk : pc.disk()) {

            System.out.println("Модель: " + disk.getModel());
            System.out.println("Тип: " + disk.getType());
            System.out.println("Интерфейс: " + disk.getBusType());

            if (disk.getSizeBytes() >= 0) {
                System.out.printf("Объём: %.2f ГиБ%n",
                        MemoryUtils.bytesToGiB(disk.getSizeBytes()));
            } else {
                System.out.println("Объём: неизвестен");
            }

            System.out.println("------------------------");
        }

        // Видеокарты
        System.out.println("\n=== ВИДЕОКАРТЫ ===");

        for (GpuInfo gpu : pc.gpus()) {

            System.out.println("Модель: " + gpu.getModel());

            System.out.printf("Видеопамять: %.2f ГиБ%n", MemoryUtils.bytesToGiB(gpu.getMemoryBytes()));

            System.out.println("------------------------");
        }

        // Операционная система
        System.out.println("\n=== ОПЕРАЦИОННАЯ СИСТЕМА ===");

        System.out.println("Название: " + pc.osName());
        System.out.println("Версия: " + pc.osVersion());
        System.out.println("Сборка: " + pc.osBuild());

        //Сервис хранения конфигурации
        ConfigurationStorageService storage =
                new ConfigurationStorageService();

        try {

            // Сохраняем текущую конфигурацию
            storage.save(pc, "configuration.json");

            System.out.println("\nКонфигурация сохранена!");

            // Загружаем конфигурацию из файла
            ComputerInfo loadedPc = storage.load("test.json");

            // Создаём сервис сравнения
            ComparisonService comparisonService =
                    new ComparisonService();

            // Сравниваем текущую и загруженную конфигурации
            List<ComparisonResult> results =
                    comparisonService.compare(pc, loadedPc);

            System.out.println("\n=== СРАВНЕНИЕ КОНФИГУРАЦИЙ ===");

            // Выводим результаты сравнения
            for (ComparisonResult result : results) {

                System.out.println("\n" + result.parameter());

                System.out.println("ПК №1: " + result.firstValue());

                System.out.println("ПК №2: " + result.secondValue());

                if (result.equal()) {
                    System.out.println("Результат: совпадают");
                } else {
                    System.out.println("Результат: различаются");
                }
            }


        } catch (IOException e) {

            System.out.println("Ошибка работы с файлом: " + e.getMessage());
        }
    }
}