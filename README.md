# Karakoram Trips

Karakoram Trips is a native Android app for planning trips in Gilgit-Baltistan. A traveller creates an account and keeps every trip (dates, budget, group size, notes) in one place. Travellers also share short road and weather notices.

Semester project for **Mobile Application Development (CS02310)**, BS Software Engineering, Fall 2026, The University of Lahore.

## Team

| Name | SAP ID |
|---|---|
| Salman Yaqoob | 70132110 |
| Ather Bilal | 70136572 |

Section: U. Instructor: Ma’am Mishal Firdous.

## Features

- Animated splash, sign up, login, password reset and logout with Firebase Authentication
- Add, view, edit and delete trips, saved in Cloud Firestore
- Search by title or place, filter by status, and sort by date, title or budget
- Home screen with the next trip, trip counts and place ideas with photos
- Travel notices shared live between users through the Realtime Database
- Profile in Firestore; dark mode and sort order saved on the phone
- Checks on every form, Toast messages, and a confirmation before every delete

## Screens

Splash, Login, Sign up, Home, Trips, Notices, Profile, Trip details, Add/Edit trip, Choose a place, Edit profile (11 in total: 7 activities plus 4 fragments inside `MainActivity`).

| Home | Trips | Trip details | Add trip |
|---|---|---|---|
| ![Home](screenshots/04-home.png) | ![Trips](screenshots/08-trips.png) | ![Details](screenshots/09-details.png) | ![Add](screenshots/06-add-filled.png) |

More are in [screenshots](screenshots).

## Lab coverage

| Lab | Where it is used |
|---|---|
| 1 and 2: Java | Model classes in `models/`; `ArrayList` and `HashMap` in `DestinationData` and `HomeFragment`; try-catch in `Validator`, `TripsFragment` and `NoticesFragment` |
| 3: First Android app | XML layouts in `res/layout`; `findViewById`, `setOnClickListener` and Toasts on every screen |
| 4: Images, Intents, lifecycle, wave UI | Local images (`logo`, `img_mountains`) and online photos with Glide (`UiUtils.loadPhoto`); `onResume` reload in `TripDetailActivity` and `HomeFragment`; wave header `bg_wave` on Login, Sign up, Home and Profile |
| 5: Splash, icon, Intent data, sign up and sign in | `SplashActivity`, `ic_launcher`, `LoginActivity`, `SignUpActivity`; the email goes from Login to Sign up with `putExtra()` and `getStringExtra()` |
| 6: Bottom navigation and fragments | `MainActivity` swaps `HomeFragment`, `TripsFragment`, `NoticesFragment` and `ProfileFragment` with the FragmentManager |
| 7: RecyclerView, ListView, ScrollView | `TripAdapter` with card items and click events; ListView in `DestinationsActivity`; ScrollView on forms and details |
| 8: Intent data and SharedPreferences | `Trip.putInto()` and `Trip.fromIntent()` pass the selected trip; `PrefsManager` saves dark mode, sort order and the last email |
| 9: Realtime Database | `NoticesFragment`: post, live list, delete your own |
| 10: Firestore setup and data | Trips are saved from the form and shown live with `addSnapshotListener()` in `TripsFragment` |
| 11: Firebase Authentication | `SignUpActivity`, `LoginActivity`, login check in `SplashActivity`, logout in `ProfileFragment`, profile at `users/{uid}` |
| 12: Firestore CRUD | Create and update in `AddEditTripActivity`, read in `TripsFragment`, delete with an AlertDialog in `TripDetailActivity`; `orderBy()` query for sorting |

## Database

| Where | Path | Fields |
|---|---|---|
| Firestore | `users/{uid}` | name, email, phone, city |
| Firestore | `users/{uid}/trips/{tripId}` | title, destination, notes, startDate, endDate, travellers, budget, status |
| Realtime Database | `notices/{noticeId}` | message, authorId, authorName, time |
| SharedPreferences | `settings` | dark_mode, sort_field, last_email |

The access rules are in [firebase](firebase): users can read and change only their own profile and trips, and can delete only their own notices.

## Tools

Android Studio, Java 17, XML layouts, Material Components, Glide 4.16, Firebase (Authentication, Cloud Firestore, Realtime Database), JUnit 4. Minimum Android version: 8.0 (API 26).

## Run the app

1. Follow [docs/FIREBASE-SETUP.md](docs/FIREBASE-SETUP.md) once, to connect your own Firebase project.
2. Open this folder in Android Studio and wait for the Gradle sync.
3. Pick an emulator or phone and press Run.

Run the unit tests with `.\gradlew.bat testDebugUnitTest`.

## Photo credits

Photos load from Wikimedia Commons.

| Place | Author | Licence |
|---|---|---|
| Hunza Valley | FaizanAhmad | CC BY-SA 3.0 |
| Attabad Lake | Peracha1 | CC BY-SA 4.0 |
| Fairy Meadows | Tahsin Anwar Ali | CC BY-SA 3.0 |
| Naltar Valley | Tipuabdul | CC BY-SA 3.0 |
| Deosai | Hunzagrapher | CC BY-SA 4.0 |
| Khunjerab Pass | Nain Malik | CC BY-SA 4.0 |
| Passu | Mehrunisa Reimoo | CC BY-SA 4.0 |
| Khaplu | Muhammad Ashar | CC BY-SA 3.0 |
