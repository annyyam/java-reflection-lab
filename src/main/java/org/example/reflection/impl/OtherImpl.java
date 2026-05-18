package org.example.reflection.impl;

import org.example.reflection.interfaces.SomeInterface;

/**
 * Вторая реализация интерфейса {@link SomeInterface}.
 *
 * <p>Используется для проверки, что реализацию интерфейса можно заменить
 * через properties-файл без изменения кода класса, куда внедряется зависимость.</p>
 */
public class OtherImpl implements SomeInterface {

    /**
     * Возвращает строку {@code B}.
     *
     * @return строка {@code B}
     */
    @Override
    public String doSomething() {
        return "B";
    }
}