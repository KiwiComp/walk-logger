# WalkLogger architecture

Follows Google's [recommended app architecture](https://developer.android.com/topic/architecture):
UI layer → (optional) domain layer → data layer, with unidirectional data flow and
Kotlin `Flow` end to end. Packages are organised **by feature**, with shared code under `core/`.

```
com.example.walklogger
├── WalkLoggerApplication.kt   @HiltAndroidApp – root of the DI graph
├── MainActivity.kt            single activity, hosts WalkLoggerApp() in WalkLoggerTheme; the first frame waits for
│                              the saved ThemeMode so the wrong theme never shows
├── MainActivityViewModel.kt   loads the saved ThemeMode eagerly, null until it has loaded
│
├── navigation/                app-level NavDisplay, per-tab back stacks (WalkLoggerNavigationState),
│                              bottom bar, top-level destinations;
│                              WalkLoggerAppViewModel reopens the timer when the app starts mid-walk
│
├── feature/                   one package per tab/flow; layout inside a feature:
│   │                            <root>       Screen/Route, ViewModel, UiState of a single-screen feature
│   │                            <screen>/    the same trio per screen when a feature has several,
│   │                                         plus pieces only that screen uses
│   │                            component/   pieces shared by more than one file in the feature
│   │                            preview/     fixed content for @Previews only
│   │                            navigation/  @Serializable NavKey route, EntryProviderScope extension
│   │                                         and push functions on the back stack
│   ├── log/                   LogViewModel + LogUiState; LogRoute/LogScreen composed from
│   │                          component/WeekStrip and the shared DayWalks; the header's gear opens Settings
│   ├── logwalk/               the flow behind AddWalkFab, one sub-package per screen.
│   │                          WalkFormState + WalkFormEditor (implements WalkFormActions) hold the fields the after-walk
│   │                          and past-walk forms share (rating to notes, incl. the issue/concern lists, prefill and
│   │                          applyTo(walk)); each form ViewModel keeps one private and exposes only `formActions`;
│   │                          the weather section is its own WeatherFormState + WeatherFormEditor (implements
│   │                          WeatherFormActions, which WalkFormActions extends and WalkFormEditor passes on), with
│   │                          WeatherFormat for the shown numbers (device locale) and the °C field's input (ASCII digits
│   │                          and minus, so it parses back in any locale); WalkTimesState + WalkTimesEditor hold the date and
│   │                          times both forms share (duration, the time save blockers, passing the times on to the weather),
│   │                          and HandlerSelectionEditor the handler chips the new-walk, after-walk and past-walk screens share;
│   │                          SaveRules holds the SaveBlocker reasons a form can't save and the notes length limit;
│   │                          newwalk/ NewWalkViewModel + NewWalkScreen (handler and equipment cards; StartWalkButton and Log a past
│   │                          walk at the bottom; the first
│   │                          Start walk asks for precise location, then starts the walk whatever the answer);
│   │                          activewalk/ ActiveWalkViewModel + ActiveWalkScreen (the timer: elapsed time from the
│   │                          stored start in a dark card, quick note card, ActiveStoolSection: a card with a switch for "passed stool"
│   │                          whose description rows Done folds into a summary (Edit opens them), stored on every tap; End walk and Discard walk
│   │                          in a bottom bar; system back asks to discard; showing an active walk resumes its tracking);
│   │                          finishwalk/ FinishWalkViewModel + FinishWalkScreen for the just-finished walk: FinishWalkSummaryCard (dog and
│   │                          handlers with Change for the handler chips, times and weather each with an Edit/Done toggle), then
│   │                          WalkRouteMap with the route within the times as edited and its distance, above the shared form; the close cross confirms, then discards the walk through DiscardWalkUseCase;
│   │                          pastwalk/ LogPastWalkViewModel + LogPastWalkScreen (date/times, handlers, rating, stool, optional ratings,
│   │                          equipment, weather, behaviour, medical, notes); the same screen edits a logged walk when the route
│   │                          carries a walkId, pushed on top of that walk's detail screen so saving or closing returns there;
│   │                          component/ holds the form pieces the screens share (WalkFormContent renders the shared
│   │                          sections from rating to notes, FormSection (a card unless card = false, as on walk detail),
│   │                          BehaviourSection, MedicalSection, AddNameDialog and its AddHandlerDialog /
│   │                          AddBehaviourIssueDialog / AddMedicalConcernDialog wrappers, RatingScale (rating faces), StoolSection (Yes/No; the
│   │                          chevron folds the stools into StoolSummary lines and opens them) with StoolEntries (one StoolDescriptors per
│   │                          stool, with Remove and Add stool; the timer uses it too), StoolSwatchPicker (colours and special cases) and
│   │                          StoolSwatch, StepPicker (stool amount and textures), StepSlider (OptionalRatingSlider in OptionalRatingsSection), WhenSection,
│   │                          Labels);
│   │                          WeatherSection (the past-walk card) wraps WeatherContent, which the after-walk summary card uses directly; it shows
│   │                          the fetched weather (WeatherSummary, also used by walk detail) with a
│   │                          fetch button, a °C field and WeatherConditionPicker the handler can correct, the place row
│   │                          (PlaceSearchDialog) without permission or when the device finds no position, a "Use my location"
│   │                          button without permission, and the Open-Meteo attribution; the form Routes ask once through
│   │                          LocationPermissionRequest if Start walk never asked, wire "Use my location" through
│   │                          rememberAllowLocation and reread the permission on resume. WeatherFormEditor fetches the weather
│   │                          when a new walk gets its times (again on new times until the handler edits it by hand);
│   │                          an edited walk only fetches through the button;
│   │                          the chosen day travels as a route argument into both form ViewModels
│   ├── calendar/              CalendarViewModel + CalendarUiState (month, selected day, per-day walk count and
│   │                          rounded rating, the selected day's total time and distance); CalendarScreen composed from component/ (MonthNavigator with a Today button off the
│   │                          current month, MonthGrid with a rating face per rated day) and the shared DayWalks sheet;
│   │                          a walk card opens the walk's detail screen, AddWalkFab logs a walk on the selected day
│   ├── walkdetail/            WalkDetailViewModel + WalkDetailScreen: the read-only view of a logged walk as cards (WalkHeroCard
│   │                          with date, times, dog, handlers, equipment and the rating face; WalkRouteMap with the route
│   │                          within the stored times and its distance; weather; stool; mood & focus bars; behaviour
│   │                          and health concerns; notes, dashed when empty), opened from a walk row on Log, Calendar or PatternWalksScreen;
│   │                          Edit pushes LogPastWalkScreen, Delete walk deletes it (AppConfirmDialog confirms first) and back returns to
│   │                          the screen it was opened from; component/ holds WalkHeroCard and DetailPlaceholder
│   ├── patterns/              PatternsViewModel (holds the WalkFilter, offers PatternsFilterOptions) + PatternsUiState;
│   │                          List<Walk>.toOverview (PatternsOverviewMapper) turns the walks
│   │                          into what PatternsScreen shows: component/ PatternsToolbar (period and Filter), FilterSheet,
│   │                          ActiveFilterRow, StatTiles (walk count, time and average rating; count and rating are compared with the period
│   │                          before, or all three with the whole period when filtered),
│   │                          RatingChart (drawn on a Canvas, no chart library), BetterWalksCard (average rating per group, hidden while filtered),
│   │                          BehaviourCard (how often each behaviour was noted), MoodCard (average per mood and focus aspect,
│   │                          compared like the rating) and HealthCard (concerns noted, stools per day, hidden while filtered, and their
│   │                          texture); a behaviour or concern opens
│   │                          walks/ PatternWalksViewModel + PatternWalksScreen, its walks within the filter day by day
│   ├── settings/              SettingsViewModel + SettingsScreen, pushed from Log's header: LocationSetting is a card whose
│   │                          StatusTag shows whether location is allowed, and lets the user allow it later (dialog or system settings, through
│   │                          rememberAllowLocation), rereading the permission on resume; ThemeSetting picks Light, Dark
│   │                          or System with a SegmentedToggle, and a failed save shows a snackbar
│   └── dog/                   DogViewModel + DogScreen (dog cards with details, Active or Switch, Add dog, deleted dogs dashed) composed from
│                              component/ (DogList); deleting a dog soft-deletes it (`isHidden`) so its walks stay, and it can
│                              still be selected as active to read its history in Log, Calendar and Patterns, but not to log walks
│                              or edit them;
│                              registerdog/ RegisterDogViewModel + RegisterDogScreen (name, breed, birth date, weight in a card;
│                              Add dog / Save changes in a bottom bar, Delete dog under the card when editing)
│
├── domain/                    optional use cases (pure Kotlin, injectable); ObserveWalkHistoryUseCase gives Log,
│                              Calendar and Patterns the active dog's completed walks and ObserveWalkDistancesUseCase gives Log and Calendar the distances of the day shown
│                              (routes within each walk's times; walks without a route are left out); FetchWalkWeatherUseCase fetches the weather for
│                              the hour containing a walk's middle, from the active walk's start position, the device location
│                              or else the saved place (also when the device lookup throws), and only for times
│                              WeatherRepository can still reach;
│                              TrackWalkLocationUseCase stores the start position, then the route points until the walk
│                              ends; LocationPermissionUseCase decides
│                              whether to ask for location (once, wherever it is asked); SaveWalkUseCase logs a new walk
│                              for the active dog or replaces a stored one, and DiscardWalkUseCase deletes one, both
│                              clearing the start position stored for that walk; use cases depend only on
│                              repositories, never on network, location or database classes
│
├── service/                   app-layer Android services: WalkLocationService, a `location` foreground service that runs
│                              TrackWalkLocationUseCase so the start position and route are captured with a locked screen, started by
│                              ServiceWalkTracker (bound to core/data's WalkTracker, like NiA's SyncManager); it lives
│                              until the walk ends, ignores a repeated start for the same walk and is not sticky, so
│                              ActiveWalkViewModel starts it again when the walk is shown after the process was killed
│
├── core/
│   ├── model/                 domain models (Walk, Dog, BehaviourIssue, MedicalConcern, WalkWeather with its
│   │                          WeatherCondition and the TemperatureBand derived from °C, ThemeMode) – no Android deps;
│   │                          StoolEdits holds the stool answer rules the forms and the timer share; WalkDays gives a
│   │                          walk's start day and time and groups walks by day; RoutePoint is a
│   │                          position recorded during an active walk, `within` hides those outside the walk's times and
│   │                          `distanceMeters` gives a route's length (haversine); WalkFilter picks the walks in a WalkPeriod
│   │                          that match its WalkCriterion set (any within a type, all between types), WalkStats sums
│   │                          them up and RatingTrend places their ratings over time;
│   │                          RatingGroups averages the ratings per equipment, time of day, precipitation and WalkLength, leaving out groups
│   │                          with too few rated walks to compare, BehaviourShare is how many of the walks an issue was noted on
│   │                          and HealthSummary counts the medical concerns and stools
│   ├── data/                  WalkRepository / DogRepository / HandlerRepository / BehaviourIssueRepository /
│   │                          MedicalConcernRepository interfaces + Room-backed implementations, mappers;
│   │                          WeatherRepository (Open-Meteo forecast, WMO codes mapped in WeatherMappers, and how far back
│   │                          it reaches), LocationRepository (device location over core/location, whether location
│   │                          has been asked for, and the saved place with its geocoding search as the fallback),
│   │                          ActiveWalkLocationRepository (the active walk's start position), WalkRouteRepository
│   │                          (the positions recorded during an active walk), UserSettingsRepository
│   │                          (app-wide choices from Settings: the theme mode) and WalkTracker
│   │                          (implemented in service/)
│   ├── network/               Retrofit APIs for Open-Meteo's forecast and geocoding, their @Serializable DTOs
│   ├── location/              LocationProvider (fused location, one position or a stream of them for the route; needs precise permission, approximate counts as none;
│   │                          high accuracy so GPS can answer without Wi-Fi or cell positioning), read through LocationRepository
│   ├── database/              Room database, DAOs, entities, type converters; walks join behaviour issues and medical
│   │                          concerns through walk_behaviour_issues / walk_medical_concerns; stool_events has one row per stool; walk_route_points has
│   │                          one row per recorded position and goes with its walk; the defaults are
│   │                          seeded on create (SeedCallback) and on the migration that added each table;
│   │                          seeded defaults carry a `key` that WalkLabels.kt maps to a string resource (user-added
│   │                          rows show their name), and `isHidden` soft-deletes without touching walk history
│   ├── datastore/             Preferences DataStore (active dog id, the weather place, the active walk's start position,
│   │                          whether location was asked for, the theme mode)
│   ├── common/                runCatchingCancellable; ErrorReporter (+ reportUnlessOffline) for caught errors;
│   │                          Time.kt converts stored epoch millis to and from local date-times;
│   │                          di/ holds the injectable coroutine dispatchers and Clock; the ErrorReporter binding
│   │                          lives per build type (logcat in src/debug, no-op in src/release)
│   └── ui/                    theme (light and dark AppColors roles via AppTheme.colors over private palettes, WalkLoggerTheme(darkTheme)
│                              picking between them, fixed stool swatches, AppSpacing/AppRadius/AppSize tokens)
│                              + shared composables (WalkLoggerHeader, HeaderIconButton, DogBadge,
│                              SectionLabel, SegmentedToggle, PillButton (Filled, Outlined, Inverse) / EditDonePillButton, StatusTag, RatingFace, AppSwitch, DashedButton,
│                              AddWalkFab, DayHeading (and dayTitle; the day's count, total time, distance and average rating),
│                              DayWalks, WalkTimeline, WalkCard and their TimelineWalk model, EquipmentChip, SelectableChip, PillChip, RatingCell, ShareBar,
│                              WalkLabels (the names of equipment, behaviour issues, medical concerns, mood and focus aspects and stool textures),
│                              AppButton, AppTextField, AppPickerField, AppDateField, EmptyTabContent, AppSnackbarHost,
│                              WalkRouteMap (the route from routeStart to routeEnd with start and end markers),
│                              AppConfirmDialog for discard and delete confirmations, AppInfoDialog for a message that
│                              must be acknowledged with OK; addWalkClick decides what
│                              AddWalkFab does on Log and Calendar; LocationPermissionRequest shows the system dialog and
│                              rememberAllowLocation picks between it and the app's system settings once Android stops showing it)
│                              + message/UserMessageState, the message a ViewModel combines into its UiState,
│                              reporting the error behind it, and UserMessageEffect, which shows it in the app's snackbar
```

## Rules of thumb

- **State down, events up.** Composables read a `UiState` and call ViewModel functions; they never
  hold business state themselves.
- **`*Route` vs `*Screen`.** `Route` composables obtain the ViewModel and collect state; `Screen`
  composables are stateless so they can be previewed and UI-tested without Hilt.
- **Repository is the single source of truth.** ViewModels never touch Room or DataStore directly.
- **Depend on interfaces.** Every repository has a fake in `src/test` so ViewModels are
  unit-testable on the JVM.
- **Route arguments reach the ViewModel by assisted injection.** `NewWalkViewModel` and
  `LogPastWalkViewModel` take their `date` (and the walk screens their `walkId`, `PatternWalksViewModel` its filter and criterion) through an `@AssistedFactory` rather than `SavedStateHandle`, because
  `SavedStateHandle` needs Android's `Bundle` and would push ViewModel tests off the JVM.
- **Pushed screens hide the bottom bar.** Anything that is not a `TopLevelDestination`
  (new walk, log past walk, walk detail, the walks behind a pattern, register dog, settings) is a full-screen task with a leading back chevron
  (or close cross for forms) in the header. The timer has neither: a timed walk is stored the moment
  it starts and ended by "End walk". The after-walk form opens on that already stored walk, so its
  close cross discards the walk after a confirmation instead of just leaving. When a flow finishes, `popToTopLevel()` returns to
  whichever tab (Log or Calendar) it was started from.
- **Each feature owns its navigation.** Add a `@Serializable` route implementing `NavKey`, an
  `EntryProviderScope<NavKey>.xxxScreen()` and `MutableList<NavKey>.navigateToXxx()` push functions
  in `feature/<name>/navigation`, then register it in `WalkLoggerNavHost`. Features only see the
  back stack as a list, so they never depend on the app-level `navigation/` package.
- **The app owns the back stacks (Navigation 3).** `WalkLoggerNavigationState` keeps one back stack
  per tab and shows the Log stack under the current tab, so back from another tab's root lands on
  Log. Each stack is decorated with saveable state and a ViewModel store per entry, so a hidden tab
  keeps its state.
- **One file per composable piece.** A feature's building blocks (`WalkCard.kt`, `WeekStrip.kt`, …)
  each get their own file with their own `@Preview`. A piece used by more than one file lives in the
  feature's `component/`; a piece used by a single screen sits beside that screen. Preview fixtures
  live in `preview/`. The piece other files call is `internal`; helpers and size constants that only
  that file needs are `private`. Only the `Screen`/`Route` and `core/ui` components are public.
- **Dimensions come from tokens.** Padding and gaps use `AppSpacing`, corners use `AppRadius`,
  sizes shared by several components use `AppSize`. Component-specific sizes (a dot, a cell
  height) are named `private val`s in the component's file, not tokens.
- **Failures become snackbars, via UiState.** ViewModels run every write in `runCatchingCancellable`; on
  failure they reset their busy flag (`isSaving`, …) and call `showAndReportError` on their `UserMessageState`,
  which reports the error and is combined into `UiState.userMessage`. The Route's `UserMessageEffect` shows it in `WalkLoggerApp`'s single
  `AppSnackbarHost` and calls the ViewModel's `userMessageShown`
  ([UI events](https://developer.android.com/topic/architecture/ui-layer/events)).
  A screen whose walk or dog no longer exists only sets `isNotFound`; its Route calls `onNotFound`, and
  `WalkLoggerNavHost` pops back to the tab and shows the message through `onShowMessage`, since it must
  outlive the screen.
- **Caught errors are reported.** Failures with no message (use cases, best-effort writes) call
  `ErrorReporter.report`; network failures use `reportUnlessOffline`, since being offline is expected.
  Debug builds log to logcat; release builds report nothing, as errors can carry personal or location data.
- **Colours come from roles.** Read `AppTheme.colors` (`header`, `content`, `outline`, …), never a hue;
  the palettes are private to `core/ui/theme`, so a new palette only changes that package; light and dark
  share the same roles.
  Two exceptions stay fixed whatever the theme: stool swatches, which depict real colours, and the
  rating faces (`res/drawable/rating_*.xml`, drawn by `RatingFace`), which keep the colours drawn into them.
  The route roles `routeStart` and `routeEnd` are roles like any other, but have the same colour in
  light and dark, since the map itself is not themed.

## Adding a feature

1. `feature/<name>/` → `UiState`, `ViewModel` (`@HiltViewModel`), `Route`/`Screen`, `navigation/`;
   shared pieces in `component/`, preview fixtures in `preview/`, one sub-package per screen if there are several.
2. If it needs new data, add methods to a repository interface in `core/data` and implement them.
   A schema change bumps the Room version with an `AutoMigration`, exports a new `app/schemas/*.json`
   and gets a case in `WalkLoggerDatabaseMigrationTest`.
3. Register the destination in `WalkLoggerNavHost` (and `TopLevelDestination` if it gets a tab).
4. Write a ViewModel test using the fakes in `src/test/.../testing`.

## Next steps (not yet implemented)

- Pausing a timed walk; the timer screen only ends it.
- An End walk action in `WalkLocationService`'s notification, which today only shows that the walk is
  being tracked.
- Restarting tracking on its own after the process is killed: the service is not sticky, so tracking only
  resumes when the walk is shown again (elapsed time is derived from the stored start, so the timer is correct).
- Bundle a condensed display font (see `Type.kt`).
- Split `core/*` and `feature/*` into Gradle modules once the app grows.
