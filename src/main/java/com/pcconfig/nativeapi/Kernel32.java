package com.pcconfig.nativeapi;

import com.pcconfig.nativeapi.structures.MemoryStatusEx;
import com.pcconfig.nativeapi.structures.SystemInfo;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.LongByReference;
import com.sun.jna.win32.StdCallLibrary;

public interface Kernel32 extends StdCallLibrary {

    // Загружаем системную библиотеку Windows
    Kernel32 INSTANCE = Native.load("kernel32", Kernel32.class);

    // Получаем имя компьютера
    boolean GetComputerNameW(
            char[] buffer,
            IntByReference size
    );

    // Получаем системную информацию
    void GetSystemInfo(SystemInfo systemInfo);

    // Получаем информацию об оперативной памяти
    boolean GlobalMemoryStatusEx(MemoryStatusEx memoryStatus);

    // Получаем битовую маску логических дисков
    int GetLogicalDrives();

    // Получаем объём логического диска
    boolean GetDiskFreeSpaceExW(
            WString directoryName,
            LongByReference freeBytesAvailable,
            LongByReference totalBytes,
            LongByReference totalFreeBytes
    );

    // Открываем физическое устройство
    Pointer CreateFileW(
            WString fileName,
            int desiredAccess,
            int shareMode,
            Pointer securityAttributes,
            int creationDisposition,
            int flagsAndAttributes,
            Pointer templateFile
    );

    // Закрываем дескриптор устройства
    boolean CloseHandle(Pointer handle);

    // Получаем код последней ошибки Windows
    int GetLastError();

    // Отправляем запрос драйверу устройства
    boolean DeviceIoControl(
            Pointer device,
            int controlCode,
            Pointer inBuffer,
            int inBufferSize,
            Pointer outBuffer,
            int outBufferSize,
            IntByReference bytesReturned,
            Pointer overlapped
    );

    //Получаем информацию о физических ядрах процессора
    boolean GetLogicalProcessorInformationEx(
            int relationshipType,
            Pointer buffer,
            IntByReference returnedLength
    );
}