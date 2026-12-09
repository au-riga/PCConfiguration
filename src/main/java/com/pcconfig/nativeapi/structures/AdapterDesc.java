package com.pcconfig.nativeapi.structures;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.Structure;

@Structure.FieldOrder({
        "Description",
        "VendorId",
        "DeviceId",
        "SubSysId",
        "Revision",
        "DedicatedVideoMemory",
        "DedicatedSystemMemory",
        "SharedSystemMemory",
        "AdapterLuidLow",
        "AdapterLuidHigh",
        "Flags"
})
public class AdapterDesc extends Structure {

    // Название видеокарты
    public char[] Description = new char[128];

    // Идентификатор производителя
    public int VendorId;

    // Идентификатор устройства
    public int DeviceId;

    // Идентификатор подсистемы
    public int SubSysId;

    // Ревизия устройства
    public int Revision;

    // Выделенная видеопамять
    public Pointer DedicatedVideoMemory;

    // Выделенная системная память
    public Pointer DedicatedSystemMemory;

    // Общая системная память, доступная видеокарте
    public Pointer SharedSystemMemory;

    // Уникальный локальный идентификатор адаптера
    public int AdapterLuidLow;
    public int AdapterLuidHigh;

    // Флаги графического адаптера
    public int Flags;

    // Получаем название видеокарты
    public String getName() {
        return Native.toString(Description).trim();
    }

    // Получаем объём видеопамяти в байтах
    public long getVideoMemory() {

        if (DedicatedVideoMemory == null) {
            return 0;
        }

        long value = Pointer.nativeValue(DedicatedVideoMemory);

        if (Native.POINTER_SIZE == 4) {
            return value & 0xFFFFFFFFL;
        }

        return value;
    }
}