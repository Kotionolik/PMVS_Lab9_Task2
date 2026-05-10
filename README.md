# Compound Interest Calculator – Compose Multiplatform

Кроссплатформенный калькулятор сложных процентов с графиками роста капитала. Единая кодовая база для Android, Desktop (JVM) и Web (Wasm/JS).  
Поддерживает несколько частот капитализации, историю вычислений и мультиязычный интерфейс.

[![Build Status](https://github.com/username/PMVS_Lab9_Task2/actions/workflows/build.yml/badge.svg)](https://github.com/Kotionolik/PMVS_Lab9_Task2/actions)

---

## Возможности

- **Расчёт сложного процента** – ежемесячная, ежеквартальная или ежегодная капитализация.
- **Интерактивный график** – анимированная кривая роста капитала по годам.
- **История** – сохранение до 50 последних вычислений с возможностью очистки.
- **Локализация** – английский, русский, китайский языки.
- **Валидация** – понятные сообщения об ошибках на всех языках.
- **Адаптивный UI** – Material 3, тёмная тема, поддержка разных размеров экрана.

---

## 🛠️ Технологии

- **Язык**: Kotlin
- **UI**: Compose Multiplatform (Material 3)
- **Архитектура**: MVVM (ViewModel + StateFlow)
- **Анимации**: Compose Animation (AnimatedVisibility, Animatable)
- **Хранение**: In-memory репозиторий (с возможностью замены на персистентный)
- **Тестирование**: kotlin.test, Mokkery (моки), JUnit
- **Сборка**: Gradle, GitHub Actions

---

## Основные модули общего кода:
- `data` – модель `CalculationRecord` и `CalculationRepository`
- `i18n` – мультиязычная поддержка через `StringProvider`
- `logic` – `CalculatorEngine`, валидация, модель результатов
- `ui` – Compose-экраны (`App`, `CalculatorTab`, `ChartTab`, `HistoryTab`, `SettingsTab`), `CalculatorViewModel`, `GrowthChart`

---

## Запуск

### Android

```shell
./gradlew :composeApp:assembleDebug        # macOS/Linux
.\gradlew.bat :composeApp:assembleDebug    # Windows
```

### Desktop
```shell
./gradlew :composeApp:run                 # macOS/Linux
.\gradlew.bat :composeApp:run             # Windows
```

### Web
```shell
./gradlew :composeApp:wasmJsBrowserDevelopmentRun   # macOS/Linux
.\gradlew.bat :composeApp:wasmJsBrowserDevelopmentRun # Windows
```

---

## Тестирование

```shell
./gradlew :composeApp:jvmTest
```


В проекте представлены:

- Модульные тесты – CalculatorEngineTest, CalculatorViewModelTest, CalculatorWidgetTest

- Интеграционные тесты – CalculatorIntegrationTest (репозиторий, ViewModel, сквозные сценарии)