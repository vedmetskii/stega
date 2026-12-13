/**
 * JavaFX-приложение: точка входа и загрузка главного окна.
 *
 * <p>Пакет верхнего уровня содержит два класса: {@link ru.vedmetskii.Main} —
 * обычный {@code main}, который запускает JavaFX, и {@link ru.vedmetskii.App} —
 * наследник {@code javafx.application.Application}, который создаёт сцену.
 *
 * <h2>Зачем отдельный {@code Main}</h2>
 *
 * <p>Лаунчер JVM умеет запускать наследника {@code Application} без метода
 * {@code main}, но только если модуль {@code javafx.graphics} находится на
 * <em>module path</em>. В fat jar модулей нет — код лежит в безымянном модуле на
 * classpath, — поэтому запуск такого класса без {@code main} завершается ошибкой
 * {@code "JavaFX runtime components are missing"}. Класс {@code Main} не наследует
 * {@code Application}, поэтому лаунчер вызывает его обычным путём, а JavaFX
 * инициализируется уже из кода.
 *
 * <h2>Структура приложения</h2>
 *
 * <pre>
 * Main            точка входа (main)
 *  └─ App         JavaFX Application, загружает FXML
 *      └─ controllers.MainController    обработчики кнопок, привязки UI
 *          ├─ services.SaveFileService      встраивание текста в фоновом потоке
 *          └─ services.ImageBuilderService  построение картинок «плоскости бит»
 *              └─ tasks.*                   javafx.concurrent.Task
 *                  ├─ tasks.BMPFileMetaInf  разбор заголовка BMP
 *                  └─ alg.LSB               сам алгоритм
 * </pre>
 */
package ru.vedmetskii;
