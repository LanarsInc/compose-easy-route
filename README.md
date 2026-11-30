# Compose Easy Route 📍
Jetpack Compose navigation made declarative

- [Download](#download)
- [Defining destinations](#defining-destinations)
- [Navigation host](#navigation-host)
- [Navigation](#navigation)
- [Navigation arguments](#navigation-arguments)
- [Return result](#return-result)
- [Nested graphs](#nested-graphs)
- [Deep links](#deep-links)
- [Android Studio not indexing generated files](#android-studio-not-indexing-generated-files)

## Download
```gradle
repositories {
    ...
    maven("https://jitpack.io")
}
```
```gradle
dependencies {
    implementation("com.github.LanarsInc.compose-easy-route:compose-easy-route:{version}")
    implementation("com.github.LanarsInc.compose-easy-route:compose-easy-route-core:{version}")
    ksp("com.github.LanarsInc.compose-easy-route:compose-easy-route-generator:{version}")
}
```

### Requirements
- `minSdk` 24 or higher
- `compileSdk` 37 or higher and Android Gradle Plugin 9.1.0 or higher (required by `navigation-compose` 2.10.2, which the library exposes as an `api` dependency)
- Kotlin and KSP2: the library is built with Kotlin 2.4.21 and KSP 2.3.12, use the same or newer versions

**NOTE:** Versions after 1.3.0 raise these requirements (1.3.0 used `minSdk` 21, Kotlin 1.7 and `navigation-compose` 2.5). Update your project before upgrading.

## Defining destinations
To mark a Composable as a destination, use the `@Destination` annotation:
```kotlin
@Destination(name = "foo-page")
@Composable
fun FooPage() {
    /* */
}
```
`@Destination` annotation takes one mandatory parameter:
- `name` - name of the destination route

## Navigation host
`EasyRouteNavHost` listens to navigation commands and triggers `NavController`. It uses Compose Navigation's `NavHost` under the hood.
`EasyRouteNavHost` has three mandatory parameters:
- `navigationManager` - used for sending navigation commands to `EasyRouteNavHost`
- `navGraph` - generated `NavigationGraph` object from `NavGraphs` object
- `startDestination` - initial destination
```kotlin
val navigationManager = rememberNavigationManager()
EasyRouteNavHost(
    navigationManager = navigationManager,
    navGraph = NavGraphs.root,
    startDestination = FirstPageDestination
)
```
**NOTE:** Destination can only be used as start if it doesn't have parameters, or has only optional parameters.

**NOTE:** A destination ignores touch input while it is not in the `RESUMED` state (e.g. during enter and exit transitions), so a double tap can't send the same navigation command twice.

## Navigation
ComposeEasyRoute navigation API is similar to original Compose Navigation's.
#### Navigate to a destination
```kotlin
navigationManager.navigate(FooPageDestination())
```
Navigating with arguments:
```kotlin
navigationManager.navigate(BarPageDestination(id = 42, name = "Name"))
```
#### Pop back stack
```kotlin
navigationManager.popBackStack()
```
If there is no previous destination on the back stack, `popBackStack()` does nothing. Close the screen yourself in that case (e.g. call `finish()` on the activity).

Pop up to specific destination:
```kotlin
navigationManager.popBackStack(FooPageDestination, inclusive = false)
```
#### Pop up to before navigating
```kotlin
navigationManager.navigate(FooPageDestination()) {
    popUpTo(BarPageDestination) { inclusive = true }
}
```
Pop the whole back stack:
```kotlin
navigationManager.navigate(FooPageDestination()) {
    popUntilRoot { inclusive = true }
}
```
With `inclusive = true` every destination is popped before navigating. Without it, the start destination of the graph stays at the bottom of the back stack, which is the usual setup for bottom navigation:
```kotlin
navigationManager.navigate(BooksScreenDestination()) {
    popUntilRoot { saveState = true }
    launchSingleTop = true
    restoreState = true
}
```

## Navigation arguments
To declare navigation arguments you can simply add them to the Composable function:
```kotlin
@Destination(name = "foo-page")
@Composable
fun FooPage(
    id: Int? = null, // <- this will be an optional navigation argument
    name: String // <- this will be a mandatory navigation argument
)
```
### Supported types
- `Int`
- `Float`
- `Long`
- `Boolean`
- `String`
- `Serializable`
- `Parcelable`
- `Enums`
- `IntArray`
- `FloatArray`
- `LongArray`
- `BooleanArray`
- `Array<String>`
- `Array<Serializable>`
- `Array<Parcelable>`

**NOTE:** ComposeEasyRoute supports passing `Serializable` and `Parcelable` objects, however this approach is not recommended by Google. The official [documentation](https://developer.android.com/guide/navigation/navigation-pass-data#supported_argument_types) says:
> Passing complex data structures over arguments is considered an anti-pattern. Each destination should be responsible for loading UI data based on the minimum necessary information, such as item IDs. This simplifies process recreation and avoids potential data inconsistencies.

So you should avoid it as much as you can.

## Return result
To return the result to the previous screen use `popBackStack` with `withResult` function.
```kotlin
navigationManager.popBackStack {
    withResult(
        key = "key",
        value = value
    )
}
```
On the screen to where you return the result, observe the result in this way:
```kotlin
LaunchedEffect(true) {
    navigationManager.currentBackStackEntry?.collectResult<YourResultType?>(
        key = "key",
        initialValue = null
    ) { result ->
        // process the result
    }
}
```
You can return the result not only to the previous screen, but to any destination in back stack.
```kotlin
navigationManager.popBackStack(
    destination = FooPageDestination,
    inclusive = false
) {
    withResult(
        key = "key",
        value = value
    )
}
```

## Nested graphs
By default, all your destinations will belong to root `NavigationGraph`. This `NavigationGraph` instance will be generated in an object called `NavGraphs`. So, you can access it via `NavGraphs.root` and you should pass it into `EasyRouteNavHost` call.

To define a nested graph, you need to create an annotation class annotated with `@NavGraph`. For example:
```kotlin
@NavGraph(route = "registration")
annotation class RegistrationNavGraph(
    val start: Boolean = false
)
```
Note that `start` parameter is mandatory. It is used to mark destinations as start. Exactly one destination within specific navigation graph must be marked as `start`.

The `@NavGraph` annotation takes one mandatory parameter:
- `route` - the route of the navigation graph

To make destinations part of this navigation graph, you need to annotate them with it:
```kotlin
@RegistrationNavGraph(start = true)
@Destination(name = "foo-page")
@Composable
fun FooPage() {
    /* */
}
```

By default, all nested graphs are children of the root navigation graph. To define a nested graph as a child of another nested graph, use `parent` parameter of `@NavGraph` annotation:
```kotlin
@NavGraph(
    route = "confirmation",
    parent = RegistrationNavGraph::class
)
annotation class ConfirmationNavGraph
```

### Multiple NavHosts
Sometimes you want to create another NavHost that is independent from main NavHost (e.g. when implementing bottom navigation or bottom sheet). For that you will need to define a navigation graph, and mark it as `independent`, so ComposeEasyRoute will know that this navigation graph is separate from main navigation graph. Also, for independent graphs we don't need the `start` parameter, because `startDestination` will be passed right into `EasyRouteNavHost`.

**NOTE:** Independent graphs can't be defined as children of other graphs.
```kotlin
@NavGraph(
    route = "bottom-navigation",
    independent = true
)
annotation class BottomNavigationGraph
```
```kotlin
@BottomNavigationGraph
@Destination("books")
@Composable
fun BooksScreen() {
    /* */
}
```
```kotlin
val navigationManager = rememberNavigationManager()
EasyRouteNavHost(
    navigationManager = navigationManager,
    navGraph = NavGraphs.bottomNavigation,
    startDestination = BooksScreenDestination
)
```

### Scoping ViewModel to navigation graph
Sometimes it's useful to scope ViewModel to a specific navigation graph. ComposeEasyRoute provides a way to do that by obtaining parent backstack entry in `Composable` through parameter of type `NavBackStackEntry`, annotated with `@ParentBackStackEntry`, and passing it to `viewModel()` function.
```kotlin
@RegistrationNavGraph
@Destination(name = "foo-page")
@Composable
fun FooPage(
    @ParentBackStackEntry parentBackStackEntry: NavBackStackEntry
) {
    val viewModel = viewModel<SharedViewModel>(parentBackStackEntry)
    // if using Hilt
    val hiltViewModel = hiltViewModel<SharedViewModel>(parentBackStackEntry)
    /* */
}
```

## Deep links
You can define deep links to a destination like this:
```kotlin
@Destination(
    name = "foo-page",
    deepLinks = [
        EasyRouteDeepLink(uriPattern = "https://www.example.com/foo/{id}")
    ]
)
@Composable
fun FooPage(id: Int) {
    /* */
}
```
`EasyRouteDeepLink` also has `action` and `mimeType` parameters. Read more about deep linking in [official documentation](https://developer.android.com/jetpack/compose/navigation#deeplinks).

## Android Studio not indexing generated files
See KSP related [issue](https://github.com/google/ksp/issues/37).

Recent KSP versions register their output directories themselves, so no workaround should be
needed. If your IDE still fails to index the generated destinations, add the source directory
explicitly.

On AGP 9+ (`applicationVariants` was removed):
```kotlin
androidComponents {
    onVariants { variant ->
        variant.sources.kotlin?.addStaticSourceDirectory(
            "build/generated/ksp/${variant.name}/kotlin"
        )
    }
}
```

On AGP 8 and older, inside the `android` block:
```kotlin
applicationVariants.all {
    kotlin.sourceSets {
        getByName(name) {
            kotlin.srcDir("build/generated/ksp/$name/kotlin")
        }
    }
}
```
