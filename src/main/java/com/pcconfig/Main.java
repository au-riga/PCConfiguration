package com.pcconfig;

import com.pcconfig.nativeapi.structures.MemoryStatusEx;
import com.pcconfig.service.SystemInfoService;
import com.pcconfig.util.MemoryUtils;

public class Main {
    static void main() {
       SystemInfoService service = new SystemInfoService();

       String computerName = service.getComputerName();

       int processorCount = service.getProcessorCount();

       MemoryStatusEx memory = service.getMemoryStatus();
       double totalMemory = MemoryUtils.bytesToGiB(memory.ullTotalPhys);
       double availableMemory = MemoryUtils.bytesToGiB(memory.ullAvailPhys);

        System.out.println("Имя компьютера: " + computerName);
        System.out.println("Количество логических процессоров: " + processorCount);
        System.out.printf("Всего ОЗУ: %.2f ГиБ%n", totalMemory);
        System.out.printf("Доступно ОЗУ: %.2f ГиБ%n", availableMemory);
        System.out.println("Использование ОЗУ: " + memory.dwMemoryLoad + " %");
    }
}
