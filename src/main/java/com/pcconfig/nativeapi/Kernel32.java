package com.pcconfig.nativeapi;
import com.sun.jna.Native;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.ptr.IntByReference;
import com.pcconfig.nativeapi.structures.SystemInfo;

public interface Kernel32 extends StdCallLibrary{
    //Загружаем системную библиотеку Windows
    Kernel32 INSTANCE = Native.load("kernel32", Kernel32.class);
    //Получаю имя компьютера
    boolean GetComputerNameW(char[] buffer, IntByReference size);
    //Получаю системную информацию о компьютере
    void GetSystemInfo(SystemInfo systemInfo);
}


