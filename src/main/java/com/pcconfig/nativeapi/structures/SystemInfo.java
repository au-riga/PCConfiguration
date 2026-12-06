package com.pcconfig.nativeapi.structures;


import com.sun.jna.Pointer;
import com.sun.jna.Structure;

@Structure.FieldOrder({
        "wProcessorArchitecture",
        "wReserved",
        "dwPageSize",
        "lpMinimumApplicationAddress",
        "lpMaximumApplicationAddress",
        "dwActiveProcessorMask",
        "dwNumberOfProcessors",
        "dwProcessorType",
        "dwAllocationGranularity",
        "wProcessorLevel",
        "wProcessorRevision"
})

// Класс для хранения системной информации о компьютере.
public class SystemInfo extends Structure {

    // Архитектура процессора.
    public short wProcessorArchitecture;

    // Зарезервированное системное поле.
    public short wReserved;

    // Размер страницы памяти в байтах.
    public int dwPageSize;

    // Минимальный адрес виртуальной памяти,

    public Pointer lpMinimumApplicationAddress;

    // Максимальный адрес виртуальной памяти,
    public Pointer lpMaximumApplicationAddress;

    // Битовая маска активных логических процессоров.
    public Pointer dwActiveProcessorMask;

    // Количество логических процессоров
    public int dwNumberOfProcessors;

    // Тип процессора.
    public int dwProcessorType;

    // Гранулярность выделения виртуальной памяти.
    public int dwAllocationGranularity;

    // Уровень процессора.
    public short wProcessorLevel;

    // Ревизия процессора.
    public short wProcessorRevision;
}