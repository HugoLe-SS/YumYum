# 📱 YumYum

A modern Android starter project with **multi-module architecture**, built using the latest Android development tools and best practices.

---

## 🚀 Features

- ✅ **Hilt** dependency injection setup
- 🎨 **Jetpack Compose** UI framework configured
- 🔥 **Firebase Module** with:
    - Authentication (Auth)
    - Firestore Database
    - Realtime Database
    - Cloud Storage
- 🪐 **Supabase** integration (Auth, Database, Functions, Storage)
- 🌐 **Network Module** powered by **Retrofit & OkHttp**
- 💾 **Room Database** structure (`AppDB`) implemented
- 🧩 **Multi-Module Architecture**:
    - `app`
    - `network`
    - `datasource`
    - `design`
    - `utilities`
- ⚙️ Build files pre-configured with all required dependencies

---

## 🛠 Tech Stack

- **Kotlin** (with Coroutines & Flows)
- **Jetpack Compose** for UI
- **Hilt** for Dependency Injection
- **Firebase** (Auth, Firestore, Realtime DB, Storage)
- **Supabase** (Auth, Database, Storage, Functions)
- **Retrofit + OkHttp** for networking
- **Room** for local persistence
- **Modular Architecture** for scalability

---

## 📂 Module Overview

- **app** → Main entry point, navigation & app-level UI
- **network** → Retrofit/OkHttp + API layer
- **datasource** → Local & remote data sources
- **design** → UI theme, colors, typography, components
- **utilities** → Shared utils & common helpers

---

## ⚡️ Getting Started

1. Clone the repository:
   ```bash
   git clone https://github.com/your-username/YumYum.git