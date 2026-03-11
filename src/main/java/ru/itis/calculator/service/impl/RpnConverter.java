package ru.itis.calculator.service.impl;

import ru.itis.calculator.exception.CalculatorException;
import ru.itis.calculator.model.Token;
import ru.itis.calculator.service.ExpressionConverter;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class RpnConverter implements ExpressionConverter {

    @Override
    // Конвертирует инфиксную запись в RPN алгоритмом shunting-yard.
    public List<Token> convertToRpn(List<Token> tokens) throws CalculatorException {
        if (tokens == null || tokens.isEmpty()) {
            throw new CalculatorException("Выражение не должно быть пустым.");
        }

        List<Token> outputTokens = new ArrayList<>();
        Deque<Token> operatorStack = new ArrayDeque<>();
        // Флаг нужен, чтобы ловить "4 5" или "4 + * 2" на лету.
        boolean expectedOperand = true;

        for (Token token : tokens) {
            switch (token.getType()) {
                case NUMBER -> {
                    if (!expectedOperand) {
                        throw new CalculatorException("Отсутствует оператор между числами.");
                    }
                    outputTokens.add(token);
                    // После числа должен идти оператор или ")".
                    expectedOperand = false;
                }
                case LEFT_PARENTHESIS -> {
                    if (!expectedOperand) {
                        throw new CalculatorException("Отсутствует оператор перед \"(\".");
                    }
                    operatorStack.push(token);
                    // После "(" снова ждем операнд.
                }
                case RIGHT_PARENTHESIS -> {
                    if (expectedOperand) {
                        throw new CalculatorException("Некорректное содержимое скобок.");
                    }
                    popUntilLeftParenthesis(operatorStack, outputTokens);
                    // После ")" допускаем только оператор/еще одну ")".
                    expectedOperand = false;
                }
                case OPERATOR -> {
                    if (expectedOperand) {
                        throw new CalculatorException("Оператор \"" + token.getValue() + "\" стоит в неверной позиции.");
                    }

                    // Реализация алгоритма сортировочной станции (Shunting-yard).
                    while (!operatorStack.isEmpty()
                            && operatorStack.peek().getType() == Token.Type.OPERATOR
                            && precedence(operatorStack.peek()) >= precedence(token)) {
                        outputTokens.add(operatorStack.pop());
                    }

                    operatorStack.push(token);
                    // После оператора обязательно нужен операнд.
                    expectedOperand = true;
                }
                default -> throw new CalculatorException("Неизвестный тип токена.");
            }
        }

        if (expectedOperand) {
            throw new CalculatorException("Выражение не может заканчиваться оператором.");
        }

        while (!operatorStack.isEmpty()) {
            Token token = operatorStack.pop();
            if (token.getType() == Token.Type.LEFT_PARENTHESIS || token.getType() == Token.Type.RIGHT_PARENTHESIS) {
                throw new CalculatorException("Несовпадающие скобки в выражении.");
            }
            outputTokens.add(token);
        }

        return outputTokens;
    }

    // Сбрасывает операторы в выход до ближайшей открывающей скобки.
    private void popUntilLeftParenthesis(Deque<Token> operatorStack, List<Token> outputTokens) throws CalculatorException {
        // Сбрасываем все операции внутри текущей пары скобок.
        while (!operatorStack.isEmpty() && operatorStack.peek().getType() != Token.Type.LEFT_PARENTHESIS) {
            outputTokens.add(operatorStack.pop());
        }

        if (operatorStack.isEmpty() || operatorStack.peek().getType() != Token.Type.LEFT_PARENTHESIS) {
            throw new CalculatorException("Несовпадающие скобки в выражении.");
        }

        operatorStack.pop();
    }

    // Возвращает приоритет оператора для корректного порядка вычислений.
    private int precedence(Token token) {
        String operator = token.getValue();
        return switch (operator) {
            case "*", "/" -> 2;
            case "+", "-" -> 1;
            default -> 0;
        };
    }
}
