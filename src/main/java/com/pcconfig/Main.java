package com.pcconfig;


public class Main {
    static void main() {
        System.out.println("================================");
        System.out.println("       PC CONFIGURATION");
        System.out.println("================================");

        System.out.println("Программа успешно запущена!");
        System.out.println("Версия Java: " + System.getProperty("java.version"));
        System.out.println("Имя компьютера: " + System.getenv("COMPUTERNAME"));
    }
}
