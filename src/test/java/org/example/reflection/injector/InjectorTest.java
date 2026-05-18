package org.example.reflection.injector;

import org.example.reflection.bean.SomeBean;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Тесты для класса {@link Injector}.
 *
 * <p>Проверяют внедрение зависимостей через рефлексию,
 * работу с разными properties-файлами и обработку ошибочных ситуаций.</p>
 */
class InjectorTest {

    /**
     * Проверяет, что {@link Injector} внедряет зависимости из тестового
     * properties-файла, и метод {@code foo()} возвращает строку {@code AC}.
     */
    @Test
    void injectShouldInjectDependenciesFromPropertiesFile() {
        Injector injector = new Injector("test-application.properties");

        SomeBean someBean = injector.inject(new SomeBean());

        assertEquals("AC", someBean.foo());
    }

    /**
     * Проверяет, что реализацию интерфейса можно заменить через другой
     * properties-файл без изменения класса {@link SomeBean}.
     *
     * <p>В этом тесте {@code SomeInterface} связывается с {@code OtherImpl},
     * поэтому результат должен быть {@code BC}.</p>
     */
    @Test
    void injectShouldUseAnotherImplementationWhenPropertiesFileChanged() {
        Injector injector = new Injector("test-application-other.properties");

        SomeBean someBean = injector.inject(new SomeBean());

        assertEquals("BC", someBean.foo());
    }

    /**
     * Проверяет, что метод {@link Injector#inject(Object)} возвращает тот же
     * объект, который был передан в качестве аргумента.
     */
    @Test
    void injectShouldReturnSameObjectInstance() {
        Injector injector = new Injector("test-application.properties");
        SomeBean originalBean = new SomeBean();

        SomeBean injectedBean = injector.inject(originalBean);

        assertSame(originalBean, injectedBean);
    }

    /**
     * Проверяет, что при передаче {@code null} в метод {@link Injector#inject(Object)}
     * выбрасывается исключение {@link IllegalArgumentException}.
     */
    @Test
    void injectShouldThrowExceptionWhenObjectIsNull() {
        Injector injector = new Injector("test-application.properties");

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> injector.inject(null)
        );

        assertTrue(exception.getMessage().contains("Object for injection cannot be null"));
    }

    /**
     * Проверяет, что при отсутствии properties-файла выбрасывается
     * исключение {@link InjectionException}.
     */
    @Test
    void injectShouldThrowExceptionWhenPropertiesFileDoesNotExist() {
        Injector injector = new Injector("missing.properties");

        InjectionException exception = assertThrows(
                InjectionException.class,
                () -> injector.inject(new SomeBean())
        );

        assertTrue(exception.getMessage().contains("Properties file was not found"));
    }
}