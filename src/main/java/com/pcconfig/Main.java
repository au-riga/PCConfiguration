package com.pcconfig;

import com.pcconfig.service.SystemInfoService;
import com.pcconfig.service.PhysicalDiskService;
import com.pcconfig.nativeapi.structures.MemoryStatusEx;
import com.pcconfig.model.PhysicalDiskInfo;
import com.pcconfig.util.MemoryUtils;
import com.pcconfig.service.ProcessorInfoService;

import java.util.List;

public class Main {

    public static void main(String[] args) {

        // Создаём сервис системной информации
        SystemInfoService service = new SystemInfoService();

        // Создаём сервис физических накопителей
        PhysicalDiskService physicalDiskService = new PhysicalDiskService();

        // Получаем информацию о компьютере
        String computerName = service.getComputerName();

        int processorCount = service.getProcessorCount();

        MemoryStatusEx memory = service.getMemoryStatus();

        // Переводим объём ОЗУ в ГиБ
        double totalMemory = MemoryUtils.bytesToGiB(memory.ullTotalPhys);

        double availableMemory = MemoryUtils.bytesToGiB(memory.ullAvailPhys);

        //Получаем информацию процессора
        ProcessorInfoService processorService = new ProcessorInfoService();


        // ========================================
        // ВЫВОД СИСТЕМНОЙ ИНФОРМАЦИИ
        // ========================================

        System.out.println("=== СИСТЕМНАЯ ИНФОРМАЦИЯ ===");

        System.out.println("Имя компьютера: " + computerName);


        // ========================================
        // ВЫВОД ИНФОРМАЦИИ О ПРОЦЕССОРЕ
        // ========================================

        System.out.println("\n=== ПРОЦЕССОР ===");

        System.out.println("Модель: " + processorService.getProcessorName());

        System.out.println("Физические ядра: " + processorService.getPhysicalCoreCount());

        System.out.println("Логические ядра: " + processorCount);

        System.out.printf("Частота по реестру: %.2f ГГц%n", processorService.getProcessorFrequency() / 1000.0);

        // ========================================
        // ВЫВОД ИНФОРМАЦИИ ОБ ОЗУ
        // ========================================

        System.out.println("\n=== ОПЕРАТИВНАЯ ПАМЯТЬ ===");

        System.out.printf("Всего ОЗУ: %.2f ГиБ%n", totalMemory);

        System.out.printf("Доступно ОЗУ: %.2f ГиБ%n", availableMemory);

        System.out.println("Использование ОЗУ: " + memory.dwMemoryLoad + "%");


        // ========================================
        // ВЫВОД ИНФОРМАЦИИ О НАКОПИТЕЛЯХ
        // ========================================

        System.out.println("\n=== ФИЗИЧЕСКИЕ НАКОПИТЕЛИ ===");

        // Получаем список всех накопителей
        List<PhysicalDiskInfo> disks = physicalDiskService.getAllPhysicalDisks();

        System.out.println("Количество обнаруженных накопителей: " + disks.size());

        // Перебираем все накопители
        for (int i = 0; i < disks.size(); i++) {

            // Получаем очередной объект из списка
            PhysicalDiskInfo disk = disks.get(i);

            System.out.println("\nНакопитель №" + (i + 1));

            System.out.println("Модель: " + disk.getModel());

            System.out.println("Тип: " + disk.getType());

            // Проверяем, удалось ли получить объём
            if (disk.getSizeBytes() >= 0) {
                System.out.printf("Объём: %.2f ГиБ%n", MemoryUtils.bytesToGiB(disk.getSizeBytes()));

            } else {
                System.out.println("Объём: не удалось определить");
            }
            System.out.println("--------------------------------");
        }
    }
}