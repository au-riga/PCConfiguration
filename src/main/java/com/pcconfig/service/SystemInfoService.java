package com.pcconfig.service;

import com.pcconfig.nativeapi.Kernel32;
import com.sun.jna.Native;
import com.sun.jna.ptr.IntByReference;
import com.pcconfig.nativeapi.structures.SystemInfo;
import com.pcconfig.nativeapi.structures.MemoryStatusEx;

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

    public MemoryStatusEx getMemoryStatus(){
        MemoryStatusEx memoryStatus = new MemoryStatusEx();

        boolean success = Kernel32.INSTANCE.GlobalMemoryStatusEx(memoryStatus);

        if(success){
            return memoryStatus;
        }

        throw new IllegalStateException("Не удалось получить информацию об оперативной памяти");
    }
}
