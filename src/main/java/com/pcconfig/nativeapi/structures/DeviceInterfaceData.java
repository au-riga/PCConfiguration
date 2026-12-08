package com.pcconfig.nativeapi.structures;

import com.sun.jna.Pointer;
import com.sun.jna.Structure;

// Определяем порядок полей в нативной памяти
@Structure.FieldOrder({
        "cbSize",
        "InterfaceClassGuid",
        "Flags",
        "Reserved"
})
public class DeviceInterfaceData extends Structure {

    // Размер структуры в байтах
    public int cbSize;

    // GUID класса интерфейсов устройства
    public Guid InterfaceClassGuid = new Guid();

    // Флаги, описывающие состояние интерфейса
    public int Flags;

    // Зарезервированное системное поле
    public Pointer Reserved;

    // Конструктор структуры
    public DeviceInterfaceData() {
        cbSize = size();
    }
}