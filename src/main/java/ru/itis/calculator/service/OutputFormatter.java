package ru.itis.calculator.service;

public interface OutputFormatter {

    // Форматирует успешный результат вычисления.
    String formatResult(double result);

    // Форматирует сообщение об ошибке для вывода в консоль.
    String formatError(String message);
}
