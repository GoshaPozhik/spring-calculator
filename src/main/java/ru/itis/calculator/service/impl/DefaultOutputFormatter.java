package ru.itis.calculator.service.impl;

import ru.itis.calculator.service.OutputFormatter;

import java.math.BigDecimal;

public class DefaultOutputFormatter implements OutputFormatter {

    @Override
    // Приводит число к читаемому виду без лишних нулей.
    public String formatResult(double result) {
        BigDecimal formattedResult = BigDecimal.valueOf(result).stripTrailingZeros();
        return "Результат: " + formattedResult.toPlainString();
    }

    @Override
    // Добавляет единый префикс для ошибок калькулятора.
    public String formatError(String message) {
        return "Ошибка: " + message;
    }
}
