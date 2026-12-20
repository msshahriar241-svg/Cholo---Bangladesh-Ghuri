# Software Requirements Specification (SRS)
## For "Cholo – Bangladesh Ghuri"

**Version 1.0**  
**Prepared by:** [Your Name / Team]  
**Organization:** [Your University / Department]  
**Date:** December 15, 2026  

---

## Revision History

| Name | Date | Reason For Changes | Version |
| :--- | :--- | :--- | :--- |
| [Your Name / Team] | December 15, 2026 | Initial academic-grade IEEE 830 SRS baseline for Cholo – Bangladesh Ghuri | 1.0 |

---

## Table of Contents
- [1. Introduction](#1-introduction)
- [2. Overall Description](#2-overall-description)
- [3. External Interface Requirements](#3-external-interface-requirements)
- [4. System Features](#4-system-features)
- [5. Other Nonfunctional Requirements](#5-other-nonfunctional-requirements)
- [6. Other Requirements](#6-other-requirements)
- [Appendix A: Glossary](#appendix-a-glossary)
- [Appendix B: Analysis Models](#appendix-b-analysis-models)
- [Appendix C: To Be Determined List](#appendix-c-to-be-determined-list)

---

## 1. Introduction

### 1.1 Purpose
This Software Requirements Specification (SRS) defines the functional, nonfunctional, and external interface requirements for **Cholo – Bangladesh Ghuri** (`com.example.cholo`), an offline-first, AI-assisted Android travel planning application tailored for domestic tourism in Bangladesh. The document serves as the authoritative baseline for academic evaluation, system design, implementation, and verification.

### 1.2 Document Conventions
- **Requirement Identifiers:** Functional requirements are uniquely labeled sequentially as `REQ-1`, `REQ-2`, ..., `REQ-N` within Section 4.
- **Priority Levels:** Each system feature and requirement is prioritized using Karl E. Wiegers' scale: **High** (essential for core operation), **Medium** (important for full user value), and **Low** (desirable enhancement), accompanied by 1–9 ratings for *Benefit*, *Penalty*, *Cost*, and *Risk*.
- **Currency Formatting:** All monetary budgets and activity cost estimates are expressed in Bangladeshi Taka (**BDT** / `৳`).
- **Localization Tags:** Bilingual user-facing strings are tagged with `[EN]` (English) and `[BN]` (Bengali / বাংলা), corresponding to `SessionManager.LANG_EN` (`"en"`) and `SessionManager.LANG_BN` (`"bn"`).

### 1.3 Intended Audience and Reading Suggestions
- **Academic Evaluators & Reviewers:** Focus on Sections 1, 2, 4, and Appendix B for architectural completeness, IEEE 830 compliance, and requirement traceability.
- **Android Developers:** Focus on Sections 3, 4, 5, and 6 for Jetpack Compose UI specifications, Room SQLite schemas, Retrofit API contracts, and security/offline constraints.
- **QA & Test Engineers:** Focus on Section 4 (Stimulus/Response Sequences and `REQ-*` statements) and Section 5 for test case derivation.

### 1.4 Product Scope
**Cholo – Bangladesh Ghuri** is a native Android application built with Kotlin and Jetpack Compose that empowers travelers to plan, refine, and execute multi-day trips across Bangladesh. Its scope encompasses:
1. Secure local authentication (`PasswordHasher`, `SessionManager`) and Guest Mode access.
2. AI-powered multi-day itinerary generation (`AiItineraryService`) with offline curated fallback across 16+ Bangladeshi destinations (`BangladeshCoordinates`).
3. Conversational AI itinerary refinement ("Ask Cholo AI to refine").
4. Prayer-time and weather-aware timeline conflict validation (`TimelineConflictValidator`, `AladhanApiService`, `OpenMeteoApiService`).
5. Interactive offline-capable mapping (`osmdroid`).
6. Local trip/bookmark persistence (`CholoDatabase` via Room), packing checklists, and 1080×1440 Trip Photo Poster collage export (`PosterExporter`).
7. Real-time bilingual English/Bengali (`EN`/`BN`) localization (`CholoStrings`).

### 1.5 References
1. IEEE Std 830-1998, *IEEE Recommended Practice for Software Requirements Specifications*.
2. Android Developers, *Jetpack Compose Documentation* (`androidx.compose.material3`).
3. Android Developers, *Room Persistence Library* (`androidx.room:room-runtime`, `room-ktx`).
4. Open-Meteo Weather Forecast API (`https://api.open-meteo.com/v1/forecast`).
5. Aladhan Prayer Times API (`https://api.aladhan.com/v1/timingsByCity`).
6. OpenStreetMap & osmdroid Android Library (`org.osmdroid:osmdroid-android`).

---

## 2. Overall Description

### 2.1 Product Perspective
Cholo – Bangladesh Ghuri is a standalone, offline-first mobile application following the **MVVM (Model-View-ViewModel) + Repository** architectural pattern. Local persistence is handled by Room SQLite (`CholoDatabase`), while remote intelligence, prayer timings, weather forecasts, and map tiles are fetched asynchronously over HTTPS with deterministic offline fallbacks.

```mermaid
flowchart TD
    UI["Android UI (Jetpack Compose)<br/>WelcomeAuthScreen | ExploreScreen | ItineraryScreen | SavedScreen"]
    VM["ViewModels (StateFlow)<br/>AuthViewModel | ExploreViewModel | ItineraryViewModel | SavedViewModel"]
    REPO["DataRepository & Domain<br/>TimelineConflictValidator | CholoStrings | PosterExporter"]
    ROOM["Room SQLite (CholoDatabase)<br/>TripEntity | ActivityItemEntity | SavedPlaceEntity | PackingItemEntity"]
    AI["AI Itinerary Engine<br/>AiItineraryService (Groq/Gemini + Curated Offline Fallback)"]
    EXT["External APIs & Maps<br/>AladhanApiService | OpenMeteoApiService | osmdroid (OSM)"]

    UI --> VM
    VM --> REPO
    REPO --> ROOM
    REPO --> AI
    REPO --> EXT
```

### 2.2 Product Functions
1. **User Authentication & Guest Mode:** Email/password registration and login using PBKDF2-HMAC-SHA256 hashing (`PasswordHasher`), encrypted session persistence (`SessionManager`), and frictionless Guest Mode.
2. **AI Smart Trip & Multi-Day Itinerary Generator (Core AI Feature 1):** Generates structured 1–7 day itineraries with morning/afternoon activities, BDT cost estimates, coordinates, and weather-aware packing lists.
3. **Conversational AI Itinerary Refiner (Core AI Feature 2):** Allows travelers to refine an existing itinerary via natural language prompts ("Ask Cholo AI to refine").
4. **Prayer-Time & Weather-Aware Timeline Conflict Validator:** Cross-checks prayer-sensitive activities against daily Salah windows (Fajr, Dhuhr, Asr, Maghrib, Isha) and detects overlapping activities.
5. **Interactive Offline-Capable Map View:** Displays destination markers and activity coordinates using `osmdroid` with local tile caching.
6. **Offline Trip Persistence, Bookmarks & Poster Export:** Saves trips, activities, packing items, and bookmarked places in Room SQLite; exports 3:4 (1080×1440) Trip Photo Posters to `Pictures/Cholo`.
7. **Global Bilingual Localization:** Instant `EN`/`BN` language switching across all screens.

### 2.3 User Classes and Characteristics
| User Class | Characteristics | Primary Needs |
| :--- | :--- | :--- |
| **Registered Travelers** | Frequent domestic travelers with saved accounts (`SessionManager`). | Persistent personal profiles, saved multi-day trips, custom packing lists, and poster exports. |
| **Guest Travelers** | First-time or casual users exploring the app without registration. | Immediate access to Explore, AI itinerary generation, and map previews without login barriers. |
| **Offline / Low-Connectivity Travelers** | Travelers in remote areas (e.g., Sajek, Bandarban, Sundarbans) with intermittent 3G/4G. | Cached Room itineraries, offline curated trip generation, default Bangladesh prayer windows, and cached OSM map tiles. |

### 2.4 Operating Environment
- **Platform:** Android OS, `minSdk = 26` (Android 8.0 Oreo), `targetSdk = 37`, `compileSdk = 37`.
- **Language & Toolchain:** Kotlin with JVM Toolchain 17, KSP (Kotlin Symbol Processing).
- **UI Framework:** Jetpack Compose with Material 3 (`androidx.compose.material3`) and Compose Navigation.
- **Local Storage:** Room Persistence Library (`CholoDatabase` v1) and `EncryptedSharedPreferences` (`androidx.security.crypto`).
- **Networking & Serialization:** Retrofit, OkHttp, and `kotlinx.serialization.json`.
- **Media & Maps:** Coil (`io.coil-kt:coil-compose:2.7.0`) for image loading; `osmdroid` for OpenStreetMap rendering.

### 2.5 Design and Implementation Constraints
1. **Offline-First Room Storage:** All trips, activities, saved places, and packing items must persist locally in `CholoDatabase` without requiring cloud sync.
2. **Android Scoped Storage:** Poster exports (`PosterExporter`) must write to `Pictures/Cholo` via `MediaStore.Images.Media` on Android 10+ (API 29+) without legacy `WRITE_EXTERNAL_STORAGE` permissions.
3. **OpenStreetMap User-Agent Policy:** `osmdroid` tile requests must include a valid application `User-Agent` header to comply with OSM tile usage policies.
4. **BDT Currency & Bangladesh District Coverage:** All cost estimates must use BDT (`৳`), and coordinate/weather lookups (`BangladeshCoordinates`) must cover major Bangladeshi destinations (Dhaka, Sylhet, Cox's Bazar, Sreemangal, Bandarban, Kushtia, Rajshahi, Rangamati, Bogura, Khulna/Sundarbans, Barishal, Kuakata, Sajek, Chattogram, Cumilla, Mymensingh, Dinajpur).

### 2.6 User Documentation
In-app contextual labels, bilingual tooltips (`CholoStrings`), empty-state guidance, and validation warnings serve as primary user documentation. No separate external manual is required.

### 2.7 Assumptions and Dependencies
- **Assumptions:** Users grant location or media permissions when using optional GPS centering or gallery photo selection for posters.
- **Dependencies:** Availability of Aladhan API, Open-Meteo API, OpenStreetMap tile servers, and optional `GROQ_API_KEY` / `GEMINI_API_KEY` environment variables for live LLM completions.

---

## 3. External Interface Requirements

### 3.1 User Interfaces
The application implements the **Stitch Travel Design System** (Warm Off-White `#F7F9F7` background/surface, Deep Forest Sage `#1B5E3A` primary, Mint Surface `#EEF4F0` containers, and Tertiary Amber `#9A5B13` for alerts) with a global `EN`/`BN` language toggle:
1. **Welcome & Auth (`WelcomeAuthScreen`, route `auth`):** Branded header, Login / Sign Up tabs, Full Name, Email, Password fields, Google sign-in placeholder, and "Continue as Guest" button.
2. **Explore & Trip Generator (`ExploreScreen`, route `explore`):** Destination selector, trip duration (1–7 days), budget slider/input (BDT), travel style chips, weather badge, and "Generate AI Itinerary" trigger.
3. **Smart Trip Timeline & Map View (`ItineraryScreen`, route `itinerary`):** Day-by-day activity cards, prayer-time conflict badges (`TimelineConflictValidator`), "Ask Cholo AI to refine" conversational input, and embedded `osmdroid` map view.
4. **Saved & Offline + Trip Photo Poster (`SavedScreen`, route `saved`):** Saved trips list, bookmarked places (`SavedPlaceEntity`), packing checklist (`PackingItemEntity`), and 1/2/3/4-photo Trip Poster collage generator (`PosterExporter`).

### 3.2 Hardware Interfaces
- **Touchscreen:** Standard capacitive multi-touch input for Compose UI gestures, map pan/zoom, and timeline scrolling.
- **GPS / Location Services:** Optional device location access for centering the `osmdroid` map.
- **Local Storage / MediaStore:** Read access for user-selected trip photos and write access to `Pictures/Cholo` for exported PNG posters.

### 3.3 Software Interfaces
- **Room Database (`CholoDatabase`):** Exposes `TripDao`, `ActivityItemDao`, `SavedPlaceDao`, and `PackingItemDao`.
- **Aladhan Prayer Times REST API (`AladhanApiService`):** `GET v1/timingsByCity` with `city`, `country="Bangladesh"`, and `method=1`.
- **Open-Meteo Weather API (`OpenMeteoApiService`):** `GET v1/forecast` with `latitude`, `longitude`, `current_weather=true`, `daily="precipitation_probability_max"`, `timezone="Asia/Dhaka"`.
- **osmdroid Map Tiles:** Renders standard OSM map tiles with local disk caching.
- **Coil Image Loader:** Loads destination thumbnails (`DestinationImageCatalog`) and local gallery URIs asynchronously.

### 3.4 Communications Interfaces
- **Protocol:** HTTPS RESTful JSON over `OkHttp` and `Retrofit` using `kotlinx.serialization`.
- **Offline Fallback Switching:** If network requests to Aladhan, Open-Meteo, or LLM endpoints fail or time out, the system seamlessly falls back to `AladhanPrayerHelper.defaultBangladeshWindows()`, default weather summaries, and `AiItineraryService.generateCuratedOfflineItinerary()`.

---

## 4. System Features

### 4.1 User Authentication, Guest Mode & Profile Management
#### 4.1.1 Description and Priority
Provides local account creation, login verification, encrypted session storage, and Guest Mode entry.  
**Priority:** High | **Benefit:** 8 | **Penalty:** 7 | **Cost:** 3 | **Risk:** 2

#### 4.1.2 Stimulus/Response Sequences
- **Stimulus:** User enters email/password and taps Login or Create Account.  
  **Response:** `AuthViewModel` hashes/verifies credentials via `PasswordHasher` (PBKDF2WithHmacSHA256, 65,536 iterations, 16-byte salt), stores session in `SessionManager` (`EncryptedSharedPreferences`), and navigates to `explore`.
- **Stimulus:** User taps "Continue as Guest".  
  **Response:** System bypasses credential storage and navigates directly to `explore`.

#### 4.1.3 Functional Requirements
- **REQ-1:** The system shall hash user passwords using `PBKDF2WithHmacSHA256` with a 16-byte random salt and 65,536 iterations via `PasswordHasher.hashPassword()`.
- **REQ-2:** The system shall verify login passwords using constant-time comparison (`MessageDigest.isEqual`) via `PasswordHasher.verifyPassword()`.
- **REQ-3:** The system shall persist authenticated user ID, email, display name, and initials in `EncryptedSharedPreferences` using AES256-SIV/AES256-GCM (`SessionManager`).
- **REQ-4:** The system shall allow unauthenticated users to enter the application in Guest Mode without creating an account.

---

### 4.2 AI Smart Trip & Multi-Day Itinerary Generator (Core AI Feature 1)
#### 4.2.1 Description and Priority
Generates a structured, prayer-aware, multi-day Bangladesh travel itinerary and packing list based on destination, duration, budget (BDT), travel styles, and weather conditions.  
**Priority:** High | **Benefit:** 9 | **Penalty:** 8 | **Cost:** 5 | **Risk:** 4

#### 4.2.2 Stimulus/Response Sequences
- **Stimulus:** User selects destination, days (1–7), budget (BDT), and travel styles on `ExploreScreen` and taps Generate.  
  **Response:** `ExploreViewModel` queries `OpenMeteoApiService` for weather/rain gear needs, invokes `AiItineraryService`, persists the resulting `TripEntity`, `ActivityItemEntity` list, and `PackingItemEntity` list into Room, and navigates to `itinerary`.

#### 4.2.3 Functional Requirements
- **REQ-5:** The system shall accept destination name, trip duration (clamped to 1–7 days), budget in BDT, and travel style tags as itinerary generation inputs.
- **REQ-6:** When `GROQ_API_KEY` or `GEMINI_API_KEY` is configured and network is available, `AiItineraryService` shall request a structured completion via `AiChatCompletionApi` (`llama-3.3-70b-versatile`).
- **REQ-7:** When offline or no API key is present, `AiItineraryService.generateCuratedOfflineItinerary()` shall deterministically generate morning (09:00–11:30) and afternoon (14:30–16:00) activities avoiding Dhuhr and Asr windows, along with BDT cost estimates and coordinates.
- **REQ-8:** The system shall automatically generate a categorized `PackingItemEntity` checklist, adding rain gear items when `needsRainGear` is true.

---

### 4.3 Conversational AI Itinerary Refiner (Core AI Feature 2)
#### 4.3.1 Description and Priority
Enables users to iteratively modify an active itinerary using natural language prompts ("Ask Cholo AI to refine").  
**Priority:** High | **Benefit:** 9 | **Penalty:** 6 | **Cost:** 5 | **Risk:** 4

#### 4.3.2 Stimulus/Response Sequences
- **Stimulus:** User types a refinement request (e.g., "Add a tea garden visit on Day 2" or "Make it more budget-friendly") on `ItineraryScreen`.  
  **Response:** `ItineraryViewModel` sends the current itinerary context and user prompt to `AiItineraryService`, updates the `ActivityItemEntity` records in Room, and re-runs `TimelineConflictValidator`.

#### 4.3.3 Functional Requirements
- **REQ-9:** The system shall provide a conversational input field on `ItineraryScreen` allowing users to submit natural-language refinement prompts for the active trip.
- **REQ-10:** The system shall update affected `ActivityItemEntity` records in `CholoDatabase` and immediately re-validate timeline conflicts after refinement.

---

### 4.4 Prayer-Time & Weather-Aware Timeline Conflict Validator
#### 4.4.1 Description and Priority
Fetches daily Salah timings and weather forecasts for the trip destination and flags any prayer-sensitive activities that overlap with prayer windows or other scheduled activities.  
**Priority:** High | **Benefit:** 9 | **Penalty:** 7 | **Cost:** 3 | **Risk:** 2

#### 4.4.2 Stimulus/Response Sequences
- **Stimulus:** Itinerary is loaded or modified.  
  **Response:** `AladhanApiService` fetches Fajr, Dhuhr, Asr, Maghrib, and Isha timings (falling back to `AladhanPrayerHelper.defaultBangladeshWindows()` if offline). `validatePrayerAndTimeConflicts()` returns `InvalidTimeRange`, `ActivityOverlap`, and `PrayerOverlap` conflicts for UI display.

#### 4.4.3 Functional Requirements
- **REQ-11:** The system shall convert Aladhan prayer timings into `PrayerWindow` intervals (20 minutes for Fajr/Asr/Maghrib; 25 minutes for Dhuhr/Isha).
- **REQ-12:** `TimelineConflictValidator` shall detect `InvalidTimeRange` (`endMinuteOfDay <= startMinuteOfDay`), `ActivityOverlap` (overlapping activities on the same `dayNumber`), and `PrayerOverlap` (prayer-sensitive activities overlapping any `PrayerWindow`).
- **REQ-13:** `OpenMeteoApiService` shall fetch current temperature and `precipitation_probability_max` for `BangladeshCoordinates.forDestination()`, setting `needsRainGear = true` when precipitation probability is high.

---

### 4.5 Interactive Offline-Capable Map View
#### 4.5.1 Description and Priority
Displays trip destinations and scheduled activity coordinates on an interactive OpenStreetMap view powered by `osmdroid`.  
**Priority:** Medium | **Benefit:** 7 | **Penalty:** 5 | **Cost:** 4 | **Risk:** 3

#### 4.5.2 Stimulus/Response Sequences
- **Stimulus:** User switches to the Map view on `ItineraryScreen`.  
  **Response:** `osmdroid` `MapView` centers on the destination's `BangladeshCoordinates`, plots activity markers, and serves cached tiles when offline.

#### 4.5.3 Functional Requirements
- **REQ-14:** The system shall render an interactive `osmdroid` map centered on the trip destination's latitude and longitude.
- **REQ-15:** The system shall cache viewed map tiles locally so previously visited regions remain viewable offline.

---

### 4.6 Offline Trip Persistence, Bookmarks & Dynamic Trip Photo Poster Collage Exporter
#### 4.6.1 Description and Priority
Manages saved trips, bookmarked places, packing checklists, and exports a branded 1080×1440 (3:4) Trip Photo Poster collage to the device gallery.  
**Priority:** Medium | **Benefit:** 8 | **Penalty:** 5 | **Cost:** 4 | **Risk:** 2

#### 4.6.2 Stimulus/Response Sequences
- **Stimulus:** User selects 1–4 photos on `SavedScreen` and taps Export Poster.  
  **Response:** `PosterExporter.exportPoster()` renders a 1080×1440 `ARGB_8888` bitmap with the `#1B5E3A` brand banner, dynamic 1/2/3/4 photo grid, trip metadata, and saves it to `Pictures/Cholo` via `MediaStore`.

#### 4.6.3 Functional Requirements
- **REQ-16:** The system shall persist trips, activities, saved places, and packing items in `CholoDatabase` with `CASCADE` deletion on `TripEntity` foreign keys.
- **REQ-17:** `PosterExporter` shall render a 1080×1440 PNG collage supporting 1, 2, 3, or 4 user-selected photos and save it to `Pictures/Cholo` via `MediaStore`.

---

### 4.7 Global Bilingual Localization (English & Bengali / বাংলা)
#### 4.7.1 Description and Priority
Provides instant, reactive switching between English (`"en"`) and Bengali (`"bn"`) across all screens and navigation items.  
**Priority:** Medium | **Benefit:** 8 | **Penalty:** 4 | **Cost:** 2 | **Risk:** 1

#### 4.7.2 Stimulus/Response Sequences
- **Stimulus:** User toggles the `EN`/`BN` language switch.  
  **Response:** `SessionManager.setLanguage()` updates `languageFlow` (`StateFlow<String>`) and persists the choice; all Compose screens recompose immediately using `CholoStrings`.

#### 4.7.3 Functional Requirements
- **REQ-18:** `SessionManager` shall expose a reactive `languageFlow: StateFlow<String>` initialized from `EncryptedSharedPreferences` (defaulting to `"en"`).
- **REQ-19:** All navigation labels, auth forms, explore controls, itinerary badges, and saved screen labels shall resolve dynamically via `CholoStrings` based on the active language.

---

## 5. Other Nonfunctional Requirements

### 5.1 Performance Requirements
- **NFR-1:** Cold start to `WelcomeAuthScreen` or `ExploreScreen` shall complete within 2.5 seconds on mid-range Android devices (API 26+).
- **NFR-2:** Offline itinerary generation (`generateCuratedOfflineItinerary`) and `validatePrayerAndTimeConflicts()` shall execute in under 100 ms on the main/background dispatcher.
- **NFR-3:** `PosterExporter.exportPoster()` shall render and write the 1080×1440 PNG within 3 seconds on background I/O threads.

### 5.2 Safety Requirements
- **NFR-4 (Prayer-Time Awareness):** The system shall never silently schedule prayer-sensitive activities over Salah windows without surfacing a `PrayerOverlap` warning.
- **NFR-5 (Graceful Offline Fallback):** Network failures from Aladhan, Open-Meteo, or AI endpoints shall never crash the application; deterministic local fallbacks must be used.

### 5.3 Security Requirements
- **NFR-6:** Passwords shall never be stored in plaintext; `PasswordHasher` must use `PBKDF2WithHmacSHA256` (65,536 iterations) and constant-time verification.
- **NFR-7:** Session tokens/metadata shall be isolated in `EncryptedSharedPreferences` (`MasterKey.KeyScheme.AES256_GCM`).
- **NFR-8:** All external API communications (Aladhan, Open-Meteo, AI Chat Completion) shall use HTTPS.

### 5.4 Software Quality Attributes
- **Availability (Offline-First):** Core planning, timeline viewing, conflict validation, and packing checklists remain 100% functional without internet connectivity.
- **Maintainability:** Strict separation of concerns via MVVM (`ui/*`), Repository (`DataRepository`), Domain (`domain/model/*`), and Data (`data/local/*`, `data/remote/*`).
- **Usability:** Consistent Stitch Travel Design System (`#1B5E3A` / `#F7F9F7`) and full `EN`/`BN` bilingual support.

### 5.5 Business Rules
- **BR-1:** Trip duration is bounded between 1 and 7 days (`days.coerceIn(1, 7)`).
- **BR-2:** All financial estimates and budgets are denominated in BDT (`৳`).
- **BR-3:** Deleting a `TripEntity` must cascade-delete all associated `ActivityItemEntity` and `PackingItemEntity` rows.

---

## 6. Other Requirements

### Database Schema Summary (`CholoDatabase`, Version 1)
1. **`trips` (`TripEntity`):** `id` (PK, autoGenerate), `title`, `destination`, `startDateEpochDay`, `endDateEpochDay`, `notes`.
2. **`activity_items` (`ActivityItemEntity`):** `id` (PK), `tripId` (FK -> `trips.id`, `CASCADE`), `dayNumber`, `title`, `locationName`, `startMinuteOfDay`, `endMinuteOfDay`, `isPrayerSensitive`.
3. **`saved_places` (`SavedPlaceEntity`):** `id` (PK), `name`, `district`, `latitude`, `longitude`, `category`, `notes`.
4. **`packing_items` (`PackingItemEntity`):** `id` (PK), `tripId` (FK -> `trips.id`, `CASCADE`), `name`, `category`, `isPacked`.

### Internationalization Rules
- Language codes are normalized to `"en"` or `"bn"` in `SessionManager.setLanguage()`.
- Clearing a user session (`SessionManager.clearSession()`) preserves the user's selected language preference.

---

## Appendix A: Glossary

| Term | Definition |
| :--- | :--- |
| **SRS** | Software Requirements Specification (IEEE Std 830-1998). |
| **BDT** | Bangladeshi Taka (`৳`), the official currency of Bangladesh. |
| **MVVM** | Model-View-ViewModel architectural pattern used with Jetpack Compose and `StateFlow`. |
| **Room** | Android Jetpack SQLite object-mapping persistence library. |
| **OSM / osmdroid** | OpenStreetMap and its native Android map rendering library. |
| **Aladhan** | Public REST API providing Islamic prayer timings by city and country. |
| **Open-Meteo** | Open-source weather forecast REST API providing temperature and precipitation probability. |
| **EN / BN** | English (`"en"`) and Bengali / বাংলা (`"bn"`) localization codes. |

---

## Appendix B: Analysis Models

### B.1 Use Case Overview
```mermaid
flowchart LR
    T(["Traveler (Registered / Guest)"])
    UC1["Authenticate / Guest Mode"]
    UC2["Generate AI Itinerary"]
    UC3["Refine Itinerary via Cholo AI"]
    UC4["Validate Prayer & Time Conflicts"]
    UC5["View Offline Map (osmdroid)"]
    UC6["Export 3:4 Trip Photo Poster"]
    UC7["Switch Language (EN / BN)"]

    T --> UC1
    T --> UC2
    T --> UC3
    T --> UC4
    T --> UC5
    T --> UC6
    T --> UC7
```

### B.2 Entity-Relationship Diagram (`CholoDatabase`)
```mermaid
erDiagram
    TripEntity ||--o{ ActivityItemEntity : "has (CASCADE)"
    TripEntity ||--o{ PackingItemEntity : "has (CASCADE)"
    TripEntity {
        Long id PK
        String title
        String destination
        Long startDateEpochDay
        Long endDateEpochDay
        String notes
    }
    ActivityItemEntity {
        Long id PK
        Long tripId FK
        Int dayNumber
        String title
        String locationName
        Int startMinuteOfDay
        Int endMinuteOfDay
        Boolean isPrayerSensitive
    }
    PackingItemEntity {
        Long id PK
        Long tripId FK
        String name
        String category
        Boolean isPacked
    }
    SavedPlaceEntity {
        Long id PK
        String name
        String district
        Double latitude
        Double longitude
        String category
        String notes
    }
```

### B.3 Data Flow Diagram (Itinerary Generation & Validation)
```mermaid
flowchart LR
    U["User Input<br/>(Destination, Days, Budget BDT)"] --> EV["ExploreViewModel"]
    EV --> OM["OpenMeteoApiService"]
    EV --> AI["AiItineraryService"]
    AI --> DB[("CholoDatabase (Room)")]
    DB --> IV["ItineraryViewModel"]
    AL["AladhanApiService"] --> VAL["TimelineConflictValidator"]
    IV --> VAL
    VAL --> UI["ItineraryScreen"]
```

---

## Appendix C: To Be Determined List
The following items are deferred to **Cholo v2.0**:
1. **Live Cloud LLM API Key Provisioning:** Secure backend proxy for `GROQ_API_KEY` / `GEMINI_API_KEY` instead of local environment variables.
2. **Real-Time Transport Booking:** Integration with Bangladesh Railway / inter-district bus ticketing APIs.
3. **Collaborative Group Trips:** Cloud-synced multi-user itinerary editing and shared expense splitting in BDT.
