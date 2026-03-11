package ru.itis.calculator;

import org.springframework.context.support.ClassPathXmlApplicationContext;
import ru.itis.calculator.service.CalculatorEngine;

public class XmlAppRunner {

    // Запускает приложение с XML-конфигурацией Spring.
    public static void main(String[] args) {
        try (ClassPathXmlApplicationContext context = new ClassPathXmlApplicationContext("applicationContext.xml")) {
            CalculatorEngine calculatorEngine = context.getBean("calculatorEngine", CalculatorEngine.class);
            calculatorEngine.run();
        }
    }
}
