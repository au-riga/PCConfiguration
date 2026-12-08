package com.pcconfig.nativeapi.structures;

import com.sun.jna.Structure;

@Structure.FieldOrder({
        "Data1",
        "Data2",
        "Data3",
        "Data4"
})
public class Guid extends Structure {

    // Первая часть идентификатора (4 байта)
    public int Data1;

    // Вторая часть идентификатора (2 байта)
    public short Data2;

    // Третья часть идентификатора (2 байта)
    public short Data3;

    // Последняя часть идентификатора (8 байт)
    public byte[] Data4 = new byte[8];

    // Создаём GUID класса интерфейсов дисковых устройств
    public static Guid diskInterfaceGuid() {

        Guid guid = new Guid();

        guid.Data1 = 0x53F56307;
        guid.Data2 = (short) 0xB6BF;
        guid.Data3 = (short) 0x11D0;

        guid.Data4 = new byte[] {
                (byte) 0x94,
                (byte) 0xF2,
                (byte) 0x00,
                (byte) 0xA0,
                (byte) 0xC9,
                (byte) 0x1E,
                (byte) 0xFB,
                (byte) 0x8B
        };

        return guid;
    }
}