package com.pcconfig;


import com.pcconfig.nativeapi.Kernel32;
import com.sun.jna.Native;
import com.sun.jna.ptr.IntByReference;
import com.pcconfig.service.SystemInfoService;

public class Main {
    static void main() {
       SystemInfoService service = new SystemInfoService();

       String computerName = service.getComputerName();

        System.out.println("Имя компьютера: " + computerName);
    }
}
