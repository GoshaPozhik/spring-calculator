package ru.itis.calculator.service.impl;

import ru.itis.calculator.exception.CalculatorException;
import ru.itis.calculator.model.Token;
import ru.itis.calculator.service.ExpressionEvaluator;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class RpnEvaluator implements ExpressionEvaluator {

    @Override
    // Вычисляет выражение в обратной польской нотации через стек.
    public double evaluateRpn(List<Token> rpnTokens) throws CalculatorException {
        if (rpnTokens == null || rpnTokens.isEmpty()) {
            throw new CalculatorException("Невозможно вычислить пустое выражение.");
        }

        Deque<Double> numberStack = new ArrayDeque<>();

        for (Token token : rpnTokens) {
            if (token.getType() == Token.Type.NUMBER) {
                // В RPN числа просто кладем в стек.
                numberStack.push(parseNumber(token.getValue()));
                continue;
            }

            if (token.getType() == Token.Type.OPERATOR) {
                // Оператор схлопывает два верхних операнда в один результат.
                applyOperator(numberStack, token.getValue());
                continue;
            }

            throw new CalculatorException("RPN содержит недопустимый токен.");
        }

        if (numberStack.size() != 1) {
            throw new CalculatorException("Ошибка вычисления: некорректное выражение.");
        }

        return numberStack.pop();
    }

    // Парсит строковое число из токена в double.
    private double parseNumber(String numberLiteral) throws CalculatorException {
        try {
            return Double.parseDouble(numberLiteral);
        } catch (NumberFormatException exception) {
            throw new CalculatorException("Некорректное число в выражении: " + numberLiteral);
        }
    }

    // Применяет оператор к двум верхним значениям стека.
    private void applyOperator(Deque<Double> numberStack, String operator) throws CalculatorException {
        if (numberStack.size() < 2) {
            throw new CalculatorException("Недостаточно операндов для оператора \"" + operator + "\".");
        }

        double rightOperand = numberStack.pop();
        double leftOperand = numberStack.pop();
        // Важно: порядок операндов фиксированный (left op right).

        double result = switch (operator) {
            case "+" -> leftOperand + rightOperand;
            case "-" -> leftOperand - rightOperand;
            case "*" -> leftOperand * rightOperand;
            case "/" -> {
                // Проверяем делитель, чтобы вернуть понятную бизнес-ошибку.
                if (Math.abs(rightOperand) < 1e-12) {
                    throw new CalculatorException("Деление на ноль запрещено.");
                }
                yield leftOperand / rightOperand;
            }
            default -> throw new CalculatorException("Неизвестный оператор: " + operator);
        };

        numberStack.push(result);
    }
}
