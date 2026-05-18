package org.example.reflection.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import static java.lang.annotation.ElementType.FIELD;

/**
 * Аннотация для пометки полей, которые должны быть автоматически
 * инициализированы с помощью класса Injector.
 *
 * <p>Аннотация используется только для полей. Во время выполнения программы
 * класс Injector ищет поля с этой аннотацией через Reflection API,
 * определяет тип поля и подставляет подходящую реализацию из файла настроек.</p>
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(FIELD)
public @interface AutoInjectable {
}