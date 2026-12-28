---
name: architecture
description: How code is structured inside this app so it stays easy to extend and easy for a developer to read - layers inside an addon (ui, domain, data), what each may depend on, naming, the entity to domain to UI state mapping, how addons and core talk, and the checklist of things lint can't catch. Use when adding or changing an addon, a core service or a screen, when planning modules, and when reviewing a diff.
---

# Architecture

The app is a shell plus isolated addons on a small core. This file is the "how it fits together" a new
developer should be able to read in ten minutes. Rules come with their reason; when a case doesn't fit,
follow the reason. ADR numbers in brackets. Machine-checked rules are marked **(checked)**: run
`./scripts/check-architecture.sh` (the format hook runs it on every edited Kotlin file).

## Modules [ADR-0015, ADR-0022]

| Module | Holds | May depend on |
| --- | --- | --- |
| `androidApp`, `iosApp` | platform entry points: activity and manifest, Swift wrapper. No logic | `composeApp` |
| `composeApp` | the shell: Koin start, back stack, `registeredAddons`, app theme | everything it wires |
| `core/addon-api` | the `Addon` contract: interfaces and small value types | Kotlin stdlib, Compose runtime and resources, Navigation 3, Koin core [ADR-0020] |
| `core/<service>` | one platform or shared service behind an interface | `core/addon-api`, other `core/*` without cycles |
| `addons/<id>` | one feature area, end to end | `core/addon-api`, the `core/*` services it needs |

- **No addon depends on another addon (checked).** Two addons needing the same thing means it
  belongs in `core`: propose it in the plan first. Why: any addon can be removed, rewritten or
  disabled without touching the others.
- **`core` never depends on `addons` (checked).** Why: the core is the stable base; it can't know
  which addons exist.
- Cross-addon features (a meal shown in accounting) go through a `core` interface the owning addon
  implements and registers in Koin, never through imports.

## Layers inside an addon [ADR-0015]

```
addons/<id>/src/commonMain/kotlin/.../addons/<pkg>/
  <Name>Addon.kt        the Addon implementation: id, name, icon, capabilities, Koin module, routes
  di/                   the addon's one Koin module
  navigation/           route keys and entry providers
  ui/<screen>/          <Screen>Screen, <Screen>Content, <Screen>ViewModel, <Screen>UiState, small composables
  domain/               models, <Name>Repository interfaces, <Name>Error, use cases (only when needed)
  data/                 <Name>Database, *Entity, *Dao, Room<Name>Repository, mappers, <Name>AddonData (exportable, export, deleteAllData)
```

| Layer | May import | Must not import | Why |
| --- | --- | --- | --- |
| `domain` | Kotlin stdlib, coroutines, kotlinx-datetime, serialization | `ui`, `data`, Room, Compose, Koin **(checked)** | Pure Kotlin is the easiest code to read and test, and it outlives UI and storage changes |
| `data` | `domain`, Room, `core/storage`, serialization | `ui` **(checked)** | Storage details stay behind the repository interface |
| `ui` | `domain`, Compose, lifecycle-viewmodel, string resources | `data`, Room, `*Entity`, `*Dao` **(checked)** | Screens work with domain models; a schema change never ripples into UI |
| `di`, `<Name>Addon.kt` | all layers of this addon | other addons | The only place that knows about implementations |

Dependencies point inward: `ui → domain ← data`. Repository interfaces live in `domain`, their Room
implementation in `data`, and Koin binds one to the other in `di`.

## Data shapes

`*Entity` (Room, `data`) → domain model (`domain`) → `*UiState` (`ui`). One mapping per arrow, as
extension functions in the layer that owns the target type's knowledge (`fun MealEntity.toDomain()`
in `data`, `fun Meal.toItemUi()` in `ui`).

- Entities never leave `data`. Domain models never carry Room annotations.
- UI state is an immutable `data class` and holds **values, not display strings**: no pre-formatted
  dates, amounts or translated labels. Format in the composable with string resources and formatters,
  so wording stays in resources and the state stays testable.
- Name derived state after the business meaning, not the widget: `hasUnsavedChanges`, not
  `saveButtonEnabled`.
- Expected failures are a sealed `<Name>Error` in `domain`, returned as values; see `kmp-conventions`.

## Screens

- `<Screen>Screen(viewModel)` is the only composable that touches the ViewModel: it collects state and
  passes lambdas down. `<Screen>Content(state, onEvent…)` and everything below it are stateless:
  state in, events out. Why: stateless composables preview, screenshot-test and reuse without Koin.
- ViewModels expose one `StateFlow<<Screen>UiState>` and plain functions for user intents. They call
  repositories directly; add a `<Verb><Noun>UseCase` only when logic is shared by two ViewModels or
  spans several repositories. Why: a use case per call is ceremony a reader has to click through.
- Every user action that writes data gives visible feedback (state change, snackbar, navigation).
  A button that silently does nothing is a bug even if every test passes.

## Naming

| Kind | Pattern | Example |
| --- | --- | --- |
| Addon class | `<Name>Addon` | `MealsAddon` |
| Stateful / stateless screen | `<Screen>Screen` / `<Screen>Content` | `MealListScreen`, `MealListContent` |
| ViewModel / state | `<Screen>ViewModel` / `<Screen>UiState` | `MealListViewModel` |
| Route key | `<Screen>Route` | `MealDetailRoute(id)` |
| Repository | `<Noun>Repository` (interface), `Room<Noun>Repository` | `MealRepository` |
| Room | `<Noun>Entity`, `<Noun>Dao`, `<Name>Database` | `MealEntity` |
| Use case | `<Verb><Noun>UseCase` with `operator fun invoke` | `LogMealUseCase` |
| Errors | `<Name>Error` sealed interface | `MealsError.NotFound` |
| Flow test | `<Journey>FlowTest` in `jvmTest` | `AddMealFlowTest` |
| Fakes | `Fake<Interface>` in `core/testing` or the test source set | `FakeLocationProvider` |
| String keys | `<addon>_<screen>_<what>` | `meals_list_empty` |

Kotlin style: no `I` prefix on interfaces, no `Impl` suffix (name the implementation by what makes it
different: `Room…`, `InMemory…`, `Android…`, `Ios…`). Names say what something is in the user's terms;
avoid `Manager`, `Helper`, `Util`, `Data`, `Info`.

## Extending the app

- New feature area → new addon with `/new-addon` (copies `addons/_template` from spec 000). Outside
  `addons/<id>` only `composeApp` changes: its addon list and dependencies.
- New platform capability → a `core/<service>` interface in `commonMain`, Android and iOS
  implementations, a fake in `core/testing` if it wraps a phone feature, then addons use the interface.
- New contract need → change `core/addon-api` only with a spec or ADR; it touches every addon.
- Sharing between users: not in v1. An addon may later opt in via the contract's `shareable`
  capability (off by default); finance addons never do. [ADR-0017]
- When unsure how to do something, copy the pattern from `addons/_template` (once spec 000 has
  created it) and `core/*`, which are kept deliberate. Consistency with the codebase beats a cleverer local design.

## Checklist lint and tests can't see

Walk this for every change; each item fails silently at runtime.
- [ ] Addon in `composeApp`'s addon list and its module in `composeApp`'s dependencies.
- [ ] Koin module includes every new class the screens need; the Koin `verify()` test covers it, and a flow test runs it.
- [ ] New route key has an entry provider and is reachable from a screen or the addon's start route.
- [ ] Every new table, column or file is in `export()`, `deleteAllData()` and, from spec 002 on, import, with tests.
- [ ] Schema change: version bump, new schema JSON committed (old ones untouched), AutoMigration or
  Migration, migration test that checks the data survived. `./scripts/check-room-schemas.sh` passes.
- [ ] New entity has `Uuid` id, `createdAt`/`updatedAt` (UTC), and deleting it adds its id to `deleted_record`.
- [ ] Every new string is in Compose resources and used via `Res.string.*`.
- [ ] Capabilities the code uses are declared with rationale text; nothing is requested at startup.
- [ ] Writes give visible feedback; failures map to a `<Name>Error` the screen shows. No catch,
  `.catch {}` or `?:` fallback swallows a failure (`kmp-conventions` → Errors).
- [ ] Values with rules (rating, amount, text limits) have their own validated type; UI state is a
  sealed type when its states exclude each other (`kmp-conventions` → Types).
- [ ] Comments and KDoc still match the code they sit on; no comment describes old behaviour.
- [ ] New screen or component follows the `ui-design` skill: theme tokens only, previews per state.
- [ ] Nothing logs user content.
