package org.example.reflection;

import org.example.reflection.bean.SomeBean;
import org.example.reflection.injector.Injector;

/**
 * Главный класс приложения.
 *
 * <p>Демонстрирует работу простого механизма внедрения зависимостей
 * через рефлексию. Создаёт объект {@link SomeBean}, передаёт его
 * в {@link Injector}, после чего вызывает метод {@code foo()}.</p>
 */
public class Main {

    /**
     * Точка входа в программу.
     *
     * <p>После успешного внедрения зависимостей программа должна вывести
     * в консоль строку {@code AC}.</p>
     *
     * @param args аргументы командной строки
     */
    public static void main(String[] args) {
        SomeBean someBean = new Injector().inject(new SomeBean());

        System.out.println(someBean.foo());
    }
}