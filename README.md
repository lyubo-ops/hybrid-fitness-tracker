# Hybrid Fitness Tracker API

Spring Boot 3 REST API за силови и кардио тренировки, проследяване на макроси, аналитика на прогреса и записване за групови класове със защита при конкурентен достъп.

**Стек:** Java 21 · Spring Boot 3.4 · Spring Data JPA · PostgreSQL / H2 · MapStruct · Lombok · springdoc-openapi · JUnit 5 + Mockito

## Стартиране

```bash
# Вариант 1: PostgreSQL през Docker
docker compose up -d
mvn spring-boot:run

# Вариант 2: без Docker (H2 in-memory)
mvn spring-boot:run -Dspring-boot.run.profiles=h2

# Тестове (unit + integration, на H2)
mvn verify
```

Swagger UI: http://localhost:8080/swagger-ui.html

При първо стартиране се зареждат мускулни групи, 8 упражнения и каталог от 30 храни (DataSeeder).

## Модел на данните (10 таблици)

| Entity | Връзки |
| --- | --- |
| User | 1:N WorkoutSession, ClassBooking |
| WorkoutSession | M:1 User; 1:N StrengthSet, CardioLog |
| Exercise ↔ MuscleGroup | **M:N** (`exercise_muscle_groups`) |
| StrengthSet | M:1 WorkoutSession, M:1 Exercise |
| CardioLog | M:1 WorkoutSession |
| FitnessClass | 1:N ClassBooking, `@Version` |
| ClassBooking | M:1 User, M:1 FitnessClass |
| Food | каталог (стойности на 100 g) |
| FoodLogEntry | M:1 User, M:1 Food |

## Бизнес логика

- **Записване за клас** – `@Transactional` + `@Lock(PESSIMISTIC_WRITE)`; само един потребител може да вземе последното място. OPEN → FULL автоматично.
- **Отказ** – само повече от 2 часа преди началото; FULL → OPEN. Времето идва от инжектиран `Clock` (тестваемо).
- **Приключване на клас** – резервациите стават ATTENDED и всеки присъствал получава автоматична тренировка с кардио лог.
- **Калкулации** – обем, Epley 1RM, засичане на личен рекорд, темпо, скорост, пулсова зона от % от максималния пулс.
- **Макроси** – избираш храна от каталога, въвеждаш грамовете; дневен отчет за калории, протеин, въглехидрати и мазнини.

## Custom @Query заявки

`AnalyticsRepository` (брой тренировки, силов обем, кардио минути, минути в Зона 2, серии по мускулна група, прогрес по упражнение), `StrengthSetRepository.findPersonalBest`, `FitnessClassRepository.findAvailableClasses` / `findByIdWithLock`, `ExerciseRepository.search`, `FoodLogEntryRepository.sumMacrosForDay`.

## Основни endpoints

| Ресурс | Endpoints |
| --- | --- |
| Users | `POST /api/users`, `GET/PUT /api/users/{id}`, `GET /api/users/{id}/bookings` |
| Catalog | `/api/exercises` (CRUD, филтър `equipment`, `muscleGroupId`, `PUT /{id}/muscle-groups`), `/api/muscle-groups` |
| Workouts | `POST /api/workouts`, `GET /api/workouts?userId&from&to`, `GET /{id}`, `POST /{id}/strength-sets`, `POST /{id}/cardio-logs` |
| Analytics | `GET /api/analytics/summary`, `/muscle-groups`, `/exercise-progress` |
| Classes | `POST /api/classes`, `GET /available`, `POST /{id}/book`, `POST /{id}/complete`, `POST /api/bookings/{id}/cancel` |
| Nutrition | `GET /api/foods?category=`, `POST /api/nutrition/entries`, `DELETE /api/nutrition/entries/{id}`, `GET /api/nutrition/daily?userId&date` |

## Тестове

- Unit: `StrengthCalculatorTest`, `CardioCalculatorTest`, `MacroCalculatorTest`, `FitnessClassTest`, `BookingServiceTest`, `WorkoutServiceTest`
- Integration: `WorkoutAnalyticsFlowIntegrationTest` (бизнес сценарий end-to-end), `BookingConcurrencyIntegrationTest` (5 нишки за 1 място → точно 1×201 и 4×409), `GroupClassWorkflowIntegrationTest`, `NutritionFlowIntegrationTest`
