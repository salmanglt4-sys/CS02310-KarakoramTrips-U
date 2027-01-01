# Connect your own Firebase project

The project ships with a placeholder `app/google-services.json`. With the placeholder, the app only works with the Firebase emulators on a PC. Do these steps once to use real Firebase.

1. Open https://console.firebase.google.com and create a project. Google Analytics is not needed.
2. Click the Android icon to add an app. Enter the package name exactly: `pk.karakoram.trips`
3. **Authentication**: Get started, then Sign-in method, then turn on **Email/Password**.
4. **Firestore Database**: Create database, in production mode. Open the Rules tab, paste everything from `firebase/firestore.rules`, and Publish.
5. **Realtime Database**: Create database, in locked mode. Open the Rules tab, paste everything from `firebase/database.rules.json`, and Publish.
6. Go to Project settings, then Your apps, and download `google-services.json`. Do this **after** step 5, so the file contains the Realtime Database address (`firebase_url`).
7. Replace `app/google-services.json` with your file, then use **File > Sync Project with Gradle Files** and run the app.

`app/build.gradle` sees that the placeholder is gone and switches the app to real Firebase. There is nothing else to change.

## If something fails

| What you see | Usual cause |
|---|---|
| "Something went wrong" when signing up | Email/Password is not turned on (step 3) |
| "Could not load everything" on Trips | Firestore rules were not published (step 4) |
| Notices keep loading | `firebase_url` is missing from the file. Download it again (step 6) |
| Gradle: "No matching client found" | The package name in Firebase is not `pk.karakoram.trips` (step 2) |

## Using the emulators instead (no Firebase project)

Put the placeholder file back, install `firebase-tools`, and run this in the `firebase` folder:

```powershell
firebase emulators:start --project demo-karakoram-trips
```

Data in the emulators is deleted when you stop them.
