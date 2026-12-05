App Overview

Developer: Wajid Kashif (2327503)

App Title: AirAroundYou

AirAroundYou is a mobile app that helps people with breathing problems and people who are conscious about the effects of climate change. The purpose of the app is to  
display the air quality of your location or a city that the user can click and display themselves.

Core Functionalities:

MUST HAVES:

- [x] Basic Ui - The app has a basic home, city and settings page that displays the air quality data, a list of the cities and settings which allows the user to turn on location settings
- [x] Basic Interactivity - The user has access to basic interactivity through buttons to navigate to city and settings page and back to the home page as well as a refresh button
- [x] State Management - When a user selects a city, both the city and the air quality reading both stay on the screen and don't change when the screen is rotated

SHOULD HAVES:

- [x] Lists in Ui - A list is used in the cities page to display a list of all the cities in the UK a long with the air quality index of that city
- [x] Architecture Components - a Viewmodel holds the chosen city and air quality data so the city and air quality data doesn't reset on screen rotation 
- [x] Multi-Screen Navigation - The app has 3 screens to navigate to. The home displays the selected city and air quality index the settings currently only displays turning on location setting and city screen displays every city in the UK along with the air quality index of that city as well as a search bar and filters.
- [x] Internet Data - Air quality data is fetched from open-meteo which is used to display the air quality index of the users chosen city or current location
- [x] Error Handling - The app shows an error message if there is no internet connection, or there is no location permission. 

COULD HAVES:

- [x] Room Database for Data Persistence - The app stores the last Air quality index when there is no internet, it will also display when the air quality data was last refreshed so the user knows when the app was last updated
- [ ] Implement background synchronization using WorkManager for syncing data between Room and the internet
- [x] Other features because of your independent research and learning - The app asks for the users location permission which then allows the app to display the users air quality index of their current location

UI/UX Design & The View Layer

Compose UI Structure: Each screen is a Column of Material 3 components. AirQualityScreen shows the location, a large colour-coded AQI Text with a status label, an error Text, and a Button, OutlinedButton and TextButton for Refresh, Cities and Settings. CityListScreen has an OutlinedTextField search, a LazyRow for countries, and a LazyColumn of CityRow Cards showing each city's AQI, with a Retry button if loading fails. 

State Hoisting: All three screens are stateless. They receive HomeUiState, CityListUiState or SettingsUiState and event callbacks (onRefresh, onQueryChange, onGpsToggled) as parameters. State is hoisted to the ViewModel, which holds it in a MutableStateFlow, so it survives rotation.

MVVM Architecture & State Management

The ViewModel: Each ViewModel holds its screen's state as an immutable UI state object inside a private MutableStateFlow. HomeUiState holds the selected city, useGps, coordinates, aqi, isLoading and errorMessage. CityListUiState holds the search query, selectedCountry, countries, filteredCities, readings (AQI per city) and failed cities. SettingsUiState holds useGps and permissionDenied. ViewModels survive configuration changes such as rotation, so the state is not lost when the Activity is recreated.

Unidirectional Data Flow

The user taps Refresh, and AirQualityScreen calls onRefresh.
This calls refresh() in the ViewModel, which sets isLoading = true and clears any error.
It cancels any running request, then launches a coroutine in viewModelScope.
The coroutine takes coordinates from LocationRepository if useGps is on, otherwise from the selected city.
The ViewModel updates the state with the new aqi, or an errorMessage if it fails.
The UI collects the StateFlow and recomposes.

Unidirectional Data Flow (Refresh):

The user taps Refresh, and AirQualityScreen calls onRefresh.
This calls refresh() in the ViewModel, which sets isLoading = true and clears any error.
It cancels any running request, then launches a coroutine in viewModelScope.
The coroutine takes coordinates from LocationRepository if useGps is on or from selected City.
The ViewModel updates the state with the new air quality index or an error message if it fails.

State flows down and events flow up.

The Model (Data Layer): A repository layer sits between the ViewModels and data sources, so the UI doesn't know where data comes from. LocationRepository supplies device location.

Navigation & Resilience (up to 100 words)
• Navigation: map out your app's navigation structure. List your primary composable
destinations.
• State and Argument Passing: Explain exactly how data will be passed between screens. If
you are using modern Type-Safe Compose Navigation, detail the data classes or objects
9
that will be used for your routes. If using route strings, explain how arguments are
appended to the route path and retrieved.
• Error Handling: Identify where asynchronous errors may occur (e.g., network failures,
database write errors) and how the ViewModel captures these exceptions and updates
the UI state to inform the user.

Navigation: AppNavigation uses a NavHost with string routes and a start destination of home. The destinations are home, cities and settings. 

State and Argument Passing: No arguments are appended to routes. The three ViewModels are created in AppNavigation, above the NavHost, and their state is collected with collectAsStateWithLifecycle(). Selecting a city calls homeViewModel.selectCity(city) and then returns, so Home shows the new city.

Error Handling: Network and location errors occur in the coroutine launched by refresh(). The ViewModel catches them and sets errorMessage, which the UI shows with a Try again button. City load failures are tracked in failed with a per-city Retry. A denied permission sets permissionDenied.

Security:

Data Privacy & Permissions: The app only uses location permissions, The user has the option to turn this on in the settings and is not required to turn it on at all or when opening the app. If the user does not want to allows location access the app will automatically use the chosen city to display on the main screen.

Storage and Transmission Security: Air quality data is requested from the Open-Meteo API. Nothing is saved to the device. location and air quality readings are held only in memory and are cleared when the app closes. The app has no logins, passwords or tokens, so there are no credentials to protect. 



