package ru.itis.calculator.service.impl;

import ru.itis.calculator.exception.CalculatorException;
import ru.itis.calculator.model.Token;
import ru.itis.calculator.service.CalculatorEngine;
import ru.itis.calculator.service.ExpressionConverter;
import ru.itis.calculator.service.ExpressionEvaluator;
import ru.itis.calculator.service.OutputFormatter;
import ru.itis.calculator.service.Tokenizer;

import java.util.List;
import java.util.Scanner;

public class ConsoleCalculatorEngine implements CalculatorEngine {

    private final Tokenizer tokenizer;
    private final ExpressionConverter expressionConverter;
    private final ExpressionEvaluator expressionEvaluator;
    private final OutputFormatter outputFormatter;

    // Создает движок и принимает зависимости через конструктор.
    public ConsoleCalculatorEngine(
            Tokenizer tokenizer,
            ExpressionConverter expressionConverter,
            ExpressionEvaluator expressionEvaluator,
            OutputFormatter outputFormatter
    ) {
        this.tokenizer = tokenizer;
        this.expressionConverter = expressionConverter;
        this.expressionEvaluator = expressionEvaluator;
        this.outputFormatter = outputFormatter;
    }

    @Override
    // Выполняет один цикл работы калькулятора в консоли.
    public void run() {
        System.out.println("Введите математическое выражение:");
        Scanner scanner = new Scanner(System.in);

        if (!scanner.hasNextLine()) {
            System.out.println(outputFormatter.formatError("Ввод не получен."));
            return;
        }

        String expression = scanner.nextLine();

        try {
            List<Token> tokens = tokenizer.tokenize(expression);
            List<Token> rpnTokens = expressionConverter.convertToRpn(tokens);
            double result = expressionEvaluator.evaluateRpn(rpnTokens);
            System.out.println(outputFormatter.formatResult(result));
        } catch (CalculatorException exception) {
            System.out.println(outputFormatter.formatError(exception.getMessage()));
        }
    }
}
