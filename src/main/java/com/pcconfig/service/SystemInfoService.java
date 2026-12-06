package com.pcconfig.service;

import com.pcconfig.nativeapi.Kernel32;
import com.sun.jna.Native;
import com.sun.jna.ptr.IntByReference;
import com.pcconfig.nativeapi.structures.SystemInfo;

public class SystemInfoService {

    public String getComputerName(){
        char[] buffer = new char[256];

        IntByReference size = new IntByReference(buffer.length);

        boolean success = Kernel32.INSTANCE.GetComputerNameW(buffer, size);

        if (success){
            return Native.toString(buffer);
        }

        throw new IllegalStateException("Не удалось получить имя компьютера");
    }

    public int getProcessorCount(){
        SystemInfo systemInfo = new SystemInfo();

        Kernel32.INSTANCE.GetSystemInfo(systemInfo);

        return systemInfo.dwNumberOfProcessors;
    }
}
