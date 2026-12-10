package com.pcconfig.model;

public record ComparisonResult(
        //Название характеристики
        String parameter,
        //Значение 1-го компьютера
        String firstValue,
        //Значение 2-го компьютера
        String secondValue,
        //Совпадение характеристик
        boolean equal
) {

}
