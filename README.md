# Inside -  know what's in your skincare

Inside is an Android app that reads the ingredient list on a skincare product and checks it against your skin type. You can save products into a morning and an evening routine, and the app warns you when two of them shouldn't be used together. It also reminds you before an opened product expires.

## Tech stack

App: Kotlin, Jetpack Compose, Material 3, MVVM, Room, Retrofit, Firebase Authentication, ML Kit Text Recognition, WorkManager.

Server: Ktor (Kotlin).

## Project structure

- `inside-app/`: the Android app
- `inside-server/`: the Ktor backend, with the ingredient database and the analysis logic

## Status

Work in progress.
