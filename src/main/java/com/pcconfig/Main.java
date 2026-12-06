package com.pcconfig;

import com.pcconfig.service.SystemInfoService;

public class Main {
    static void main() {
       SystemInfoService service = new SystemInfoService();

       String computerName = service.getComputerName();

       int processorCount = service.getProcessorCount();

        System.out.println("Имя компьютера: " + computerName);
        System.out.println("Количество логических процессоров: " + processorCount);
    }
}
