package ru.itis.calculator.exception;

public class CalculatorException extends Exception {

    // Создает контролируемую ошибку калькулятора с понятным сообщением.
    public CalculatorException(String message) {
        super(message);
    }
}
