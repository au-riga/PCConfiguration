package com.pcconfig.service;

import com.pcconfig.nativeapi.Advapi32;
import com.pcconfig.nativeapi.Kernel32;

import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.WString;
import com.sun.jna.ptr.IntByReference;

public class ProcessorInfoService {

    // Путь к информации о процессоре в реестре
    private static final String CPU_REGISTRY_PATH =
            "HARDWARE\\DESCRIPTION\\System\\CentralProcessor\\0";

    // Запрашиваем информацию о физических ядрах
    private static final int RELATION_PROCESSOR_CORE = 0;

    // Код ошибки: недостаточный размер буфера
    private static final int ERROR_INSUFFICIENT_BUFFER = 122;


    // Получаем модель процессора
    public String getProcessorName() {

        try (Memory buffer = new Memory(1024)) {

            buffer.clear();

            IntByReference size =
                    new IntByReference((int) buffer.size());

            int result = Advapi32.INSTANCE.RegGetValueW(
                    Advapi32.HKEY_LOCAL_MACHINE,
                    new WString(CPU_REGISTRY_PATH),
                    new WString("ProcessorNameString"),
                    Advapi32.RRF_RT_REG_SZ,
                    null,
                    buffer,
                    size
            );

            if (result != 0) {
                throw new IllegalStateException(
                        "Ошибка получения модели процессора: " + result
                );
            }

            return buffer.getWideString(0).trim();
        }
    }


    // Получаем частоту процессора в МГц из реестра
    public int getProcessorFrequency() {

        try (Memory buffer = new Memory(4)) {

            IntByReference size = new IntByReference(4);

            int result = Advapi32.INSTANCE.RegGetValueW(
                    Advapi32.HKEY_LOCAL_MACHINE,
                    new WString(CPU_REGISTRY_PATH),
                    new WString("~MHz"),
                    Advapi32.RRF_RT_REG_DWORD,
                    null,
                    buffer,
                    size
            );

            if (result != 0) {
                throw new IllegalStateException(
                        "Ошибка получения частоты процессора: " + result
                );
            }

            return buffer.getInt(0);
        }
    }


    // Получаем количество физических ядер
    public int getPhysicalCoreCount() {

        IntByReference size = new IntByReference();

        // Первый вызов: узнаём необходимый размер буфера
        boolean firstResult =
                Kernel32.INSTANCE.GetLogicalProcessorInformationEx(
                        RELATION_PROCESSOR_CORE,
                        null,
                        size
                );

        if (!firstResult &&
                Native.getLastError() != ERROR_INSUFFICIENT_BUFFER) {

            throw new IllegalStateException(
                    "Ошибка определения размера буфера"
            );
        }

        int bufferSize = size.getValue();

        if (bufferSize <= 0) {
            throw new IllegalStateException(
                    "Некорректный размер буфера"
            );
        }

        try (Memory buffer = new Memory(bufferSize)) {

            // Второй вызов: получаем информацию о ядрах
            boolean success =
                    Kernel32.INSTANCE.GetLogicalProcessorInformationEx(
                            RELATION_PROCESSOR_CORE,
                            buffer,
                            size
                    );

            if (!success) {
                throw new IllegalStateException(
                        "Ошибка получения физических ядер: "
                                + Native.getLastError()
                );
            }

            int count = 0;
            int offset = 0;
            int returnedSize = size.getValue();

            // Перебираем полученные структуры
            while (offset < returnedSize) {
                if (returnedSize - offset < 8) {
                    throw new IllegalStateException(
                            "Неполная структура процессора"
                    );
                }

                // Читаем размер очередной структуры
                int structureSize = buffer.getInt(offset + 4);

                // Проверяем корректность размера
                if (structureSize < 8 ||
                        structureSize > returnedSize - offset) {

                    throw new IllegalStateException(
                            "Некорректная структура процессора"
                    );
                }

                // Увеличиваем количество ядер
                count++;

                // Переходим к следующей структуре
                offset += structureSize;
            }

            return count;
        }
    }
}