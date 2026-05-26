# Repository Guidelines

## Project Structure & Module Organization
This repository is a single-module Android app in [`app/`](/Users/mehmetalioyur/AndroidStudioProjects/RecipeApp/app). Kotlin source lives under `app/src/main/java/com/mehmetalioyur/recipeapp`, organized by responsibility: `ui/` for screens and adapters, `data/` for Room and network access, `repository/` for data orchestration, `di/` for Hilt modules, `model/` for API and database models, and `util/` for shared helpers. XML layouts, drawables, navigation, fonts, and raw animations live in `app/src/main/res`. Room schemas are exported to `app/schemas/`. Shared Gradle constants are kept in `buildSrc/`.

## Build, Test, and Development Commands
Use the Gradle wrapper from the repo root:

- `bash ./gradlew assembleDevDebug` builds the default development APK.
- `bash ./gradlew testDevDebugUnitTest` runs local JVM unit tests in `app/src/test`.
- `bash ./gradlew connectedDevDebugAndroidTest` runs instrumentation tests in `app/src/androidTest` on a device or emulator.
- `bash ./gradlew lintDevDebug` runs Android lint for the dev debug variant.
- `bash ./gradlew clean` clears build outputs when Gradle state gets stale.

The app defines `dev`, `pilot`, and `prod` product flavors in `app/build.gradle.kts`.

## Coding Style & Naming Conventions
Follow standard Kotlin style with 4-space indentation and one top-level class per file. Use `PascalCase` for classes (`OverviewFragment`), `camelCase` for functions and properties, and `UPPER_SNAKE_CASE` for constants. Keep package names lowercase. Name UI classes by role, such as `RecipeFragment`, `SavedViewModel`, and `MealListRecyclerAdapter`. Prefer descriptive resource names like `fragment_overview.xml` and `row_meal.xml`.

No dedicated formatter or linter is configured in the repo, so match the surrounding code and keep imports, nullability handling, and Hilt annotations consistent.

## Testing Guidelines
Unit tests use JUnit under `app/src/test`; instrumentation tests use AndroidX JUnit and Espresso under `app/src/androidTest`. Name tests after the behavior they verify, for example `searchMealWithName_returnsMeals()`. Add or update tests when changing repository logic, Room behavior, or navigation-critical UI flows.

## Commit & Pull Request Guidelines
Recent commits use short, imperative subjects such as `update dependencies` and `add app icon`. Keep commits focused and use the same style: concise, lowercase, and action-oriented. Pull requests should include a short summary, testing notes, and screenshots for UI changes. Link the relevant issue or task when one exists.
