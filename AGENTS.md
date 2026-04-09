# Repository Guidelines

## Project Structure & Module Organization
This repository is a single-module Android app built with Kotlin, Gradle Kotlin DSL, and Jetpack Compose. Main code lives in `app/src/main/java/com/example/myapplication1`, with responsibilities split by package: `data/` for persistence, `service/` for accessibility and foreground services, `utils/` for swipe logic, and `ui/theme/` for Compose theming. Resources and XML configs are in `app/src/main/res` and `app/src/main/res/xml`. Local JVM tests live in `app/src/test`, and device or emulator tests live in `app/src/androidTest`. Ignore generated output under `app/build/`, `.gradle/`, and `.kotlin/`.

## Build, Test, and Development Commands
Run commands from the repository root using the Gradle wrapper:

- `./gradlew assembleDebug` or `gradlew.bat assembleDebug` — build the debug APK.
- `./gradlew installDebug` — install the app on a connected device or emulator.
- `./gradlew testDebugUnitTest` — run local JUnit tests in `app/src/test`.
- `./gradlew connectedDebugAndroidTest` — run instrumentation and Compose UI tests.
- `./gradlew lint` — check Android lint issues before opening a PR.

## Coding Style & Naming Conventions
Follow Kotlin official style (`kotlin.code.style=official`): use 4-space indentation, trailing commas where helpful, and expression-bodied functions only when they stay readable. Use `PascalCase` for classes and composables, `camelCase` for functions and properties, and `UPPER_SNAKE_CASE` for constants. Keep package names lowercase. Prefer small, focused files and place new logic in the closest existing package instead of expanding `MainActivity.kt` further.

## Testing Guidelines
Use JUnit4 for unit tests and AndroidX test libraries for instrumentation coverage. Name unit tests after the target class, such as `SwipeManagerTest`, and use method names like `validateIntervalSettings_returnsError_whenMaxIsLessThanMin`. Put pure logic in unit tests first; reserve `androidTest` for UI flows, service behavior, and platform integration. There is no formal coverage gate yet, but new features should include at least one relevant test.

## Commit & Pull Request Guidelines
Git history is not available in this checkout, so use short, imperative commit subjects with a clear scope, for example `feat: add swipe interval validation` or `fix: guard notification permission request`. Keep commits focused. Pull requests should include a concise summary, test notes, related issue links, and screenshots or recordings for UI changes.

## Security & Configuration Tips
Do not commit `local.properties` or machine-specific SDK paths. Review permission and accessibility-related changes carefully, especially edits to `AndroidManifest.xml` and `res/xml/accessibility_service_config.xml`, because they directly affect app behavior and review risk.
