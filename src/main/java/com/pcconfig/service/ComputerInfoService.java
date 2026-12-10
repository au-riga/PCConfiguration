package com.pcconfig.service;

import com.pcconfig.model.ComputerInfo;
import com.pcconfig.nativeapi.structures.MemoryStatusEx;

public class ComputerInfoService {

    // Сервисы для получения характеристик компьютера
    private final SystemInfoService systemService = new SystemInfoService();

    private final ProcessorInfoService processorService = new ProcessorInfoService();

    private final PhysicalDiskService diskService = new PhysicalDiskService();

    private final GpuInfoService gpuService = new GpuInfoService();

    private final OsInfoService osService = new OsInfoService();

    // Собираем полную конфигурацию компьютера
    public ComputerInfo collect() {

        // Получаем информацию об оперативной памяти
        MemoryStatusEx memory = systemService.getMemoryStatus();

        // Создаём объект с полной конфигурацией ПК
        return new ComputerInfo(

                // Имя компьютера
                systemService.getComputerName(),

                // Процессор
                processorService.getProcessorName(),
                processorService.getPhysicalCoreCount(),
                systemService.getProcessorCount(),
                processorService.getProcessorFrequency(),

                // Оперативная память
                memory.ullTotalPhys,
                memory.ullAvailPhys,
                memory.dwMemoryLoad,

                // Накопители
                diskService.getAllPhysicalDisks(),

                // Видеокарты
                gpuService.getAllGpus(),

                // Операционная система
                osService.getOsName(),
                osService.getOsVersion(),
                osService.getOsBuild()
        );
    }
}