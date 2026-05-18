package org.example.reflection.bean;

import org.example.reflection.annotation.AutoInjectable;
import org.example.reflection.interfaces.SomeInterface;
import org.example.reflection.interfaces.SomeOtherInterface;

/**
 * Демонстрационный класс с полями, в которые должны быть внедрены зависимости.
 *
 * <p>Поля {@code field1} и {@code field2} не создаются вручную внутри класса.
 * Они помечены аннотацией {@link AutoInjectable}, поэтому их должен
 * инициализировать класс Injector с помощью рефлексии.</p>
 */
public class SomeBean {
    @AutoInjectable
    private SomeInterface field1;

    @AutoInjectable
    private SomeOtherInterface field2;

    /**
     * Выполняет методы внедрённых зависимостей и возвращает общий результат.
     *
     * <p>Если в {@code field1} внедрена реализация, возвращающая {@code A},
     * а в {@code field2} внедрена реализация, возвращающая {@code C},
     * результатом будет строка {@code AC}.</p>
     *
     * @return результат работы двух внедрённых зависимостей
     */
    public String foo() {
        return field1.doSomething() + field2.doSomeOther();
    }
}