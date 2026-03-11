package ru.itis.calculator;

import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import ru.itis.calculator.config.AppConfig;
import ru.itis.calculator.service.CalculatorEngine;

public class AnnotationAppRunner {

    // Запускает приложение с Java-конфигурацией Spring.
    public static void main(String[] args) {
        try (AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext(AppConfig.class)) {
            CalculatorEngine calculatorEngine = context.getBean(CalculatorEngine.class);
            calculatorEngine.run();
        }
    }
}
