package ru.itis.calculator.service.impl;

import ru.itis.calculator.exception.CalculatorException;
import ru.itis.calculator.model.Token;
import ru.itis.calculator.service.Tokenizer;

import java.util.ArrayList;
import java.util.List;

public class DefaultTokenizer implements Tokenizer {

    @Override
    // Превращает строку выражения в последовательность токенов.
    public List<Token> tokenize(String expression) throws CalculatorException {
        if (expression == null || expression.isBlank()) {
            throw new CalculatorException("Выражение не должно быть пустым.");
        }

        List<Token> tokens = new ArrayList<>();
        int index = 0;

        while (index < expression.length()) {
            char currentCharacter = expression.charAt(index);

            if (Character.isWhitespace(currentCharacter)) {
                index++;
                continue;
            }

            if (isUnarySign(currentCharacter, tokens)) {
                // Унарный знак: начало выражения или сразу после оператора/скобки.
                int nextSignificantIndex = skipWhitespaces(expression, index + 1);
                if (nextSignificantIndex >= expression.length()) {
                    throw new CalculatorException("Унарный оператор не содержит операнд.");
                }

                char nextCharacter = expression.charAt(nextSignificantIndex);
                if (Character.isDigit(nextCharacter) || nextCharacter == '.') {
                    // Склеиваем знак с числом в единый NUMBER-токен.
                    NumberParseResult numberParseResult = parseNumber(expression, nextSignificantIndex);
                    String signedNumber = currentCharacter + numberParseResult.numberLiteral();
                    validateNumber(signedNumber);
                    tokens.add(new Token(Token.Type.NUMBER, signedNumber));
                    index = numberParseResult.nextIndex();
                    continue;
                }

                // Выражение вида "-(2+3)" преобразуем к "0 - (2+3)".
                if (currentCharacter == '-' && nextCharacter == '(') {
                    tokens.add(new Token(Token.Type.NUMBER, "0"));
                    tokens.add(new Token(Token.Type.OPERATOR, "-"));
                    index++;
                    continue;
                }

                if (currentCharacter == '+' && nextCharacter == '(') {
                    index++;
                    continue;
                }

                throw new CalculatorException("Некорректное использование унарного оператора.");
            }

            if (Character.isDigit(currentCharacter) || currentCharacter == '.') {
                // Обычный парс числа без знака.
                NumberParseResult numberParseResult = parseNumber(expression, index);
                validateNumber(numberParseResult.numberLiteral());
                tokens.add(new Token(Token.Type.NUMBER, numberParseResult.numberLiteral()));
                index = numberParseResult.nextIndex();
                continue;
            }

            if (isOperator(currentCharacter)) {
                tokens.add(new Token(Token.Type.OPERATOR, String.valueOf(currentCharacter)));
                index++;
                continue;
            }

            if (currentCharacter == '(') {
                tokens.add(new Token(Token.Type.LEFT_PARENTHESIS, "("));
                index++;
                continue;
            }

            if (currentCharacter == ')') {
                tokens.add(new Token(Token.Type.RIGHT_PARENTHESIS, ")"));
                index++;
                continue;
            }

            throw new CalculatorException("Недопустимый символ: " + currentCharacter);
        }

        return tokens;
    }

    // Проверяет, является ли плюс/минус унарным знаком в текущем контексте.
    private boolean isUnarySign(char currentCharacter, List<Token> tokens) {
        if (currentCharacter != '+' && currentCharacter != '-') {
            return false;
        }
        if (tokens.isEmpty()) {
            return true;
        }
        // После оператора или "(" плюс/минус трактуем как унарный.
        Token.Type previousType = tokens.get(tokens.size() - 1).getType();
        return previousType == Token.Type.OPERATOR || previousType == Token.Type.LEFT_PARENTHESIS;
    }

    // Проверяет, относится ли символ к базовым арифметическим операторам.
    private boolean isOperator(char currentCharacter) {
        return currentCharacter == '+' || currentCharacter == '-' ||
                currentCharacter == '*' || currentCharacter == '/';
    }

    // Пропускает пробелы и возвращает индекс первого значимого символа.
    private int skipWhitespaces(String expression, int index) {
        int currentIndex = index;
        while (currentIndex < expression.length() && Character.isWhitespace(expression.charAt(currentIndex))) {
            currentIndex++;
        }
        return currentIndex;
    }

    // Считывает число (целое или десятичное) начиная с заданной позиции.
    private NumberParseResult parseNumber(String expression, int startIndex) throws CalculatorException {
        int index = startIndex;
        boolean hasDigit = false;
        boolean hasDot = false;

        while (index < expression.length()) {
            char currentCharacter = expression.charAt(index);
            if (Character.isDigit(currentCharacter)) {
                hasDigit = true;
                index++;
                continue;
            }
            if (currentCharacter == '.') {
                if (hasDot) {
                    throw new CalculatorException("В числе обнаружено более одной десятичной точки.");
                }
                // Разрешаем только одну точку на число.
                hasDot = true;
                index++;
                continue;
            }
            break;
        }

        if (!hasDigit) {
            throw new CalculatorException("Ожидалось число.");
        }

        String numberLiteral = expression.substring(startIndex, index);
        return new NumberParseResult(numberLiteral, index);
    }

    // Валидирует строковое представление числа через стандартный парсер.
    private void validateNumber(String numberLiteral) throws CalculatorException {
        try {
            Double.parseDouble(numberLiteral);
        } catch (NumberFormatException exception) {
            throw new CalculatorException("Некорректный формат числа: " + numberLiteral);
        }
    }

    private record NumberParseResult(String numberLiteral, int nextIndex) {
    }
}
