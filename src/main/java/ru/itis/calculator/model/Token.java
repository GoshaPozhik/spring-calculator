package ru.itis.calculator.model;

import java.util.Objects;

public final class Token {

    public enum Type {
        NUMBER,
        OPERATOR,
        LEFT_PARENTHESIS,
        RIGHT_PARENTHESIS
    }

    private final Type type;
    private final String value;

    // Создает токен заданного типа и значения.
    public Token(Type type, String value) {
        this.type = Objects.requireNonNull(type, "Тип токена не должен быть null");
        this.value = Objects.requireNonNull(value, "Значение токена не должно быть null");
    }

    // Возвращает тип токена.
    public Type getType() {
        return type;
    }

    // Возвращает текстовое значение токена.
    public String getValue() {
        return value;
    }
}
