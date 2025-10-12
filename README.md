Дипломный проект по курсу **«Java-разработчик» (Нетология)**  
Приложение — **облачное хранилище файлов** с REST API, авторизацией и web-интерфейсом

---

## Описание проекта

Приложение предоставляет пользователю функциональность облачного хранилища:

- авторизация с использованием токена;
- загрузка файлов;
- переименование файлов;
- скачивание файлов;
- удаление файлов;
- просмотр списка всех загруженных файлов.

Бэкенд реализован — на **Spring Boot** с **MySQL** в Docker.

---

## Технологии

**Backend:**
- Java 17  
- Spring Boot 3.5.6  
- Spring Security  
- Spring Data JPA (Hibernate)  
- MySQL 8  
- Swagger / OpenAPI 3  
- Docker & Docker Compose  

---

## Сборка и запуск

### 1. Сборка backend
В корне проекта:
Maven
- clean
- package

После сборки появится файл: target/cloud-service-0.0.1-SNAPSHOT.jar

### 2. Запуск через Docker Compose
В Terminal:
docker compose up -d --build

### 3. Запуск Frontend
Перейти в папку фронтенда в командной строке
cd %%%%%%%%%%%%%%%\cloud-service\netology-diplom-frontend
npm install
npm run serve
После запуска фронт будет доступен по адресу: http://localhost:8081

### 4. Тестовые данные
При первом запуске автоматически создаётся пользователь:
Логин: user
Пароль: password

Backend: http://localhost:8080

Swagger UI: http://localhost:8080/swagger-ui.html

Frontend: http://localhost:8081

REST API
Метод	 Endpoint	Описание
POST	 /login	  Авторизация, получение токена
POST	 /logout	Выход из системы
GET	   /list	  Получение списка файлов
POST	 /file	  Загрузка файла
GET	   /file	  Скачивание файла
PUT 	 /file	  Переименование файла
DELETE /file	  Удаление файла


## Тестирование проекта
Тесты запускаются вручную через IntelliJ IDEA.
Для проверки можно открыть нужный класс тестов и выполнить команду: Run
При сборке (нажатие package) тесты пропускаются автоматически (skipTests=true), чтобы избежать ошибок сборки и ускорить процесс.
Это не влияет на возможность ручного запуска тестов.
Тестируются классы:
FileServiceTest
AuthServiceTest
FileMetaRepositoryIT
CloudApiIT

