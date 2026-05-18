package org.example.reflection.injector;

import org.example.reflection.annotation.AutoInjectable;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.Objects;
import java.util.Properties;

/**
 * Выполняет внедрение зависимостей в поля объекта с помощью Reflection API.
 *
 * <p>Класс ищет поля, помеченные аннотацией {@link AutoInjectable},
 * определяет тип поля и находит соответствующую реализацию в properties-файле.
 * После этого создаётся объект найденного класса-реализации и записывается
 * в приватное поле исходного объекта.</p>
 */
public class Injector {
    private static final String DEFAULT_PROPERTIES_FILE = "application.properties";

    private final String propertiesFileName;

    /**
     * Создаёт объект {@code Injector}, который использует файл настроек по умолчанию.
     *
     * <p>Файлом настроек по умолчанию является {@code application.properties}.
     * Он должен находиться в папке {@code src/main/resources}.</p>
     */
    public Injector() {
        this(DEFAULT_PROPERTIES_FILE);
    }

    /**
     * Создаёт объект {@code Injector} с заданным именем файла настроек.
     *
     * <p>Этот конструктор удобен для тестирования, потому что позволяет
     * использовать разные properties-файлы для разных тестовых сценариев.</p>
     *
     * @param propertiesFileName имя properties-файла в ресурсах проекта
     * @throws NullPointerException если имя файла равно {@code null}
     */
    public Injector(String propertiesFileName) {
        this.propertiesFileName = Objects.requireNonNull(
                propertiesFileName,
                "Properties file name cannot be null"
        );
    }

    /**
     * Выполняет внедрение зависимостей в переданный объект.
     *
     * <p>Метод просматривает все поля объекта, находит поля,
     * помеченные аннотацией {@link AutoInjectable}, определяет их тип
     * и подставляет реализацию, указанную в properties-файле.</p>
     *
     * <p>Метод является параметризованным, поэтому возвращает объект
     * того же типа, который был передан в качестве аргумента.</p>
     *
     * @param object объект, в который нужно внедрить зависимости
     * @param <T> тип переданного объекта
     * @return тот же объект с заполненными полями, помеченными {@link AutoInjectable}
     * @throws IllegalArgumentException если переданный объект равен {@code null}
     * @throws InjectionException если зависимость не удалось внедрить
     */
    public <T> T inject(T object) {
        if (object == null) {
            throw new IllegalArgumentException("Object for injection cannot be null");
        }

        Properties properties = loadProperties();

        Class<?> objectClass = object.getClass();
        Field[] fields = objectClass.getDeclaredFields();

        for (Field field : fields) {
            if (field.isAnnotationPresent(AutoInjectable.class)) {
                injectField(object, field, properties);
            }
        }

        return object;
    }

    /**
     * Загружает properties-файл из ресурсов проекта.
     *
     * <p>Файл ищется через {@code ClassLoader}, поэтому он должен находиться
     * в папке ресурсов проекта. Для основного приложения это
     * {@code src/main/resources}, а для тестов — {@code src/test/resources}.</p>
     *
     * @return объект {@link Properties} с настройками внедрения зависимостей
     * @throws InjectionException если файл не найден или не может быть прочитан
     */
    private Properties loadProperties() {
        Properties properties = new Properties();

        try (InputStream inputStream = getClass().getClassLoader().getResourceAsStream(propertiesFileName)) {
            if (inputStream == null) {
                throw new InjectionException("Properties file was not found: " + propertiesFileName);
            }

            properties.load(inputStream);
            return properties;
        } catch (IOException exception) {
            throw new InjectionException("Failed to load properties file: " + propertiesFileName, exception);
        }
    }

    /**
     * Внедряет зависимость в конкретное поле объекта.
     *
     * <p>Метод получает тип поля, ищет для него имя класса-реализации
     * в properties-файле, создаёт объект реализации и записывает его
     * в поле с помощью рефлексии.</p>
     *
     * @param object объект, в поле которого нужно внедрить зависимость
     * @param field поле, помеченное аннотацией {@link AutoInjectable}
     * @param properties настройки, содержащие соответствие интерфейсов и реализаций
     * @param <T> тип объекта, в который выполняется внедрение
     * @throws InjectionException если реализация не найдена или поле не удалось изменить
     */
    private <T> void injectField(T object, Field field, Properties properties) {
        Class<?> fieldType = field.getType();
        String implementationClassName = properties.getProperty(fieldType.getName());

        if (implementationClassName == null || implementationClassName.isBlank()) {
            throw new InjectionException("Implementation was not found for type: " + fieldType.getName());
        }

        Object implementation = createImplementation(fieldType, implementationClassName);

        try {
            field.setAccessible(true);
            field.set(object, implementation);
        } catch (IllegalAccessException exception) {
            throw new InjectionException("Failed to inject dependency into field: " + field.getName(), exception);
        }
    }

    /**
     * Создаёт объект класса-реализации по его полному имени.
     *
     * <p>Метод загружает класс по имени, проверяет, что он действительно
     * является реализацией нужного типа поля, а затем создаёт объект
     * с помощью конструктора без аргументов.</p>
     *
     * @param fieldType тип поля, в которое будет записана зависимость
     * @param implementationClassName полное имя класса-реализации из properties-файла
     * @return созданный объект класса-реализации
     * @throws InjectionException если класс не найден, не подходит по типу,
     *                            не имеет конструктора без аргументов
     *                            или не может быть создан
     */
    private Object createImplementation(Class<?> fieldType, String implementationClassName) {
        try {
            Class<?> implementationClass = Class.forName(implementationClassName.trim());

            if (!fieldType.isAssignableFrom(implementationClass)) {
                throw new InjectionException(
                        "Class " + implementationClass.getName() +
                                " is not an implementation of " + fieldType.getName()
                );
            }

            return implementationClass.getDeclaredConstructor().newInstance();
        } catch (ClassNotFoundException exception) {
            throw new InjectionException("Implementation class was not found: " + implementationClassName, exception);
        } catch (NoSuchMethodException exception) {
            throw new InjectionException(
                    "Implementation class must have a no-argument constructor: " + implementationClassName,
                    exception
            );
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException exception) {
            throw new InjectionException("Failed to create implementation: " + implementationClassName, exception);
        }
    }
}