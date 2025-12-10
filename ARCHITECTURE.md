# Архитектура приложения "Дневник Эмоций"

## Общая архитектура

Приложение построено на основе архитектурного паттерна **MVVM (Model-View-ViewModel)** с применением принципов **Clean Architecture**.

```
┌─────────────────────────────────────────────────┐
│                   UI Layer                       │
│  (Jetpack Compose Screens + ViewModels)         │
└────────────────┬────────────────────────────────┘
                 │
┌────────────────▼────────────────────────────────┐
│               Domain Layer                       │
│         (Repositories + Use Cases)               │
└────────────────┬────────────────────────────────┘
                 │
┌────────────────▼────────────────────────────────┐
│               Data Layer                         │
│  ┌──────────────┐         ┌──────────────┐      │
│  │     Room     │◄───────►│  Firestore   │      │
│  │  (Local DB)  │   Sync  │   (Remote)   │      │
│  └──────────────┘         └──────────────┘      │
│         ▲                        ▲               │
│         │                        │               │
│         └────────┬───────────────┘               │
│              SyncWorker                          │
└──────────────────────────────────────────────────┘
```

## Слои приложения

### 1. UI Layer (Presentation)

**Технологии**: Jetpack Compose, Navigation Compose, Material Design 3

**Компоненты**:
- `Screens` - Compose UI экраны
- `ViewModels` - Бизнес-логика для UI
- `Theme` - Тема оформления (светлая/темная)
- `Navigation` - Навигация между экранами

**Принципы**:
- Однонаправленный поток данных (UDF - Unidirectional Data Flow)
- StateFlow для состояния UI
- Reactive UI обновления через Compose

```kotlin
// Пример ViewModel
class HomeViewModel(
    private val artifactRepository: ArtifactRepository
) : ViewModel() {

    val artifacts: StateFlow<List<Artifact>> =
        artifactRepository.getAllArtifacts()
            .stateIn(viewModelScope, ...)
}
```

### 2. Domain Layer

**Компоненты**:
- `Repositories` - Абстракция над источниками данных
- `Models` - Доменные модели

**Принципы**:
- Repository Pattern для абстракции данных
- Независимость от конкретных реализаций
- Бизнес-логика изолирована от деталей реализации

```kotlin
interface ArtifactRepository {
    fun getAllArtifacts(userId: String): Flow<List<ArtifactEntity>>
    suspend fun createArtifact(...)
    suspend fun updateArtifact(...)
    suspend fun deleteArtifact(id: String)
}
```

### 3. Data Layer

**Компоненты**:
- `Local` - Room Database (SQLite)
- `Remote` - Firestore + Firebase Storage
- `Mappers` - Конвертация Entity ↔ DTO
- `Workers` - Фоновая синхронизация

**Принципы**:
- **Single Source of Truth**: Room - единственный источник правды
- **Offline-First**: Приложение работает без интернета
- **Reactive**: Flow для автоматических обновлений

## Room Database - Local Source of Truth

### Entities

```kotlin
@Entity(tableName = "artifacts")
data class ArtifactEntity(
    @PrimaryKey val id: String,
    val emotion: String,
    val intensity: Int,
    val title: String,
    val description: String,
    val category: String,
    val localImageUri: String?,
    val remoteImageUrl: String?,
    val dateTimeUtc: Long,
    val location: String?,
    val userId: String,
    val isSynced: Boolean,      // Флаг синхронизации
    val isDeleted: Boolean,      // Soft delete
    val localUpdatedAt: Long,    // Локальная временная метка
    val cloudUpdatedAt: Long?    // Облачная временная метка
)
```

### DAOs

```kotlin
@Dao
interface ArtifactDao {
    @Query("SELECT * FROM artifacts WHERE userId = :userId AND isDeleted = 0")
    fun getAllArtifactsFlow(userId: String): Flow<List<ArtifactEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArtifact(artifact: ArtifactEntity)

    @Update
    suspend fun updateArtifact(artifact: ArtifactEntity)

    @Query("UPDATE artifacts SET isDeleted = 1 WHERE id = :id")
    suspend fun softDeleteArtifact(id: String, updatedAt: Long)
}
```

## Firestore - Remote Backup

### Collections Structure

```
users (collection)
  └── {userId} (document)
      ├── email: string
      ├── name: string
      └── artifacts (subcollection)
          └── {artifactId} (document)
              ├── id: string
              ├── emotion: string
              ├── intensity: number
              ├── title: string
              ├── description: string
              ├── category: string
              ├── remoteImageUrl: string
              ├── dateTimeUtc: number
              ├── location: string
              ├── userId: string
              ├── deleted: boolean
              └── updatedAt: timestamp (serverTimestamp)
```

### DTOs

```kotlin
data class ArtifactDto(
    val id: String = "",
    val emotion: String = "",
    val intensity: Int = 0,
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val remoteImageUrl: String? = null,
    val dateTimeUtc: Long = 0L,
    val location: String? = null,
    val userId: String = "",
    val deleted: Boolean = false,
    @ServerTimestamp val updatedAt: Date? = null
)
```

## Синхронизация Room ↔ Firestore

### Алгоритм синхронизации

```
┌─────────────────────────────────────────────────┐
│              SyncWorker (WorkManager)           │
└────────────────┬────────────────────────────────┘
                 │
        ┌────────▼────────┐
        │ 1. Send Local   │
        │    Changes      │
        └────────┬────────┘
                 │
        ┌────────▼────────┐
        │ 2. Pull Remote  │
        │    Changes      │
        └────────┬────────┘
                 │
        ┌────────▼────────┐
        │ 3. Resolve      │
        │    Conflicts    │
        └─────────────────┘
```

### Шаг 1: Отправка локальных изменений

```kotlin
suspend fun sendLocalChangesToFirestore(userId: String) {
    val unsyncedArtifacts = artifactDao.getUnsyncedArtifacts(userId)

    for (artifact in unsyncedArtifacts) {
        if (artifact.isDeleted) {
            // Удаление в Firestore
            firestoreDataSource.markArtifactAsDeleted(userId, artifact.id)
            artifactDao.hardDeleteArtifact(artifact.id)
        } else {
            // Отправка данных
            val dto = artifact.toDto()
            firestoreDataSource.saveArtifact(userId, dto)
            artifactDao.updateSyncStatus(artifact.id, isSynced = true)
        }
    }
}
```

### Шаг 2: Получение изменений из Firestore

```kotlin
suspend fun pullChangesFromFirestore(userId: String) {
    val remoteArtifacts = firestoreDataSource.getAllArtifacts(userId)
    val localArtifacts = artifactDao.getAllArtifacts(userId)
    val localMap = localArtifacts.associateBy { it.id }

    for (remoteArtifact in remoteArtifacts) {
        val localArtifact = localMap[remoteArtifact.id]

        // Проверка приоритетов и разрешение конфликтов
        resolveConflict(localArtifact, remoteArtifact)
    }
}
```

### Разрешение конфликтов

**Алгоритм**:

1. **Приоритет локального удаления**
   ```
   IF (local.isDeleted == true) THEN
       IGNORE remote changes
       DELETE from Firestore
   ```

2. **Проверка удаления в Firestore**
   ```
   IF (remote.deleted == true) THEN
       SET local.isDeleted = true
   ```

3. **Сравнение временных меток**
   ```
   IF (cloudUpdatedAt > localUpdatedAt) THEN
       UPDATE Room with Firestore data
   ELSE IF (localUpdatedAt > cloudUpdatedAt) THEN
       MARK as unsynced for upload
   ```

**Принципы**:
- Детерминированность: одинаковый результат независимо от порядка
- Последнее изменение побеждает (Last Write Wins)
- Локальное удаление имеет наивысший приоритет

## WorkManager - Фоновая синхронизация

### SyncWorker

```kotlin
class SyncWorker(
    context: Context,
    params: WorkerParameters,
    private val artifactDao: ArtifactDao,
    private val firestoreDataSource: FirestoreDataSource
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val userId = FirebaseAuth.getInstance().currentUser?.uid
            ?: return Result.failure()

        sendLocalChangesToFirestore(userId)
        pullChangesFromFirestore(userId)

        return Result.success()
    }
}
```

### Периодическая синхронизация

```kotlin
// В EmotionalDiaryApp.onCreate()
val syncWorkRequest = PeriodicWorkRequestBuilder<SyncWorker>(
    repeatInterval = 30,
    repeatIntervalTimeUnit = TimeUnit.MINUTES
)
    .setConstraints(
        Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
    )
    .build()

WorkManager.getInstance(this).enqueueUniquePeriodicWork(
    SyncWorker.WORK_NAME,
    ExistingPeriodicWorkPolicy.KEEP,
    syncWorkRequest
)
```

## Загрузка изображений

### ImageUploaderWorker

```
User creates artifact with image
         │
         ▼
Save to Room with localImageUri
         │
         ▼
Schedule ImageUploaderWorker
         │
         ▼
Upload to Firebase Storage
         │
         ▼
Update Room with remoteImageUrl
         │
         ▼
SyncWorker syncs metadata to Firestore
```

### Удаление изображений

```
User deletes artifact (soft delete)
         │
         ▼
SET isDeleted = true in Room
         │
         ▼
SyncWorker sends delete to Firestore
         │
         ▼
Physical delete from Room
         │
         ▼
ImageDeleterWorker removes from Storage
```

## Аутентификация

### Firebase Authentication

```kotlin
class AuthManager(
    private val firebaseAuth: FirebaseAuth
) {
    suspend fun signIn(email: String, password: String): Result<FirebaseUser>
    suspend fun signUp(email: String, password: String): Result<FirebaseUser>
    fun signOut()

    val authStateFlow: Flow<FirebaseUser?>
}
```

### Разделение данных по пользователям

- В Room: фильтрация по `userId`
- В Firestore: документы в `users/{userId}/artifacts/`
- В Storage: файлы в `users/{userId}/artifacts/`

## Dependency Injection

Используется ручная DI через `AppModule` (можно заменить на Hilt):

```kotlin
object AppModule {
    fun provideDatabase(context: Context): AppDatabase
    fun provideArtifactRepository(): ArtifactRepository
    fun provideAuthManager(): AuthManager
    // ...
}
```

## Реактивность и Flow

### StateFlow в ViewModels

```kotlin
val artifacts: StateFlow<List<ArtifactEntity>> =
    artifactRepository.getAllArtifacts(userId)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
```

### Flow в Compose

```kotlin
@Composable
fun ArtifactsList(viewModel: ArtifactListViewModel) {
    val artifacts by viewModel.artifacts.collectAsState()

    LazyColumn {
        items(artifacts) { artifact ->
            ArtifactCard(artifact)
        }
    }
}
```

## Безопасность

### Firestore Rules

```javascript
match /users/{userId}/artifacts/{artifactId} {
  allow read, write: if request.auth.uid == userId;
}
```

### Storage Rules

```javascript
match /users/{userId}/{allPaths=**} {
  allow read, write: if request.auth.uid == userId;
}
```

### Android Keystore

- Токены Firebase хранятся в Android Keystore
- Автоматическое шифрование через Firebase SDK

## Тестирование

### Unit тесты

```kotlin
@Test
fun `test conflict resolution - local delete wins`() {
    val localArtifact = ArtifactEntity(isDeleted = true, ...)
    val remoteArtifact = ArtifactDto(deleted = false, ...)

    val result = resolveConflict(localArtifact, remoteArtifact)

    assertEquals(ConflictResolution.KEEP_LOCAL_DELETE, result)
}
```

### Instrumented тесты

```kotlin
@Test
fun testRoomDaoOperations() = runBlocking {
    val artifact = createTestArtifact()
    artifactDao.insertArtifact(artifact)

    val retrieved = artifactDao.getArtifactById(artifact.id)
    assertEquals(artifact, retrieved)
}
```

## Производительность

### Оптимизации

1. **Flow вместо LiveData** - меньше overhead
2. **LazyColumn в Compose** - виртуализация списков
3. **Coil** - кэширование изображений
4. **Room индексы** - быстрые запросы
5. **Firestore индексы** - оптимизация сложных запросов

### Ограничения

- Максимальный размер изображения: 5 MB
- Синхронизация каждые 30 минут
- Оффлайн очередь операций

## Масштабируемость

### Возможные улучшения

1. **Пагинация** - для больших списков артефактов
2. **Hilt** - для DI вместо ручного
3. **Use Cases** - дополнительный слой бизнес-логики
4. **Модульность** - разделение на feature modules
5. **Кэширование** - дополнительное кэширование данных
6. **Background Sync** - умная синхронизация на основе изменений

## Диаграммы

### Создание артефакта

```
User Input → ViewModel → Repository → Room (insert)
                                        ↓
                                  isSynced = false
                                        ↓
                              ImageUploaderWorker
                                        ↓
                                  Storage Upload
                                        ↓
                              Room (update remoteImageUrl)
                                        ↓
                                   SyncWorker
                                        ↓
                              Firestore (save metadata)
                                        ↓
                              Room (isSynced = true)
```

### Синхронизация при запуске

```
App Start → Check Auth → Load from Room → Display UI
                              ↓
                        SyncWorker (background)
                              ↓
                    ┌─────────┴──────────┐
                    ↓                    ↓
            Send Local Changes    Pull Remote Changes
                    ↓                    ↓
                    └─────────┬──────────┘
                              ↓
                      Resolve Conflicts
                              ↓
                        Update Room
                              ↓
                       UI Auto-Updates
```

## Заключение

Архитектура приложения обеспечивает:
- ✅ Оффлайн-работу
- ✅ Автоматическую синхронизацию
- ✅ Разрешение конфликтов
- ✅ Безопасность данных
- ✅ Масштабируемость
- ✅ Тестируемость
- ✅ Поддерживаемость
