package com.pcconfig;


import com.pcconfig.nativeapi.Kernel32;
import com.sun.jna.Native;
import com.sun.jna.ptr.IntByReference;

public class Main {
    static void main() {
        char[] buffer = new char[256];

        IntByReference size = new IntByReference(buffer.length);

        boolean success = Kernel32.INSTANCE.GetComputerNameW(buffer, size);

        if(success){
            String computerName = Native.toString(buffer);
            System.out.println("Имя компьютера: " + computerName);
        }else {
            System.out.println("Ошибка получения имени компьютера");
        }
    }
}
