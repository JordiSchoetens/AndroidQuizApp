# KWIZZ

KWIZZ is an Android quiz app built with Kotlin, Room, and Navigation. It lets you manage your own questions, fetch random trivia questions from OpenTDB, and take a simple quiz based on the stored question bank.

## Features

- Home screen with a button to start the quiz.
- Question manager where you can add, edit, and delete questions.
- Random question import from the OpenTDB API.
- Quiz screen that shows questions one at a time and checks your answer.
- Local persistence with Room so questions stay saved on the device.
- Notification support when a quiz starts.

## Tech Stack

- Kotlin
- Android SDK
- Fragments and Navigation Component
- Room database
- Retrofit and Moshi
- RecyclerView

## How It Works

The app starts on a home screen. From there you can open the quiz directly or go to the questions screen to build your own question set. The questions screen also supports loading random trivia from the internet and storing extra items locally for later use.

When the quiz starts, the app picks a random saved question, lets you type an answer, and tells you whether it is correct. You can move to the next question or end the quiz and return to the home screen.

## Running the Project

1. Open the project in Android Studio.
2. Sync Gradle and let dependencies download.
3. Run the app on an emulator or Android device with internet access for trivia fetching.

## Notes

- The app uses a local Room database, so user-created questions are stored on the device.
- Random questions are fetched from OpenTDB when available, and the app caches extra questions locally.
- Notifications require the Android 13+ notification permission at runtime.