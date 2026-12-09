package com.pcconfig.nativeapi;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;

public interface Advapi32 extends StdCallLibrary {

    // Загружаем системную библиотеку advapi32.dll
    Advapi32 INSTANCE = Native.load("advapi32", Advapi32.class);

    // Главный раздел системного реестра
    Pointer HKEY_LOCAL_MACHINE = Pointer.createConstant(
            Native.POINTER_SIZE == 8 ? (long) 0x80000002 : 0x80000002L
    );

    // Тип данных реестра: строка
    int RRF_RT_REG_SZ = 0x00000002;

    // Тип данных реестра: 32-битное число
    int RRF_RT_REG_DWORD = 0x00000010;

    // Читаем значение из реестра Windows
    int RegGetValueW(
            Pointer hkey,
            WString subKey,
            WString value,
            int flags,
            IntByReference type,
            Pointer data,
            IntByReference dataSize
    );
}