# Настройка Firebase для проекта Дневник Эмоций

## Шаг 1: Создание проекта в Firebase Console

1. Перейдите на [Firebase Console](https://console.firebase.google.com/)
2. Нажмите "Добавить проект" (Add project)
3. Введите название проекта: "Emotional Diary" или любое другое
4. Следуйте инструкциям мастера создания проекта

## Шаг 2: Добавление Android приложения

1. В консоли проекта нажмите на иконку Android
2. Зарегистрируйте приложение:
   - **Package name**: `com.emotional.diary` (обязательно используйте этот package)
   - **App nickname**: Emotional Diary (опционально)
   - **SHA-1**: Добавьте для Production (инструкция ниже)
3. Скачайте файл `google-services.json`
4. Поместите `google-services.json` в директорию `app/` проекта

### Получение SHA-1 (для Production)

```bash
# Debug SHA-1
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android

# Release SHA-1 (если у вас есть release keystore)
keytool -list -v -keystore path/to/your/keystore.jks -alias your_alias
```

## Шаг 3: Настройка Firebase Authentication

1. В Firebase Console откройте раздел "Authentication"
2. Перейдите на вкладку "Sign-in method"
3. Включите провайдер "Email/Password":
   - Переключите "Email/Password" в состояние "Enabled"
   - Нажмите "Save"

## Шаг 4: Настройка Cloud Firestore

1. В Firebase Console откройте раздел "Firestore Database"
2. Нажмите "Create database"
3. Выберите режим:
   - **Test mode** для разработки (данные доступны 30 дней)
   - **Production mode** для продакшена
4. Выберите регион (рекомендуется ближайший к вашим пользователям)

### Правила безопасности Firestore (Production)

После создания базы данных настройте правила безопасности:

1. Откройте вкладку "Rules"
2. Замените правила на следующие:

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    // Правила для пользователей
    match /users/{userId} {
      // Пользователь может читать и изменять только свои данные
      allow read, write: if request.auth != null && request.auth.uid == userId;

      // Правила для артефактов пользователя
      match /artifacts/{artifactId} {
        allow read, write: if request.auth != null && request.auth.uid == userId;

        // Валидация данных
        allow create: if request.auth != null
                      && request.auth.uid == userId
                      && request.resource.data.userId == userId
                      && request.resource.data.title is string
                      && request.resource.data.emotion is string;

        allow update: if request.auth != null
                      && request.auth.uid == userId
                      && resource.data.userId == userId;
      }
    }
  }
}
```

3. Нажмите "Publish"

## Шаг 5: Настройка Firebase Storage

1. В Firebase Console откройте раздел "Storage"
2. Нажмите "Get Started"
3. Следуйте инструкциям по настройке

### Правила безопасности Storage (Production)

1. Откройте вкладку "Rules"
2. Замените правила на следующие:

```javascript
rules_version = '2';
service firebase.storage {
  match /b/{bucket}/o {
    // Правила для изображений пользователей
    match /users/{userId}/{allPaths=**} {
      // Пользователь может загружать и читать только свои файлы
      allow read: if request.auth != null && request.auth.uid == userId;
      allow write: if request.auth != null
                   && request.auth.uid == userId
                   && request.resource.size < 5 * 1024 * 1024  // Максимум 5MB
                   && request.resource.contentType.matches('image/.*');
      allow delete: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

3. Нажмите "Publish"

## Шаг 6: Индексы Firestore (опционально, для оптимизации)

Если при тестировании вы получите ошибки о missing indexes, Firebase предоставит прямую ссылку для их создания. Или создайте индексы вручную:

1. Откройте "Firestore Database" → "Indexes"
2. Создайте composite indexes:

### Индекс для артефактов по дате
- Collection: `artifacts`
- Fields indexed:
  - `userId` (Ascending)
  - `isDeleted` (Ascending)
  - `dateTimeUtc` (Descending)

### Индекс для артефактов по эмоции
- Collection: `artifacts`
- Fields indexed:
  - `userId` (Ascending)
  - `isDeleted` (Ascending)
  - `emotion` (Ascending)
  - `dateTimeUtc` (Descending)

## Шаг 7: Проверка настройки

1. Убедитесь, что файл `google-services.json` находится в папке `app/`
2. Синхронизируйте проект с Gradle files
3. Соберите и запустите приложение
4. Попробуйте зарегистрировать нового пользователя

## Тестирование

### Проверка Authentication
1. Зарегистрируйте нового пользователя в приложении
2. В Firebase Console → Authentication → Users должен появиться новый пользователь

### Проверка Firestore
1. Создайте артефакт в приложении
2. В Firebase Console → Firestore Database должна появиться коллекция `users/{userId}/artifacts`

### Проверка Storage
1. Создайте артефакт с изображением
2. В Firebase Console → Storage должна появиться папка `users/{userId}/artifacts`

## Часто встречающиеся проблемы

### Ошибка: "Default FirebaseApp is not initialized"
**Решение**: Убедитесь, что файл `google-services.json` находится в папке `app/` и проект синхронизирован с Gradle.

### Ошибка: "Permission denied" в Firestore
**Решение**: Проверьте правила безопасности Firestore и убедитесь, что пользователь аутентифицирован.

### Ошибка загрузки изображений
**Решение**: Проверьте правила Storage и размер файла (максимум 5MB).

### Ошибка: "Missing or insufficient permissions"
**Решение**: Убедитесь, что userId в запросе совпадает с UID аутентифицированного пользователя.

## Мониторинг и отладка

### Firebase Console - Мониторинг
- **Authentication** → Просмотр пользователей
- **Firestore** → Просмотр данных
- **Storage** → Просмотр файлов
- **Usage** → Квоты и использование

### Logcat фильтры
```
# Firebase
tag:FirebaseAuth OR tag:FirebaseFirestore OR tag:FirebaseStorage

# Приложение
package:com.emotional.diary
```

## Квоты бесплатного плана (Spark)

- **Authentication**: 10K verifications/month
- **Firestore**:
  - 50K reads/day
  - 20K writes/day
  - 1 GB storage
- **Storage**: 5 GB storage, 1 GB downloaded/day
- **Cloud Functions**: 125K invocations/month

## Production Checklist

Перед релизом убедитесь:
- [ ] Правила Firestore настроены на production mode
- [ ] Правила Storage настроены на production mode
- [ ] Добавлен release SHA-1 в Firebase
- [ ] Настроены индексы Firestore
- [ ] Протестирована работа в production сборке
- [ ] Включен App Check (опционально, для дополнительной безопасности)

## Полезные ссылки

- [Firebase Documentation](https://firebase.google.com/docs)
- [Firebase Android Setup](https://firebase.google.com/docs/android/setup)
- [Firestore Security Rules](https://firebase.google.com/docs/firestore/security/get-started)
- [Storage Security Rules](https://firebase.google.com/docs/storage/security)
