package com.pcconfig.service;

import com.pcconfig.nativeapi.Advapi32;
import com.sun.jna.Memory;
import com.sun.jna.WString;
import com.sun.jna.ptr.IntByReference;

public class OsInfoService {

    // Путь к информации о Windows в реестре
    private static final String OS_REGISTRY_PATH =
            "SOFTWARE\\Microsoft\\Windows NT\\CurrentVersion";

    // Вспомогательный метод для чтения строки из реестра
    private String readRegistryString(String valueName) {

        try (Memory buffer = new Memory(1024)) {

            buffer.clear();

            IntByReference size =
                    new IntByReference((int) buffer.size());

            // Читаем указанное значение из реестра
            int result = Advapi32.INSTANCE.RegGetValueW(
                    Advapi32.HKEY_LOCAL_MACHINE,
                    new WString(OS_REGISTRY_PATH),
                    new WString(valueName),
                    Advapi32.RRF_RT_REG_SZ,
                    null,
                    buffer,
                    size
            );

            // Проверяем результат выполнения функции
            if (result != 0) {
                throw new IllegalStateException(
                        "Ошибка чтения реестра: " + result
                );
            }

            // Возвращаем полученную строку
            return buffer.getWideString(0).trim();
        }
    }

    // Получаем название операционной системы
    public String getOsName() {

        String name = readRegistryString("ProductName");

        int build = Integer.parseInt(getOsBuild());

        // Исправляем название для Windows 11
        if (build >= 22000 && name.startsWith("Windows 10")) {
            name = name.replace("Windows 10", "Windows 11");
        }

        return name;
    }

    // Получаем версию Windows
    public String getOsVersion() {
        return readRegistryString("DisplayVersion");
    }

    // Получаем номер сборки Windows
    public String getOsBuild() {
        return readRegistryString("CurrentBuildNumber");
    }
}