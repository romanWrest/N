# Дневник Эмоций (Emotional Diary)

Мобильное приложение для Android, позволяющее пользователям фиксировать, хранить и анализировать свои эмоциональные состояния.

## Описание

Приложение "Дневник Эмоций" помогает пользователям:
- Отслеживать свои эмоции и настроение
- Создавать эмоциональные артефакты с фотографиями
- Анализировать эмоциональное состояние с помощью статистики
- Выявлять триггеры позитивных и негативных эмоций
- Вести дневник эмоций в оффлайн-режиме с автоматической синхронизацией

## Технологии

### Архитектура
- **Паттерн**: MVVM (Model-View-ViewModel)
- **UI**: Jetpack Compose
- **Навигация**: Navigation Compose
- **DI**: Ручная инъекция зависимостей (можно заменить на Hilt)

### Хранение данных
- **Локальная БД**: Room (SQLite) - единственный источник правды
- **Облачное хранилище**: Firebase Firestore - для резервного копирования и синхронизации
- **Хранение изображений**: Firebase Storage
- **Настройки**: DataStore Preferences

### Синхронизация
- **WorkManager**: Для фоновой синхронизации данных
- **CoroutineWorker**: Асинхронная обработка задач
- **Алгоритм синхронизации**: Local-first с разрешением конфликтов на основе временных меток

### Аутентификация
- **Firebase Authentication**: Email/Password

### Дополнительные библиотеки
- **Coil**: Загрузка и кэширование изображений
- **MPAndroidChart**: Отображение графиков и статистики
- **Kotlin Coroutines**: Асинхронное программирование
- **Flow**: Reactive data streams

## Требования

- **Android SDK**: API 24+ (Android 7.0 Nougat)
- **Kotlin**: 1.9.20
- **Gradle**: 8.2.0

## Настройка проекта

### 1. Клонирование репозитория

```bash
git clone <repository-url>
cd nikita
```

### 2. Настройка Firebase

1. Создайте проект в [Firebase Console](https://console.firebase.google.com/)
2. Добавьте Android приложение с package name: `com.emotional.diary`
3. Скачайте файл `google-services.json`
4. Поместите `google-services.json` в папку `app/`

### 3. Включение сервисов Firebase

В Firebase Console включите:
- **Authentication** → Email/Password
- **Firestore Database** → Создайте базу данных
- **Storage** → Создайте bucket для хранения изображений

### 4. Настройка правил безопасности Firestore

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;

      match /artifacts/{artifactId} {
        allow read, write: if request.auth != null && request.auth.uid == userId;
      }
    }
  }
}
```

### 5. Настройка правил безопасности Storage

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    match /users/{userId}/{allPaths=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

### 6. Сборка проекта

```bash
./gradlew build
```

## Структура проекта

```
app/
├── src/main/java/com/emotional/diary/
│   ├── auth/                  # Аутентификация
│   ├── data/
│   │   ├── local/            # Room entities, DAOs, Database
│   │   ├── remote/           # Firestore DTOs, DataSource
│   │   ├── repository/       # Repository pattern
│   │   └── mapper/           # Маппинг Entity ↔ DTO
│   ├── worker/               # WorkManager workers
│   ├── ui/
│   │   ├── screen/           # Compose screens
│   │   ├── viewmodel/        # ViewModels
│   │   └── theme/            # Тема приложения
│   ├── navigation/           # Навигация
│   ├── notification/         # Уведомления
│   ├── preferences/          # Настройки пользователя
│   ├── util/                 # Утилиты
│   └── di/                   # Dependency Injection
```

## Ключевые особенности

### Оффлайн-первый подход (Offline-First)

- Все данные сначала сохраняются в Room
- Приложение полностью работает без интернета
- Автоматическая синхронизация при наличии подключения

### Синхронизация Room ↔ Firestore

**Принципы:**
1. **Local-first**: изменения всегда сохраняются сначала в Room
2. **Отправка изменений**: передаются записи с `isSynced = false`
3. **Получение изменений**: применяются только если `cloudUpdatedAt > localUpdatedAt`
4. **Soft delete**: локальное удаление имеет приоритет

**Разрешение конфликтов:**
- Приоритет удаления: локальное `isDeleted = true` имеет наивысший приоритет
- Последнее изменение побеждает: сравнение по `cloudUpdatedAt` и `localUpdatedAt`
- Детерминированность: одинаковый результат независимо от порядка обработки

### Безопасность

- Шифрование токенов через Android Keystore
- Разделение данных по пользователям в Firestore
- Очистка локальных данных при выходе
- Безопасные правила доступа в Firebase

## Функционал

### Реализованные функции

- ✅ Регистрация и авторизация (Email/Password)
- ✅ Создание эмоциональных артефактов
- ✅ Хранение данных локально (Room)
- ✅ Синхронизация с Firestore
- ✅ Загрузка изображений в Firebase Storage
- ✅ Фильтрация и поиск артефактов
- ✅ Статистика и аналитика
- ✅ Уведомления
- ✅ Темная/светлая тема
- ✅ Календарь эмоций (базовая структура)

### Требуется доработка UI

Следующие экраны требуют полной реализации UI:
- Главный экран с выбором настроения
- Экран создания/редактирования артефакта
- Экран списка артефактов с фильтрами
- Экран деталей артефакта
- Экран статистики с графиками
- Календарь эмоций
- Экран профиля с настройками

## Сборка и запуск

### Debug версия

```bash
./gradlew assembleDebug
```

### Release версия

```bash
./gradlew assembleRelease
```

### Запуск на эмуляторе

```bash
./gradlew installDebug
```

## Тестирование

```bash
# Unit тесты
./gradlew test

# Instrumented тесты
./gradlew connectedAndroidTest
```

## Лицензия

Этот проект создан в учебных целях.

## Контакты

Если у вас есть вопросы, создайте issue в репозитории.

---

**Примечание**: Перед использованием приложения убедитесь, что вы настроили Firebase и добавили файл `google-services.json`.
