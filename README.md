# Bonafide Orders

Android app (Jetpack Compose, Hilt, Room, Firebase, clean architecture) for taking and tracking orders in the shop.

## What it does

| Area | Details |
|---|---|
| Orders | Pick items and quantities, place the order, add more items later for the same customer, update status (Pending / Processing / Completed / Cancelled) |
| Order slip | One PDF with a Customer copy and a Shop copy, shared or printed from the Android share sheet |
| Bowls | Admin adds big + small bowls as a batch (e.g. 150 + 150). Special Cake Bowl items use a big bowl, everything else a small bowl. Used / remaining and daily bowl sales are calculated from orders. When a batch is finished the admin adds a new one; history is kept. Cancelling an order returns its bowls |
| Reports | Daily / monthly / yearly: orders, revenue, average order, items sold, top and lowest item, bowls sold and remaining, per-hour / day / month breakdown, every order. Search and sort items (most or least sold), tap an item to see its orders, tap an order for full details |
| Export | Excel (.xlsx), PDF, image (.png), or email the PDF to the saved addresses |
| Roles | Admin and Support staff. The admin chooses, per staff member: take orders, add items, change status, cancel orders, see bowl stock, see reports. Changes apply instantly on the staff phone. Only the admin adds bowls |
| Offline first | Everything is saved on the phone (Room) first and uploaded to Firebase as soon as there is internet. New phones and reinstalls download everything back from Firebase |
| Notifications | Admin gets a push notification whenever staff takes an order |
| Daily email | Every night at 23:30 IST a Cloud Function emails the sales report (Gmail) to the addresses saved in Settings, even if the app was uninstalled. A phone-side reminder is the backup |
| Logout | Syncs pending data first, and warns if something could not be uploaded |
| UI | English and Hindi (Settings -> Language), light / dark / system theme, responsive layouts for phones and tablets, scrollable screens |

## One-time setup

### 1. Firebase project
1. Create a project at https://console.firebase.google.com.
2. Add an Android app with package name `com.bonafide.orders`, download `google-services.json` and put it in `app/` (next to `app/build.gradle.kts`).
3. Authentication -> Sign-in method -> enable **Email/Password**.
4. Firestore Database -> create (production mode). Pick a region near you (e.g. `asia-south1`).
5. Publish the rules in `firebase/firestore.rules` (Firestore -> Rules, or via the Firebase CLI below).

### 2. Create the first admin (once, by hand)
1. Authentication -> Users -> **Add user** (your email + password). Copy the **User UID**.
2. Firestore -> start collection `users` -> document ID = that UID, fields:
   - `name` (string): your name
   - `email` (string): same email
   - `role` (string): `ADMIN`
   - `active` (boolean): `true`

After that, add staff from the app: Settings -> Manage support staff -> Add staff.

### 3. Cloud Functions (admin push + daily Gmail)
Needs the Firebase **Blaze** (pay-as-you-go) plan; for one shop the usage is normally within the free allowance.

```bash
npm install -g firebase-tools
firebase login
cd firebase
firebase use --add                       # choose your project
cd functions && npm install && cd ..
firebase functions:secrets:set GMAIL_USER            # the Gmail address that sends the report
firebase functions:secrets:set GMAIL_APP_PASSWORD    # a Gmail "App password" (Google Account -> Security -> 2-Step Verification -> App passwords)
firebase deploy --only functions,firestore:rules
```

Then in the app: Settings -> Daily report emails -> add the recipient address(es).

### 4. Build the app
Open the project in Android Studio (Ladybug or newer), let Gradle sync, run on a device.
If you installed the Phase 1 build earlier, **uninstall it first** (the local database changed).

## Project layout

```
app/src/main/java/com/bonafide/orders/
  domain/         models (enums, sealed classes), repository interfaces, use cases, report builder
  data/local/     Room entities, DAOs, database
  data/remote/    Firestore sync, Firebase auth, staff management
  data/sync/      WorkManager workers, scheduler, push notifications
  data/export/    Excel, PDF, image and slip writers
  presentation/   Compose screens + ViewModels (login, orders, new order, bowls, reports, staff, settings)
firebase/         Cloud Functions, Firestore rules, firebase.json
```

## Things to know

- **Order numbers** restart every day. If two phones take an order while both are offline they can get the same number; the orders themselves never clash (each has a unique id).
- **Bowl stock** is checked on the phone taking the order. Two offline phones can both use the last bowl; the next sync shows the true remaining count.
- **Edits on two phones at once**: the most recent change wins.
- Export files use English labels so they read the same on every device.
- Menu items and prices are loaded from the printed menu on first launch (`data/repository/MenuSeed.kt`). To change prices, edit that file (a menu editor can be added later).
