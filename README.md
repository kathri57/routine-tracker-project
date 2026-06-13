# Routine Tracker

Routine Tracker is an Android time management application developed for the PBD 2026 course project. The app allows users to create and manage scheduled routines, receive notifications before routine periods, track whether routines were completed or missed, and receive contextual recommendations based on weather data and ambient light sensing.

The project was developed iteratively through three milestones, starting from a basic routine scheduling app and evolving into an MVVM-based Android application with Room database, WorkManager, Jetpack Compose, sensor usage, and remote API integration.

## Features

### Routine Management

Users can create, edit, view, and delete routines. Each routine contains:

* Routine name
* Routine type: Study, Exercise, or Socialise
* Start and end time
* Active days of the week
* Notification enabled status

The app validates routine input before saving. The end time must be greater than the start time, and at least one active day must be selected.

### Routine List

The main routine list shows all saved routines. Each item displays the routine information and the last execution status, showing whether the latest routine instance was completed, missed, or has no history yet.

In the final version, `RoutineListFragment` is implemented using Jetpack Compose and displays routines with `LazyColumn`.

### Routine Details

The routine details screen displays all information about a selected routine, including:

* Name
* Type
* Time interval
* Active days
* Notification status
* Execution history
* Current routine recommendation

The execution history is shown as a scrollable list of previous routine instances with their completion status.

### Settings

The app contains a settings screen implemented with `PreferenceFragmentCompat`. It allows the user to:

* Enable or disable routine notifications globally
* Set notification advance time in minutes
* Set the city used for weather-based recommendations
* Reset the app by deleting all routines and clearing settings

If no city is provided, the default location is `Ljubljana, Slovenia`.

### Notifications

Routine notifications are scheduled with `AlarmManager`. Each routine can trigger a notification before its start time, depending on:

* Per-routine notification setting
* Global notification setting
* Notification advance time from settings

Clicking a notification opens the routine details screen for the corresponding routine.

Notifications are rescheduled when routines are created, updated, deleted, or when notification settings change. `BootReceiver` is used to reschedule notifications after device reboot.

### Routine Execution Tracking

The app tracks whether routines were completed or missed.

The logic is based on app usage during the routine period. `MainActivity` stores:

* `lastForegroundTime`
* `lastBackgroundTime`

`RoutineEvaluationWorker` runs periodically using WorkManager and checks whether the app was used during a scheduled routine interval. If the app usage interval overlaps with the routine interval, the routine is marked as completed. If the routine interval has passed and no execution record exists, it is marked as missed.

The user can also manually trigger execution checking from the routine list screen.

### Weather and Light-Based Recommendations

The app generates routine recommendations using:

* OpenWeather API
* Ambient light sensor
* Routine type

Weather data is fetched with Retrofit and mapped into a simplified `WeatherData` model containing temperature and weather conditions.

Ambient light is read using `SensorManager` through `LightSensorReader`, which reads one light sensor value in lux and then unregisters the listener.

Recommendation logic:

* Study routine:

  * If light is below 50 lux or above 500 lux: suggest adjusting the light.
  * Otherwise: suggest productive studying.
* Exercise routine:

  * If temperature is below 5°C or above 30°C: suggest indoor exercise.
  * Otherwise: suggest outdoor exercise.
* Socialise routine:

  * If weather is Rain or Snow: suggest an indoor event.
  * Otherwise: suggest organizing a picnic.

Recommendations are shown in routine details and also used as notification text.

## Architecture

The final version of the app follows the MVVM architecture pattern.

Fragments do not access the database, API, or sensors directly. Instead, they communicate with ViewModels, and ViewModels use the Repository layer.

### Main Architectural Layers

* UI layer:

  * `MainActivity`
  * `RoutineListFragment`
  * `RoutineDetailsFragment`
  * `AddEditRoutineFragment`
  * `SettingsFragment`
* ViewModel layer:

  * `RoutineListViewModel`
  * `RoutineDetailViewModel`
  * `RoutineViewModelFactory`
* Repository layer:

  * `RoutineRepository`
* Data layer:

  * `RoutinesDatabase`
  * `RoutineDao`
  * `Routine`
  * `RoutineExecution`
* Remote API layer:

  * `RestAPI`
  * `RetrofitInstance`
  * `WeatherResponse`
  * `WeatherData`
* Sensor layer:

  * `LightSensorReader`
* Background and notification utilities:

  * `RoutineEvaluationWorker`
  * `NotificationScheduler`
  * `NotificationReceiver`
  * `BootReceiver`

## Data Model

### Routine

`Routine` is the main Room entity representing a saved routine. It stores static routine information such as name, type, time interval, active days, and notification settings.

### RoutineExecution

`RoutineExecution` stores routine execution history. Each record belongs to one routine and stores the execution date and whether the routine was completed or missed.

This separation keeps routine definition data separate from dynamic execution history.

### RoutineContext

`RoutineContext` groups together:

* Routine information
* Weather data
* Ambient light value
* Generated recommendation

It is used to pass recommendation-related data between the repository, ViewModel, notification receiver, and UI.

## Database

The app uses Room database.

Main database components:

* `RoutinesDatabase`
  Singleton Room database class that provides access to `RoutineDao`.

* `RoutineDao`
  Defines database operations for routines and execution history, including insert, update, delete, and query methods.

* `RoutineRepository`
  Handles all data operations and acts as the single source of data access for ViewModels and background components.

The app uses Kotlin Flow and LiveData where needed so the UI can update automatically when database data changes.

## Background Processing

The app uses both `AlarmManager` and `WorkManager`.

* `AlarmManager` is used for routine reminder notifications.
* `WorkManager` is used for periodic and one-time routine execution evaluation.
* `BootReceiver` reschedules routine notifications after device reboot.
* `NotificationReceiver` builds and displays routine reminder notifications.

## Navigation

The app uses Android Navigation Component.

Navigation is handled through:

* `NavHostFragment`
* `NavController`
* Navigation drawer items

The app does not use manual fragment transactions for screen changes.

## UI Implementation

The project uses a combination of XML layouts, View Binding, RecyclerView, and Jetpack Compose.

* `RoutineListFragment` uses Jetpack Compose and `LazyColumn`.
* Other fragments use XML layouts with View Binding.
* Execution history is displayed using a traditional RecyclerView adapter.
* The app does not use `findViewById`.

## Technologies Used

* Kotlin
* Android SDK
* AndroidX
* AppCompat
* Navigation Component
* View Binding
* Room Database
* ViewModel
* LiveData / Kotlin Flow
* Coroutines
* WorkManager
* AlarmManager
* SharedPreferences
* PreferenceFragmentCompat
* Jetpack Compose
* Retrofit
* OkHttp
* Gson
* OpenWeather API
* Android SensorManager

## Project Requirements

The app targets API version 36 and uses the package name:

```text
si.uni_lj.fri.pbd.routinetracker
```

The project uses Gradle Kotlin build files:

```text
build.gradle.kts
```

## Permissions

The app declares and requests the required Android permissions for notifications, boot handling, internet access, and sensor/API-related functionality where needed.

Relevant functionality includes:

* Showing routine notifications
* Rescheduling alarms after reboot
* Accessing the internet for weather data
* Reading ambient light sensor values

## How to Build and Run

1. Clone the repository.

```bash
git clone <repository-url>
```

2. Open the project in Android Studio.

3. Make sure the project uses the required Android SDK version.

4. Sync Gradle.

5. Build the project.

```bash
./gradlew build
```

6. Run the app on an emulator or physical Android device.

## OpenWeather API

The app uses OpenWeather API to fetch current weather data for the city selected in settings.

The weather response is mapped into the `WeatherData` class, which contains:

* `temperature`
* `conditions`

If no city is configured by the user, the app uses:

```text
Ljubljana, Slovenia
```

## Milestones

### Milestone 1

The first milestone implemented the basic app structure:

* One `MainActivity`
* Routine list screen
* Routine details screen
* Add/edit routine screen
* Settings screen
* SQLite-based local storage
* SharedPreferences
* AlarmManager notifications
* Navigation drawer
* View Binding

### Milestone 2

The second milestone introduced modern Android architecture and execution tracking:

* Room database
* Repository pattern
* ViewModels
* LiveData / Flow
* Routine execution history
* Last execution status in routine list
* WorkManager-based routine evaluation
* Foreground/background app usage tracking

### Milestone 3

The third milestone added contextual recommendations and Compose UI:

* Jetpack Compose for `RoutineListFragment`
* Retrofit integration with OpenWeather API
* Ambient light sensing with `SensorManager`
* Routine recommendation generation
* Recommendation display in routine details
* Recommendation text in notifications

## Notes

All comments, class names, variable names, and project files are written in English. The project is anonymous and does not contain personal identifying information in the source code.
