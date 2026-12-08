package com.pcconfig.service;

import com.pcconfig.model.PhysicalDiskInfo;
import com.pcconfig.nativeapi.Kernel32;
import com.pcconfig.nativeapi.SetupApi;
import com.pcconfig.nativeapi.structures.Guid;
import com.pcconfig.nativeapi.structures.DeviceInterfaceData;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.ptr.IntByReference;

import java.util.ArrayList;
import java.util.List;
import java.nio.charset.StandardCharsets;

public class PhysicalDiskService {

    // Разрешаем другим приложениям читать диск
    private static final int FILE_SHARE_READ = 1;

    // Разрешаем другим приложениям записывать на диск
    private static final int FILE_SHARE_WRITE = 2;

    // Открываем только существующее устройство
    private static final int OPEN_EXISTING = 3;

    // Запрос геометрии и полного объёма накопителя
    private static final int IOCTL_DISK_GET_DRIVE_GEOMETRY_EX =
            0x000700A0;

    // Запрос характеристик накопителя
    private static final int IOCTL_STORAGE_QUERY_PROPERTY =
            0x002D1400;

    // Запрос общих характеристик устройства
    private static final int STORAGE_DEVICE_PROPERTY = 0;

    // Запрос признака задержки позиционирования
    private static final int STORAGE_DEVICE_SEEK_PENALTY_PROPERTY = 7;

    // Стандартный тип запроса свойств
    private static final int PROPERTY_STANDARD_QUERY = 0;

    // Значение ошибочного дескриптора
    private static final Pointer INVALID_HANDLE_VALUE =
            Native.POINTER_SIZE == 8
                    ? Pointer.createConstant(-1L)
                    : Pointer.createConstant(-1);


    // ========================================
    // 1. ОБНАРУЖЕНИЕ ВСЕХ НАКОПИТЕЛЕЙ
    // ========================================

    public List<String> getPhysicalDiskPaths() {

        // Создаём список путей к накопителям
        List<String> diskPaths = new ArrayList<>();

        // Создаём идентификатор класса дисковых устройств
        Guid diskGuid = Guid.diskInterfaceGuid();

        // Получаем набор подключённых устройств
        Pointer deviceInfoSet =
                SetupApi.INSTANCE.SetupDiGetClassDevsW(
                        diskGuid,
                        null,
                        null,
                        SetupApi.DIGCF_PRESENT |
                                SetupApi.DIGCF_DEVICEINTERFACE
                );

        // Проверяем результат
        if (INVALID_HANDLE_VALUE.equals(deviceInfoSet)) {

            throw new IllegalStateException(
                    "Ошибка получения устройств: "
                            + Native.getLastError()
            );
        }

        try {

            // Индекс текущего устройства
            int index = 0;

            while (true) {

                // Создаём структуру очередного устройства
                DeviceInterfaceData data =
                        new DeviceInterfaceData();

                // Получаем устройство по индексу
                boolean success =
                        SetupApi.INSTANCE.SetupDiEnumDeviceInterfaces(
                                deviceInfoSet,
                                null,
                                diskGuid,
                                index,
                                data
                        );

                // Проверяем результат
                if (!success) {

                    int errorCode = Native.getLastError();

                    // Если устройств больше нет,
                    // завершаем цикл
                    if (errorCode == SetupApi.ERROR_NO_MORE_ITEMS) {
                        break;
                    }

                    throw new IllegalStateException(
                            "Ошибка перечисления устройств: "
                                    + errorCode
                    );
                }

                // Получаем путь к найденному устройству
                String devicePath =
                        getDevicePath(deviceInfoSet, data);
                // Добавляем путь в список
                diskPaths.add(devicePath);

                // Переходим к следующему устройству
                index++;
            }

            return diskPaths;

        } finally {

            // Освобождаем системные ресурсы
            SetupApi.INSTANCE.SetupDiDestroyDeviceInfoList(
                    deviceInfoSet
            );
        }
    }


    // ========================================
    // 2. ПОЛУЧЕНИЕ ПУТИ К УСТРОЙСТВУ
    // ========================================

    private String getDevicePath(
            Pointer deviceInfoSet,
            DeviceInterfaceData data
    ) {

        // Здесь Windows запишет необходимый размер буфера
        IntByReference requiredSize = new IntByReference();

        // Первый вызов: узнаём размер необходимой памяти
        boolean firstResult =
                SetupApi.INSTANCE.SetupDiGetDeviceInterfaceDetailW(
                        deviceInfoSet,
                        data,
                        null,
                        0,
                        requiredSize,
                        null
                );

        int errorCode = Native.getLastError();

        if (!firstResult &&
                errorCode != SetupApi.ERROR_INSUFFICIENT_BUFFER) {

            throw new IllegalStateException(
                    "Ошибка определения размера буфера: "
                            + errorCode
            );
        }

        // Получаем необходимый размер
        int bufferSize = requiredSize.getValue();

        if (bufferSize < 6) {
            throw new IllegalStateException(
                    "Некорректный размер буфера устройства"
            );
        }

        // Выделяем нативную память
        try (Memory detail = new Memory(bufferSize)) {

            detail.clear();

            // Размер фиксированной части структуры:
            // 8 байт для 64-битного процесса,
            // 6 байт для 32-битного Unicode-варианта
            int cbSize = Native.POINTER_SIZE == 8 ? 8 : 6;

            // Записываем размер структуры
            detail.setInt(0, cbSize);

            // Второй вызов: получаем реальные данные
            boolean success =
                    SetupApi.INSTANCE.SetupDiGetDeviceInterfaceDetailW(
                            deviceInfoSet,
                            data,
                            detail,
                            bufferSize,
                            requiredSize,
                            null
                    );

            if (!success) {
                throw new IllegalStateException(
                        "Ошибка получения пути устройства: "
                                + Native.getLastError()
                );
            }

            // Путь начинается со смещения 4 байта
            return detail.getWideString(4);
        }
    }


    // ========================================
    // 3. ОТКРЫТИЕ НАКОПИТЕЛЯ
    // ========================================

    private Pointer openDisk(String devicePath) {

        Pointer handle = Kernel32.INSTANCE.CreateFileW(
                new WString(devicePath),
                0,
                FILE_SHARE_READ | FILE_SHARE_WRITE,
                null,
                OPEN_EXISTING,
                0,
                null
        );

        if (INVALID_HANDLE_VALUE.equals(handle)) {

            throw new IllegalStateException(
                    "Ошибка открытия накопителя: "
                            + Native.getLastError()
            );
        }

        return handle;
    }


    // ========================================
    // 4. ПОЛУЧЕНИЕ ОБЪЁМА НАКОПИТЕЛЯ
    // ========================================

    private long getDiskSize(Pointer handle) {

        try (Memory buffer = new Memory(1024)) {

            buffer.clear();

            IntByReference bytesReturned = new IntByReference();
            boolean success =
                    Kernel32.INSTANCE.DeviceIoControl(
                            handle,
                            IOCTL_DISK_GET_DRIVE_GEOMETRY_EX,
                            null,
                            0,
                            buffer,
                            (int) buffer.size(),
                            bytesReturned,
                            null
                    );

            if (!success || bytesReturned.getValue() < 32){
                // -1 означает, что объём получить не удалось
                return -1;
            }

            // Читаем объём накопителя из структуры
            return buffer.getLong(24);
        }
    }


    // ========================================
    // 5. ПОЛУЧЕНИЕ СВОЙСТВ НАКОПИТЕЛЯ
    // ========================================

    private Memory queryStorageProperty(
            Pointer handle,
            int propertyId
    ) {

        // STORAGE_PROPERTY_QUERY занимает 12 байт
        try (Memory query = new Memory(12);
             Memory header = new Memory(8)) {

            query.clear();
            header.clear();

            // Идентификатор запрашиваемого свойства
            query.setInt(0, propertyId);

            // Тип запроса
            query.setInt(4, PROPERTY_STANDARD_QUERY);

            IntByReference bytesReturned =
                    new IntByReference();

            // Сначала узнаём размер ответа
            boolean success =
                    Kernel32.INSTANCE.DeviceIoControl(
                            handle,
                            IOCTL_STORAGE_QUERY_PROPERTY,
                            query,
                            (int) query.size(),
                            header,
                            (int) header.size(),
                            bytesReturned,
                            null
                    );

            if (!success || bytesReturned.getValue() < 8){
                return null;
            }

            // Размер полного дескриптора
            int descriptorSize = header.getInt(4);

            // Проверяем корректность размера
            if (descriptorSize < 8 || descriptorSize > 1024 * 1024){

                return null;
            }

            // Выделяем память для полного ответа
            Memory buffer = new Memory(descriptorSize);

            buffer.clear();

            // Получаем полный дескриптор
            success = Kernel32.INSTANCE.DeviceIoControl(
                    handle,
                    IOCTL_STORAGE_QUERY_PROPERTY,
                    query,
                    (int) query.size(),
                    buffer,
                    descriptorSize,
                    bytesReturned,
                    null
            );

            if (!success || bytesReturned.getValue() < 8 || bytesReturned.getValue() > descriptorSize){

                buffer.close();
                return null;
            }

            int actualSize = bytesReturned.getValue();

            // Если Windows вернула меньше данных,
            // сохраняем только фактически полученные байты
            if (actualSize < descriptorSize) {

                Memory result = new Memory(actualSize);

                byte[] bytes = buffer.getByteArray(
                        0, actualSize
                );

                result.write(0, bytes, 0, actualSize);

                buffer.close();

                return result;
            }

            return buffer;
        }
    }


    // ========================================
    // 6. ЧТЕНИЕ ТЕКСТОВЫХ ПОЛЕЙ
    // ========================================

    private String readDescriptorString(
            Memory buffer,
            int offset
    ) {

        // Проверяем наличие строки и границы буфера
        if (offset <= 0 || offset >= buffer.size()){
            return "";
        }

        int length = 0;
// Ищем завершающий нулевой символ
        while ((long) offset + length < buffer.size()
                && buffer.getByte(offset + length) != 0) {

            length++;
        }

        // Читаем только байты внутри выделенной памяти
        byte[] bytes = buffer.getByteArray(offset, length);

        // Преобразуем байты в строку Java
        return new String(
                bytes,
                StandardCharsets.US_ASCII
        ).trim();
    }


    // ========================================
    // 7. ПОЛУЧЕНИЕ МОДЕЛИ НАКОПИТЕЛЯ
    // ========================================

    private String getDiskModel(Memory descriptor) {

        if (descriptor == null || descriptor.size() < 36){
            return "Неизвестная модель";
        }

        // Смещение строки производителя
        int vendorOffset = descriptor.getInt(12);

        // Смещение строки модели
        int productOffset = descriptor.getInt(16);

        // Получаем текстовые значения
        String vendor =
                readDescriptorString(descriptor, vendorOffset);

        String product =
                readDescriptorString(descriptor, productOffset);

        // Объединяем производителя и модель
        String model = (vendor + " " + product).trim();

        if (model.isEmpty()) {
            return "Неизвестная модель";
        }

        return model;
    }


    // ========================================
    // 8. ОПРЕДЕЛЕНИЕ ИНТЕРФЕЙСА ПОДКЛЮЧЕНИЯ
    // ========================================

    private String getBusType(Memory descriptor) {

        if (descriptor == null || descriptor.size() < 32){
            return "Неизвестный";
        }

        // Поле BusType начинается с 28-го байта
        int busType = descriptor.getInt(28);

        return switch (busType) {

            case 1 -> "SCSI";
            case 2 -> "ATAPI";
            case 3 -> "ATA";
            case 4 -> "IEEE 1394";
            case 5 -> "SSA";
            case 6 -> "Fibre Channel";
            case 7 -> "USB";
            case 8 -> "RAID";
            case 9 -> "iSCSI";
            case 10 -> "SAS";
            case 11 -> "SATA";
            case 12 -> "SD";
            case 13 -> "MMC";
            case 14 -> "Virtual";
            case 15 -> "File Backed Virtual";
            case 16 -> "Storage Spaces";
            case 17 -> "NVMe";
            case 18 -> "SCM";
            case 19 -> "UFS";

            default -> "Неизвестный";
        };
    }


    // ========================================
    // 9. ОПРЕДЕЛЕНИЕ ТИПА SSD ИЛИ HDD
    // ========================================

    private String getDiskType(Pointer handle) {

        try (Memory buffer = queryStorageProperty(
                handle,
                STORAGE_DEVICE_SEEK_PENALTY_PROPERTY
        )) {

            if (buffer == null || buffer.size() < 9) {
                return "Не определён";
            }

            // Признак задержки позиционирования
            boolean incursSeekPenalty = buffer.getByte(8) != 0;

            // Если присутствует задержка позиционирования,
            // устройство ведёт себя как HDD
            if (incursSeekPenalty) {
                return "HDD (предположительно)";
            }

            // Если задержки нет, устройство
            // ведёт себя как SSD
            return "SSD (предположительно)";
        }
    }


    // ========================================
    // 10. ПОЛУЧЕНИЕ ИНФОРМАЦИИ ОБ ОДНОМ ДИСКЕ
    // ========================================

    public PhysicalDiskInfo getDiskInfo(String devicePath) {

        // Открываем накопитель
        Pointer handle = openDisk(devicePath);

        try {

            // Получаем объём
            long sizeBytes = getDiskSize(handle);

            String model;
            String busType;

            // Получаем общие характеристики устройства
            try (Memory descriptor = queryStorageProperty(
                    handle,
                    STORAGE_DEVICE_PROPERTY
            )) {

                model = getDiskModel(descriptor);
                busType = getBusType(descriptor);
            }

            // Получаем предполагаемый тип накопителя
            String type = getDiskType(handle);

            // Создаём объект с информацией о диске
            return new PhysicalDiskInfo(
                    devicePath,
                    model,
                    type,
                    busType,
                    sizeBytes
            );

        } finally {

            // Закрываем накопитель
            Kernel32.INSTANCE.CloseHandle(handle);
        }
    }


    // ========================================
    // 11. ПОЛУЧЕНИЕ ИНФОРМАЦИИ ОБО ВСЕХ ДИСКАХ
    // ========================================

    public List<PhysicalDiskInfo> getAllPhysicalDisks() {

        // Список путей ко всем накопителям
        List<String> paths = getPhysicalDiskPaths();

        // Список объектов с характеристиками дисков
        List<PhysicalDiskInfo> disks = new ArrayList<>();

        // Перебираем все обнаруженные накопители
        for (String path : paths) {

            try {

                // Получаем характеристики накопителя
                PhysicalDiskInfo disk = getDiskInfo(path);

                // Добавляем объект в список
                disks.add(disk);

            } catch (IllegalStateException e) {

                // Если накопитель недоступен,
                // не прерываем работу всей программы
                System.err.println(e.getMessage());

                // Сохраняем информацию о наличии устройства
                disks.add(new PhysicalDiskInfo(
                        path,
                        "Недоступно",
                        "Не определён",
                        "Неизвестный",
                        -1
                ));
            }
        }

        return disks;
    }
}