package org.example.reflection.impl;

import org.example.reflection.interfaces.SomeInterface;

/**
 * Первая реализация интерфейса {@link SomeInterface}.
 *
 * <p>Используется для проверки, что Injector может создать объект класса,
 * указанного в properties-файле.</p>
 */
public class SomeImpl implements SomeInterface {

    /**
     * Возвращает строку {@code A}.
     *
     * @return строка {@code A}
     */
    @Override
    public String doSomething() {
        return "A";
    }
}