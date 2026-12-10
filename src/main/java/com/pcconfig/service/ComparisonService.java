package com.pcconfig.service;

import com.pcconfig.model.ComputerInfo;
import com.pcconfig.model.ComparisonResult;
import com.pcconfig.model.GpuInfo;
import com.pcconfig.model.PhysicalDiskInfo;
import com.pcconfig.util.MemoryUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

public class ComparisonService {

    // Сравниваем две конфигурации компьютеров
    public List<ComparisonResult> compare(
            ComputerInfo first,
            ComputerInfo second) {

        List<ComparisonResult> results = new ArrayList<>();

        // Процессор
        results.add(compareValue(
                "Модель процессора", first.processorName(), second.processorName()
        ));

        results.add(compareValue("Физические ядра", first.physicalCoreCount(), second.physicalCoreCount()
        ));

        results.add(compareValue("Логические процессоры", first.logicalProcessorCount(), second.logicalProcessorCount()
        ));

        results.add(new ComparisonResult(
                "Частота процессора по реестру",
                first.processorFrequency() + " МГц",
                second.processorFrequency() + " МГц",
                first.processorFrequency() == second.processorFrequency()
        ));

        // Оперативная память
        results.add(new ComparisonResult(
                "Объём ОЗУ",
                formatMemory(first.totalMemory()),
                formatMemory(second.totalMemory()), first.totalMemory() == second.totalMemory()
        ));

        // Накопители
        results.add(compareValue(
                "Количество накопителей",
                first.disk().size(),
                second.disk().size()
        ));

        results.add(compareDisks(
                first.disk(),
                second.disk()
        ));

        // Видеокарты
        results.add(compareValue(
                "Количество видеокарт",
                first.gpus().size(),
                second.gpus().size()
        ));

        results.add(compareGpus(
                first.gpus(),
                second.gpus()
        ));

        // Операционная система
        results.add(compareValue(
                "Название Windows", first.osName(), second.osName()
        ));

        results.add(compareValue(
                "Версия Windows", first.osVersion(), second.osVersion()
        ));

        results.add(compareValue(
                "Сборка Windows", first.osBuild(), second.osBuild()
        ));

        return results;
    }

    // Универсальный метод сравнения двух значений
    private ComparisonResult compareValue(
            String parameter,
            Object first,
            Object second) {

        return new ComparisonResult(
                parameter,
                String.valueOf(first),
                String.valueOf(second),
                Objects.equals(first, second)
        );
    }

    // Преобразуем байты в удобный для отображения формат
    private String formatMemory(long bytes) {

        if (bytes < 0) {
            return "Неизвестно";
        }

        return String.format(
                "%.2f ГиБ", MemoryUtils.bytesToGiB(bytes)
        );
    }

    // Сравниваем списки накопителей
    private ComparisonResult compareDisks(
            List<PhysicalDiskInfo> first,
            List<PhysicalDiskInfo> second) {

        List<String> firstDisks = new ArrayList<>();
        List<String> secondDisks = new ArrayList<>();

        for (PhysicalDiskInfo disk : first) {
            firstDisks.add(describeDisk(disk));
        }

        for (PhysicalDiskInfo disk : second) {
            secondDisks.add(describeDisk(disk));
        }
        // Сортируем, чтобы порядок устройств
        // не влиял на результат сравнения
        Collections.sort(firstDisks);
        Collections.sort(secondDisks);

        return new ComparisonResult(
                "Накопители",
                String.join("\n", firstDisks),
                String.join("\n", secondDisks),
                firstDisks.equals(secondDisks)
        );
    }

    // Формируем описание накопителя
    private String describeDisk(PhysicalDiskInfo disk) {

        return disk.getModel() + " | " + disk.getType() + " | " + disk.getBusType() + " | " + formatMemory(disk.getSizeBytes()) + " (" + disk.getSizeBytes() + " байт)";
    }

    // Сравниваем списки видеокарт
    private ComparisonResult compareGpus(List<GpuInfo> first, List<GpuInfo> second) {

        List<String> firstGpus = new ArrayList<>();
        List<String> secondGpus = new ArrayList<>();

        for (GpuInfo gpu : first) {
            firstGpus.add(describeGpu(gpu));
        }

        for (GpuInfo gpu : second) {
            secondGpus.add(describeGpu(gpu));
        }

        Collections.sort(firstGpus);
        Collections.sort(secondGpus);

        return new ComparisonResult(
                "Видеокарты",
                String.join("\n", firstGpus),
                String.join("\n", secondGpus),
                firstGpus.equals(secondGpus)
        );
    }

    // Формируем описание видеокарты
    private String describeGpu(GpuInfo gpu) {

        return gpu.getModel() + " | " + formatMemory(gpu.getMemoryBytes()) + " (" + gpu.getMemoryBytes() + " байт)";
    }
}