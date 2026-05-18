package org.example.reflection.injector;

/**
 * Исключение, которое выбрасывается при ошибке внедрения зависимостей.
 *
 * <p>Используется классом {@link Injector}, если не удалось загрузить
 * properties-файл, найти реализацию интерфейса, создать объект реализации
 * или записать зависимость в поле.</p>
 */
public class InjectionException extends RuntimeException {

    /**
     * Создаёт исключение с сообщением об ошибке.
     *
     * @param message сообщение об ошибке
     */
    public InjectionException(String message) {
        super(message);
    }

    /**
     * Создаёт исключение с сообщением об ошибке и исходной причиной.
     *
     * @param message сообщение об ошибке
     * @param cause исходная причина ошибки
     */
    public InjectionException(String message, Throwable cause) {
        super(message, cause);
    }
}