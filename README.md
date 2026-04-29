# HappyEnv

An Android citizen science application for community-driven environmental reporting, built with Kotlin and Jetpack Compose. Citizens photograph, categorize, and geo-tag urban and environmental issues — pollution, infrastructure damage, neglected green spaces — and the community validates and prioritizes them through a **proximity-gated endorsement system**.

![Android](https://img.shields.io/badge/Android-API%2024%2B-brightgreen?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-blueviolet?logo=kotlin&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-BaaS-orange?logo=firebase&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-UI-blue?logo=jetpackcompose&logoColor=white)

---

## Overview

HappyEnv lets any citizen submit a geo-tagged report directly from their phone. Reports appear in real time on an interactive map and in a sortable list, giving both residents and local authorities a continuously updated, priority-ranked picture of issues in their area.

What sets HappyEnv apart from traditional 311-type platforms is its **geo-validated endorsement mechanism**: a user can only upvote a report if their device is physically within **50 metres** of the reported location, computed via the Haversine formula. This ensures that priority scores reflect genuine local community interest rather than passive online engagement.

---

## Features

- **Authentication** — registration and login via Firebase Authentication (email/password); password recovery flow included
- **Geo-validated report creation** — submit a report (photo, category, description, map pin) only when physically within 50 m of the target location
- **Interactive map** — reports rendered as coloured circle markers; colour intensity signals priority level (endorsement count); marker clustering at low zoom levels
- **Category filter** — narrow reports to one of six predefined categories on both the map and the list view
- **List view** — card layout showing thumbnail, time elapsed since posting, endorsement count, description excerpt, and distance from the user
- **Sort** — order the list ascending or descending by creation date or by endorsement count
- **Proximity-gated upvoting** — endorse a report from its detail screen or directly from the map info popup, gated by the same 50 m rule
- **Report detail** — full photo, description, creation date, author name, endorsement count, and embedded mini-map of the exact location
- **Profile management** — edit first and last name; sign out
- **Real-time sync** — all writes propagate instantly to every connected client through Firebase Realtime Database and Cloud Firestore listeners

---

## Screenshots

> Place the images listed below in a `screenshots/` folder at the repo root.

### Authentication — Login & Registration

<p align="center">
  <img src="screenshots/signupuidesign.png" width="620" alt="Login and Registration screens"/>
</p>

### Create a Report

<p align="center">
  <img src="screenshots/environmentreportsuidesign.png" width="620" alt="Report creation form and submission confirmation"/>
</p>

### Interactive Map

<p align="center">
  <img src="screenshots/mapuidesign.png" width="800" alt="Map view — all reports, category filter applied, and report info popup"/>
</p>

### Reports List & Detail

<p align="center">
  <img src="screenshots/sesizariadaugate.png" width="620" alt="Sortable report list and individual report detail screen"/>
</p>

---

## Architecture

HappyEnv follows the **MVVM** pattern within a **Single-Activity** shell. Navigation Compose manages all screen transitions declaratively. Firebase acts as a serverless BaaS, eliminating the need for a custom backend.

<p align="center">
  <img src="screenshots/diagrama_arhitectura_aplicatiei.png" width="800" alt="Client–Server architecture: Jetpack Compose UI → ViewModel → Repository → Firebase BaaS + Google Maps"/>
</p>

Data flows unidirectionally:

```
Composable UI  →  ViewModel (StateFlow)  →  Repository  →  Firebase / Google Maps SDK
```

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Kotlin |
| UI framework | Jetpack Compose |
| Architecture pattern | MVVM · Single-Activity · Navigation Compose |
| Async & concurrency | Kotlin Coroutines · StateFlow |
| Dependency injection | Koin |
| Runtime permissions | Accompanist Permissions |
| Authentication | Firebase Authentication |
| Primary datastore | Firebase Realtime Database |
| Endorsements (Many-to-Many) | Cloud Firestore |
| Media storage | Firebase Cloud Storage |
| Maps & geocoding | Google Maps SDK for Android |
| Build system | Gradle with Kotlin DSL · AGP 8.x |
| Min SDK | API 24 — Android 7.0 (covers ~98.5 % of active devices) |

---

## Report Categories

Reports are classified into six predefined categories used for filtering and visual distinction on the map:

- Green Spaces
- Urban Furniture
- Parking
- Waste
- Insects & Animals
- Street Maintenance
