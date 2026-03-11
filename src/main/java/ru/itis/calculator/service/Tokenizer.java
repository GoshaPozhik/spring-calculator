package ru.itis.calculator.service;

import ru.itis.calculator.exception.CalculatorException;
import ru.itis.calculator.model.Token;

import java.util.List;

public interface Tokenizer {

    // Разбивает исходную строку выражения на токены.
    List<Token> tokenize(String expression) throws CalculatorException;
}
