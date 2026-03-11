package ru.itis.calculator.service;

import ru.itis.calculator.exception.CalculatorException;
import ru.itis.calculator.model.Token;

import java.util.List;

public interface ExpressionConverter {

    // Преобразует список токенов из инфиксной формы в RPN.
    List<Token> convertToRpn(List<Token> tokens) throws CalculatorException;
}
