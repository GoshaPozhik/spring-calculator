package ru.itis.calculator.service;

import ru.itis.calculator.exception.CalculatorException;
import ru.itis.calculator.model.Token;

import java.util.List;

public interface ExpressionEvaluator {

    // Вычисляет результат для выражения в формате RPN.
    double evaluateRpn(List<Token> rpnTokens) throws CalculatorException;
}
