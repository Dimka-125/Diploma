package vasilev.cloudservice.it;

import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;

//Базовый класс для интеграционных тестов
// Рекомендуется переименовать класс в PostgreSqlContainerBase
public abstract class PostgreSqlContainerBase { // <-- Переименован

    // Убедитесь, что версия PostgreSQL совместима с вашей локальной базой
    // и драйвером в зависимостях
    static final PostgreSQLContainer<?> postgres = // <-- Используется PostgreSQL
            new PostgreSQLContainer<>("postgres:15.14") // <-- Укажите нужную версию
                    .withDatabaseName("cloud_db")
                    .withUsername("test")
                    .withPassword("test");

    static {
        postgres.start(); // <-- Запускается PostgreSQL контейнер
    }

    @DynamicPropertySource
    static void registerDataSourceProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl); // <-- URL от PostgreSQL
        registry.add("spring.datasource.username", postgres::getUsername); // <-- Логин от PostgreSQL
        registry.add("spring.datasource.password", postgres::getPassword); // <-- Пароль от PostgreSQL
        registry.add("spring.jpa.hibernate.ddl-auto", () -> "update");
    }
}