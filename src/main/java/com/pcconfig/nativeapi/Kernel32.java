package com.pcconfig.nativeapi;
import com.sun.jna.Native;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.ptr.IntByReference;
import com.pcconfig.nativeapi.structures.SystemInfo;
import com.pcconfig.nativeapi.structures.MemoryStatusEx;

public interface Kernel32 extends StdCallLibrary{
    //Загружаем системную библиотеку Windows
    Kernel32 INSTANCE = Native.load("kernel32", Kernel32.class);
    //Получаю имя компьютера
    boolean GetComputerNameW(char[] buffer, IntByReference size);
    //Получаю системную информацию о компьютере
    void GetSystemInfo(SystemInfo systemInfo);
    //Получаю информацию об оперативной памяти
    boolean GlobalMemoryStatusEx(MemoryStatusEx memoryStatus);
}


