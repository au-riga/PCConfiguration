package com.pcconfig.util;

public class MemoryUtils {

    // Количество байт в одном гибибайте (ГиБ).
    private static final long BYTES_IN_GIB = 1024L * 1024 * 1024;

    // Метод для перевода байтов в гибибайты.
    public static double bytesToGiB(long bytes) {

        return (double) bytes / BYTES_IN_GIB;
    }
}