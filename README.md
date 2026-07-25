# Student Portal App — CAT 3

Complete Android Studio project meeting the Student Portal spec exactly.

## How to open and run
1. Open Android Studio → **File → Open** → select this `StudentPortal` folder.
2. Let Gradle sync. If prompted about the Gradle wrapper, choose "Use local Gradle distribution" or let Android Studio download Gradle 8.2+.
3. Run on an AVD emulator (API 24+) or a connected phone with USB debugging on.

## Requirement checklist (all met)
| Requirement | Where |
|---|---|
| Login: exactly 6 views (1 ImageView, 3 EditText, 2 Buttons) | `res/layout/activity_login.xml` |
| Home: exactly 3 views (2 TextView, 1 ImageView w/ background color) | `res/layout/fragment_home.xml` |
| Register: exactly 5 views (1 TextView, 3 EditText incl. numeric age, 1 Button) | `res/layout/fragment_register.xml` |
| Courses: exactly 2 views (1 TextView, 1 ListView, 6 sample rows) | `res/layout/fragment_courses.xml` + `CoursesFragment.java` |
| BottomNavigationView with Home / Register / Courses | `activity_main.xml` + `res/menu/bottom_nav_menu.xml` |
| Options menu with Settings / Logout in top app bar | `res/menu/top_app_bar_menu.xml` + `MainActivity.onCreateOptionsMenu` |
| Images in res/drawable | `school_logo.png`, `campus_building.jpg`, `ic_launcher_zetech.png` (real Zetech assets) |
| Layouts in res/layout, menus in res/menu | as above |
| Transition files in res/anim | `fade_in.xml`, `fade_out.xml`, `slide_in_right.xml` |
| Functional buttons | Submit validates + opens portal; Cancel clears fields; Register validates + Toast; Logout returns to login |

## App flow
LoginActivity (launcher) → validate 3 fields → MainActivity → BottomNavigationView swaps
HomeFragment / RegisterFragment / CoursesFragment in a FrameLayout container.
Options menu: Settings (Toast), Logout (back to LoginActivity).

## Oral defense — answers you must own
- **Why LinearLayout (vertical)?** Stacks children in one column top-to-bottom; simplest correct
  container for form-style screens. `orientation="vertical"` is the key attribute.
- **Activity vs Fragment?** An Activity is a full screen with its own lifecycle and manifest entry;
  a Fragment is a reusable UI portion hosted *inside* an Activity. Login is an Activity (standalone
  entry point); Home/Register/Courses are Fragments because they share one host screen and one
  bottom navigation bar.
- **How does the bottom navigation switch screens?** `setOnItemSelectedListener` checks the tapped
  menu item ID and calls a `FragmentTransaction.replace()` on the `fragment_container` FrameLayout.
- **How does the options menu appear?** `onCreateOptionsMenu` inflates `top_app_bar_menu.xml`;
  `onOptionsItemSelected` handles taps by ID.
- **Why inputType matters?** `textPassword` masks input; `textEmailAddress` gives an email keyboard;
  `number` restricts age to digits — validation at the keyboard level.
- **What is a vector drawable?** XML-defined scalable graphics (paths), resolution-independent,
  stored in `res/drawable/` — no need for multiple density PNGs.
- **What does res/anim hold?** View/window animation XML (alpha, translate). Applied via
  `setCustomAnimations()` on fragment transactions and `overridePendingTransition()` between activities.
- **Why strings.xml / colors.xml?** Externalized resources: single source of truth, enables
  translation and consistent theming; hardcoded strings/colors are flagged by lint.


## Functional layer (SQLite)

The app is an **administrator portal**: a member of staff signs in and manages
student records. Data persists via `DatabaseHelper.kt` (extends
`SQLiteOpenHelper`), database file `student_portal.db`, version 3, two tables:

- `users` — id, name, email (UNIQUE), password  (administrator accounts)
- `students` — id, full_name, course, age        (the student registry)

**Login (administrator):** validates name, email format (`Patterns.EMAIL_ADDRESS`)
and a 4-character minimum password. If the email has no account, an administrator
account is created (first-run sign up); if it exists, the password is verified
against the database. A wrong password is rejected with an inline `setError`.
The signed-in admin name is stored in SharedPreferences.

**Register:** the administrator enters a student's full name, course and age
(validated to 16–100), inserted via `ContentValues` + `db.insert()`.

**Home:** the administrator's overview — greets the signed-in admin, shows the
total number of student records, and lists the three most recent registrations.
Refreshed in `onResume()` so it updates as soon as you return from the Register
tab. No extra views were added; the two existing TextViews are populated at runtime.

**Courses:** the department catalogue students can be enrolled into, with a custom
row layout (`list_item_course.xml`); rows are tappable.

**Logout:** clears SharedPreferences and returns to Login with
`FLAG_ACTIVITY_CLEAR_TASK` so the back button cannot re-enter the portal.

### Demo script for the presentation
1. Launch → enter admin name / email / password → Submit (account created).
2. Register tab → add a student → Toast confirms the save.
3. Home tab → record count increased, student appears under recent registrations.
4. Courses tab → tap a course → confirmation Toast.
5. Overflow menu → Logout → back at Login.
6. Log in again with the **same email and a wrong password** → rejected.
   Then the correct password → straight in, and the student records are still
   there. This proves real persistence.

### Extra oral-defense answers
- **Why SQLiteOpenHelper?** It manages creating and versioning the database file.
  `onCreate()` runs once on first launch; `onUpgrade()` handles schema changes.
- **Why is DATABASE_VERSION 3?** The schema was revised during development. Bumping
  the version triggers `onUpgrade()`, which rebuilds the tables — without it, devices
  holding the older schema would crash on a missing column.
- **Why ContentValues instead of raw SQL strings?** It parameterises the insert,
  avoiding SQL injection and manual string escaping.
- **Why `?` placeholders in `db.query()`?** Same reason — user input is bound as
  arguments, never concatenated into the SQL.
- **Why SharedPreferences for the session but SQLite for the data?** SharedPreferences
  is a lightweight key-value store suited to a single session flag; SQLite is for
  structured, queryable, multi-row records.
- **Why refresh in `onResume()` not `onCreateView()`?** `onResume()` fires every time
  the tab becomes visible, so the totals are never stale.
- **Known limitation (say this before you are asked):** passwords are stored as
  plain text. In production they would be salted and hashed; left plain here to keep
  the coursework scope on layouts and navigation.

## Branding assets

Real Zetech University assets replace the earlier placeholder vectors:

- `res/drawable/school_logo.png` — official shield + wordmark, converted from JPEG
  to PNG with the white background keyed out to transparency so it sits cleanly on
  the light login background. Displayed with `adjustViewBounds` + `fitCenter` so the
  portrait artwork is never squashed.
- `res/drawable/campus_building.jpg` — main campus photograph, shown on the Home
  dashboard with `scaleType="centerCrop"` so the 2:1 photo fills its 200dp container
  without distortion.
- `res/drawable/ic_launcher_zetech.png` — square launcher icon cropped from the
  shield only, since the full wordmark is too wide to read at icon size.

Colour palette sampled from the official logo: navy `#0A2240` primary,
`#061729` dark variant, `#C8A227` gold accent. School name and motto now read
"Zetech University" and "Inventing the future."

**Note on the drawable folder:** the original vector `.xml` placeholders were deleted,
not kept alongside. Android does not allow `school_logo.png` and `school_logo.xml`
to coexist in `res/drawable/` — same resource name, duplicate resource build error.

**If asked why PNG for the logo but JPEG for the photo:** PNG supports an alpha
channel, needed for the transparent logo background; JPEG compresses photographs
far better and the campus image needs no transparency.


## Note on framing

The app is presented as an administrator portal. The two screen headers the brief
fixes by name are unchanged — "New Student Registration" on the Register screen and
"Available Department Courses" on the Courses screen — since those are quoted
requirements. Only the surrounding field hints, app name and dashboard content were
reframed, so no marked requirement is affected.


## Course dropdown on the Registration screen

The Enrolled Course field is an `AutoCompleteTextView` backed by
`CourseCatalogue.COURSES`, so the administrator taps the field and picks from the
department catalogue instead of typing it.

**Why AutoCompleteTextView and not Spinner?** The brief requires the Registration
screen to hold exactly five views, three of them `EditText`. `AutoCompleteTextView`
*extends* `EditText`, so the view type and the required count are both preserved
while still giving a dropdown. A `Spinner` is not an `EditText` subclass and would
have broken the stated requirement.

**How it works:**
- `ArrayAdapter` supplies the catalogue, rendered with `list_item_dropdown.xml`.
- `setOnClickListener` / `setOnFocusChangeListener` call `showDropDown()` so the
  full list appears on tap, making it behave like a picker rather than waiting for
  typed characters.
- On submit, the entry is checked against the catalogue with `equalsIgnoreCase`
  and normalised to the catalogue's exact spelling, so free-typed or
  mis-capitalised values cannot reach the database.
- After a successful save the field is cleared with `setText("", false)` — the
  `false` flag skips re-filtering, which would otherwise reopen the dropdown.

`CourseCatalogue.kt` is the single source of truth shared by this dropdown and
the Courses screen, so the two lists can never drift apart.

**Likely oral question — "is that still an EditText?"** Yes: `AutoCompleteTextView`
inherits from `EditText`, which inherits from `TextView`. It accepts typed input
like any EditText and adds adapter-driven suggestions on top.


## Kotlin conversion

The app is written in Kotlin. Sources live in `app/src/main/kotlin/`, registered
via a `sourceSets` block in `app/build.gradle`. The Kotlin Android plugin
(1.9.24) is applied at project and module level, with `jvmTarget = '17'` to match
`compileOptions`.

**View Binding replaces findViewById.** `buildFeatures { viewBinding true }`
generates a binding class per layout — `activity_login.xml` becomes
`ActivityLoginBinding` — exposing each view as a property already cast to the
correct type. `android:id="@+id/textfield_name"` becomes `binding.textfieldName`:
underscores are dropped and the name is camel-cased.

**Kotlin features used, and why — likely oral questions:**
- `object CourseCatalogue` — a singleton. One instance, created on first use,
  no constructor needed. Replaces a Java class of static finals.
- `companion object` — holds members shared by all instances of a class, which is
  Kotlin's equivalent of Java's `static`.
- `lateinit var` — a non-null property initialised after the constructor, used for
  `binding` and `db` because they are set up in `onCreate`/`onCreateView`.
- `private var _binding` with `private val binding get() = _binding!!` — the standard
  fragment pattern. Fragment views are destroyed before the fragment object, so the
  binding is released in `onDestroyView()` to prevent a memory leak.
- `supportActionBar?.hide()` — the `?.` safe call runs the method only if the
  receiver is non-null, so no explicit null check is needed.
- `when (item.itemId) { ... }` — Kotlin's switch. Each branch is an expression that
  returns a value, so the whole `when` evaluates to the Boolean the listener requires.
- `ContentValues().apply { put(...) }` — `apply` runs the block with the object as
  receiver and returns the object, so the values are configured inline.
- `cursor.use { }` — closes the cursor automatically even if an exception is thrown,
  equivalent to Java's try-with-resources.
- `ageText.toIntOrNull()` — returns null instead of throwing on invalid input, which
  removes the try/catch that the Java version needed.
- `age !in 16..100` — range check using Kotlin's `..` range operator.
- `COURSES.firstOrNull { it.equals(input, ignoreCase = true) }` — returns the first
  matching element or null, replacing the Java loop-and-flag pattern.
- `"$name  |  $course"` — string templates, which replace concatenation.

**Why `java.srcDirs += 'src/main/kotlin'`?** The Android plugin's default source
directory is `src/main/java`. Since sources were moved to `src/main/kotlin`, that
directory has to be added to the source set or the compiler would not find them.
