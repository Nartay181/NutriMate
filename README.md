# NutriMate

NutriMate is an Android recipe discovery app. It loads real meals from TheMealDB, lets users search and filter the catalogue, view details, save Favorites locally, and keep their theme preference after restart.

## Features

- Home with a WorkManager-powered Recipe of the Day
- Recipes catalogue with search, categories, Loading, Error, Retry, and Empty states
- One reusable Coil-powered API recipe card
- One details route: `details/{mealId}`
- Room Favorites with notes, ratings, update, and delete operations
- DataStore-backed Light/Dark theme preference
- Material 3 UI with shared bottom navigation

## Architecture

```text
Compose screen
      ↓
ViewModel + StateFlow
      ↓
Repository layer
    ↙             ↘
Retrofit API   Room Database
      ↓
Coil images

WorkManager → Recipe of the Day → DataStore
DataStore → ThemeViewModel → Material 3 theme
```

The app follows MVVM. Retrofit and repositories provide API data, Room persists Favorites, DataStore persists user preferences, and WorkManager schedules the daily recipe task with a network constraint.

## Technologies

- Kotlin
- Jetpack Compose and Material 3
- MVVM, Coroutines, and StateFlow
- Navigation Compose
- Retrofit + Gson
- Coil
- Room + KSP
- DataStore Preferences
- WorkManager

## Screens

Home, Recipes, Recipe Details, Favorites, Profile, and Settings. Details hides the bottom bar and uses Back navigation for a focused reading experience.

## Team contributions

- Nartay Zhaksybay — app shell, navigation, Home, Settings, DataStore theme, WorkManager integration, and final integration.
- Alisher Dosmukhambet — TheMealDB API, Retrofit, search/filter states, Coil cards, and Recipe of the Day API work.
- Akzholtay Chamen — Room Favorites, Details, notes and ratings, and File Storage export/import.

## Requirements 10/11

Recipe of the Day is the advanced WorkManager feature: a unique periodic job runs every 24 hours when a network connection is available, calls TheMealDB `random.php`, and stores the result for Home. Favorites survive restarts through Room, and the selected theme survives through DataStore.

Final presentation screenshots should be placed in `screenshots/` and referenced here after the emulator walkthrough.

## Run the project

1. Open the project in Android Studio.
2. Allow Gradle sync to complete.
3. Start an Android emulator or connect a device.
4. Run the `app` configuration.

Terminal verification:

```powershell
.\gradlew.bat test
.\gradlew.bat assembleDebug
```
