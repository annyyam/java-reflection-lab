package org.example.reflection.impl;

import org.example.reflection.interfaces.SomeOtherInterface;

/**
 * Реализация интерфейса {@link SomeOtherInterface}.
 *
 * <p>Используется для внедрения зависимости в поле типа
 * {@code SomeOtherInterface}.</p>
 */
public class SODoer implements SomeOtherInterface {

    /**
     * Возвращает строку {@code C}.
     *
     * @return строка {@code C}
     */
    @Override
    public String doSomeOther() {
        return "C";
    }
}