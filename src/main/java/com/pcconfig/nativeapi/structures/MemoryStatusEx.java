package com.pcconfig.nativeapi.structures;

import com.sun.jna.Structure;

// Определяем порядок расположения полей
// в нативной памяти.
@Structure.FieldOrder({
        "dwLength",
        "dwMemoryLoad",
        "ullTotalPhys",
        "ullAvailPhys",
        "ullTotalPageFile",
        "ullAvailPageFile",
        "ullTotalVirtual",
        "ullAvailVirtual",
        "ullAvailExtendedVirtual"
})
public class MemoryStatusEx extends Structure {

    // Размер структуры в байтах.
    public int dwLength;

    // Процент использования оперативной памяти (0-100).
    public int dwMemoryLoad;

    // Общий объём физической памяти в байтах.
    public long ullTotalPhys;

    // Доступный объём физической памяти в байтах.
    public long ullAvailPhys;

    // Текущий предел выделения подтверждённой памяти.
    public long ullTotalPageFile;

    // Объём памяти, который процесс ещё может выделить
    // с подтверждением (commit).
    public long ullAvailPageFile;

    // Размер виртуального адресного пространства процесса.
    public long ullTotalVirtual;

    // Доступный объём виртуального адресного пространства.
    public long ullAvailVirtual;

    // Зарезервированное поле. Всегда равно нулю.
    public long ullAvailExtendedVirtual;

    // Конструктор класса.
    public MemoryStatusEx() {
        dwLength = size();
    }
}