# Viva guide

Every member must be able to explain the code. Read the file named in each answer while you study it.

## The path through the app

1. `SplashActivity` asks Firebase whether a user is logged in. Yes opens `MainActivity`, no opens `LoginActivity`.
2. `MainActivity` holds the bottom bar. Each tab replaces the fragment inside `fragmentContainer`.
3. `TripsFragment` listens to Firestore and gives the list to `TripAdapter`.
4. Tapping a card opens `TripDetailActivity` with the trip inside the Intent.
5. Edit opens `AddEditTripActivity` with the same trip. The plus button opens it with no trip.

## Questions to expect

**How does one screen do both add and edit?**
`AddEditTripActivity` looks for an `id` in the Intent. With no id it calls `trips().add(trip)`. With an id it fills the form and calls `trips().document(id).set(trip)`.

**How does the list update by itself?**
`addSnapshotListener()` keeps a connection open. Firestore calls `onTrips()` at the start and after every change. We start listening in `onStart()` and stop in `onStop()`, so nothing runs in the background.

**Why does `Trip` have an empty constructor?**
`document.toObject(Trip.class)` first makes an empty object, then calls the setters with the document's values.

**What does the ViewHolder do?**
It keeps the views of one card. RecyclerView reuses cards while scrolling, so `findViewById` does not run again for each trip.

**RecyclerView or ListView?**
We use both. RecyclerView needs a ViewHolder and a layout manager, and suits long lists. The ListView in `DestinationsActivity` uses a simple `ArrayAdapter` for eight fixed places.

**Why are dates saved as text like 2027-05-01?**
In year-month-day order, sorting the text also sorts the dates, so `orderBy("startDate")` works.

**Where are search, filter and sort done?**
Sort is a Firestore query (`orderBy`). Search and the status filter run on the phone in `applyFilter()`, because Firestore cannot search for part of a word.

**Firestore or Realtime Database?**
Firestore stores documents in collections and suits trips and profiles. The Realtime Database is one JSON tree and suits the small, fast-changing notice list.

**How is each user's data kept private?**
Trips are stored under `users/{uid}`. The rules in `firebase/firestore.rules` allow access only when the logged-in user's id matches that uid.

**What is in SharedPreferences?**
Dark mode, the sort order and the last email. Never the password: Firebase keeps the login session itself.

**What happens with no internet?**
`UiUtils.checkOnline()` shows a Toast before any save or delete. Without it, Firebase would wait silently.

**Where is try-catch used?**
In `Validator` for bad numbers and dates, and where documents are turned into objects, so one damaged document cannot crash the list. Firebase calls run in the background, so their errors arrive in `addOnFailureListener` instead.

**Why check `getView() != null` in the fragments?**
Firebase answers later. The user may already have opened another tab, and the old fragment has no views left to update.

## Try these changes before the viva

- Add a new field to a trip, such as transport. You will touch `Trip`, the form layout, `AddEditTripActivity` and `TripDetailActivity`.
- Add a ninth place in `DestinationData`.
- Change the colours in `values/colors.xml`.
