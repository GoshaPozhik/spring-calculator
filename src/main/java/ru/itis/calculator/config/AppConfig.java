package ru.itis.calculator.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.itis.calculator.service.CalculatorEngine;
import ru.itis.calculator.service.ExpressionConverter;
import ru.itis.calculator.service.ExpressionEvaluator;
import ru.itis.calculator.service.OutputFormatter;
import ru.itis.calculator.service.Tokenizer;
import ru.itis.calculator.service.impl.ConsoleCalculatorEngine;
import ru.itis.calculator.service.impl.DefaultOutputFormatter;
import ru.itis.calculator.service.impl.DefaultTokenizer;
import ru.itis.calculator.service.impl.RpnConverter;
import ru.itis.calculator.service.impl.RpnEvaluator;

@Configuration
public class AppConfig {

    @Bean
    // Регистрирует бин токенизатора выражения.
    public Tokenizer tokenizer() {
        return new DefaultTokenizer();
    }

    @Bean
    // Регистрирует бин конвертера в обратную польскую нотацию.
    public ExpressionConverter expressionConverter() {
        return new RpnConverter();
    }

    @Bean
    // Регистрирует бин вычислителя RPN-выражения.
    public ExpressionEvaluator expressionEvaluator() {
        return new RpnEvaluator();
    }

    @Bean
    // Регистрирует бин форматтера вывода.
    public OutputFormatter outputFormatter() {
        return new DefaultOutputFormatter();
    }

    @Bean
    // Собирает основной движок калькулятора из зависимостей.
    public CalculatorEngine calculatorEngine(
            Tokenizer tokenizer,
            ExpressionConverter expressionConverter,
            ExpressionEvaluator expressionEvaluator,
            OutputFormatter outputFormatter
    ) {
        return new ConsoleCalculatorEngine(tokenizer, expressionConverter, expressionEvaluator, outputFormatter);
    }
}
