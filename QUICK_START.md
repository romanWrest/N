# Быстрый старт - Дневник Эмоций

## Минимальные шаги для запуска приложения

### 1. Установка Android Studio

Скачайте и установите [Android Studio](https://developer.android.com/studio)

### 2. Настройка Firebase (5 минут)

#### A. Создание проекта
1. Откройте [Firebase Console](https://console.firebase.google.com/)
2. Создайте новый проект
3. Добавьте Android приложение с package name: `com.emotional.diary`
4. Скачайте `google-services.json` и поместите в папку `app/`

#### B. Включение сервисов
1. **Authentication** → Sign-in method → Включите "Email/Password"
2. **Firestore Database** → Create database (Start in test mode)
3. **Storage** → Get started

### 3. Открытие проекта

```bash
# Клонируйте или откройте проект в Android Studio
File → Open → выберите папку nikita/
```

### 4. Синхронизация зависимостей

```
Tools → Android → Sync Project with Gradle Files
```

### 5. Запуск приложения

1. Подключите Android устройство или запустите эмулятор
2. Нажмите кнопку "Run" (зеленый треугольник) или `Shift+F10`

## Первый запуск

1. На экране регистрации создайте аккаунт
2. Войдите с созданными credentials
3. Приложение готово к использованию!

## Структура проекта

```
nikita/
├── app/
│   ├── build.gradle.kts           # Зависимости приложения
│   ├── google-services.json       # Firebase конфигурация (создайте!)
│   └── src/main/
│       ├── java/com/emotional/diary/
│       │   ├── auth/              # Аутентификация
│       │   ├── data/              # Слой данных (Room + Firestore)
│       │   ├── ui/                # UI (Compose screens)
│       │   ├── worker/            # Синхронизация
│       │   └── MainActivity.kt    # Точка входа
│       └── AndroidManifest.xml
├── build.gradle.kts               # Конфигурация проекта
├── settings.gradle.kts
├── README.md                      # Основная документация
├── FIREBASE_SETUP.md              # Детальная настройка Firebase
├── ARCHITECTURE.md                # Архитектура приложения
└── task.txt                       # Техническое задание
```

## Ключевые файлы для понимания

### Архитектура

1. **MainActivity.kt** - Точка входа приложения
2. **Navigation.kt** - Навигация между экранами
3. **ArtifactRepository.kt** - Работа с данными
4. **SyncWorker.kt** - Синхронизация Room ↔ Firestore

### UI Экраны

- `LoginScreen.kt` - Авторизация
- `SignUpScreen.kt` - Регистрация
- `HomeScreen.kt` - Главный экран
- `ScreenPlaceholders.kt` - Остальные экраны (требуют доработки UI)

### База данных

- `AppDatabase.kt` - Room database
- `ArtifactEntity.kt` - Структура артефакта
- `ArtifactDao.kt` - Запросы к БД

## Что работает из коробки

- ✅ Регистрация и авторизация
- ✅ Хранение данных локально (Room)
- ✅ Автоматическая синхронизация с Firestore
- ✅ Загрузка изображений в Firebase Storage
- ✅ Оффлайн-режим
- ✅ Тема приложения (светлая/темная)
- ✅ Уведомления

## Что требует доработки

### UI Screens (заглушки созданы, нужна полная реализация)

1. **HomeScreen** - Главный экран
   - Выбор текущего настроения
   - Статистика за день
   - Список последних артефактов
   - Кнопки навигации

2. **ArtifactCreateScreen** - Создание артефакта
   - Выбор эмоции (emoji picker)
   - Поля ввода (название, описание)
   - Выбор категории
   - Слайдер интенсивности (1-10)
   - Выбор даты/времени
   - Загрузка фото

3. **ArtifactListScreen** - Список артефактов
   - Фильтры (эмоция, категория, дата)
   - Поиск
   - Карточки артефактов

4. **ArtifactDetailScreen** - Детали артефакта
   - Полная информация
   - Кнопки редактирования/удаления

5. **StatisticsScreen** - Статистика
   - Графики (MPAndroidChart)
   - Топ эмоций
   - Триггеры

6. **CalendarScreen** - Календарь эмоций
   - Calendar View
   - Эмоции по дням
   - Переход к артефактам дня

7. **ProfileScreen** - Профиль
   - Настройки пользователя
   - Выбор темы
   - Настройки уведомлений
   - Кнопка выхода

## Тестирование

### Тест регистрации
```
1. Запустите приложение
2. Нажмите "Зарегистрироваться"
3. Введите email, пароль, имя
4. Нажмите "Зарегистрироваться"
5. Должен произойти переход на главный экран
```

### Тест оффлайн-работы
```
1. Авторизуйтесь
2. Отключите интернет
3. Создайте артефакт (будет сохранен локально)
4. Включите интернет
5. Через ~30 минут данные синхронизируются автоматически
```

### Проверка данных в Firebase

**Authentication**:
```
Firebase Console → Authentication → Users
Должен появиться зарегистрированный пользователь
```

**Firestore**:
```
Firebase Console → Firestore Database → users → {userId} → artifacts
Должны появиться созданные артефакты
```

**Storage**:
```
Firebase Console → Storage → users → {userId} → artifacts
Должны появиться загруженные изображения
```

## Отладка

### Включение логов

В `build.gradle.kts` (app):
```kotlin
buildTypes {
    debug {
        isDebuggable = true
    }
}
```

### Просмотр логов

```bash
# Logcat в Android Studio
View → Tool Windows → Logcat

# Фильтр по тегам
tag:SyncWorker OR tag:FirebaseAuth
```

### Очистка данных

```bash
# Полная очистка приложения
Settings → Apps → Emotional Diary → Storage → Clear data

# Или через adb
adb shell pm clear com.emotional.diary
```

## Сборка релизной версии

### 1. Создание keystore

```bash
keytool -genkey -v -keystore emotional-diary.jks -keyalg RSA -keysize 2048 -validity 10000 -alias emotional-diary
```

### 2. Настройка build.gradle.kts

```kotlin
android {
    signingConfigs {
        create("release") {
            storeFile = file("emotional-diary.jks")
            storePassword = "your_password"
            keyAlias = "emotional-diary"
            keyPassword = "your_password"
        }
    }

    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
        }
    }
}
```

### 3. Сборка APK

```bash
./gradlew assembleRelease
```

APK будет в: `app/build/outputs/apk/release/app-release.apk`

## Частые проблемы

### "Default FirebaseApp is not initialized"
**Причина**: Отсутствует google-services.json
**Решение**: Скачайте из Firebase Console и поместите в `app/`

### "Permission denied" в Firestore
**Причина**: Неправильные правила безопасности
**Решение**: Проверьте правила в FIREBASE_SETUP.md

### Gradle sync failed
**Причина**: Проблемы с зависимостями
**Решение**:
```bash
File → Invalidate Caches → Invalidate and Restart
```

### Приложение падает при запуске
**Причина**: Ошибка в коде или конфигурации
**Решение**: Проверьте Logcat для деталей ошибки

## Полезные команды

```bash
# Сборка debug версии
./gradlew assembleDebug

# Запуск unit тестов
./gradlew test

# Запуск instrumented тестов
./gradlew connectedAndroidTest

# Очистка build
./gradlew clean

# Проверка зависимостей
./gradlew dependencies
```

## Следующие шаги

1. ✅ Настройте Firebase
2. ✅ Запустите приложение
3. 📝 Реализуйте полноценные UI screens
4. 📊 Добавьте графики в StatisticsScreen
5. 📅 Реализуйте CalendarScreen
6. 🎨 Улучшите дизайн
7. 🧪 Добавьте тесты
8. 🚀 Соберите release версию

## Дополнительная документация

- **README.md** - Общее описание проекта
- **ARCHITECTURE.md** - Детальная архитектура
- **FIREBASE_SETUP.md** - Настройка Firebase
- **task.txt** - Техническое задание

## Поддержка

При возникновении проблем:
1. Проверьте логи в Logcat
2. Прочитайте FIREBASE_SETUP.md
3. Проверьте, что google-services.json на месте
4. Убедитесь, что все Firebase сервисы включены

Успешной разработки! 🚀
