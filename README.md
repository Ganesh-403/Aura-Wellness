# Aura Wellness

Aura Wellness is a mindful Android application designed to help users reclaim their time, improve their focus, and build healthier digital habits. Instead of doomscrolling through endless feeds, Aura Wellness gently intervenes when distracting apps are opened and offers gamified wellness quests and AI-guided check-ins.

## ✨ Features

- **Mindful Interventions:** Monitors specific distracting applications (e.g., Instagram, YouTube Shorts) utilizing Android Accessibility Services, softly intervening before the user falls into a distraction loop.
- **AI-Powered Check-Ins:** Uses Google's Gemini AI API to provide contextual, dynamically generated interventions. Adjust the tone of the interventions to your liking: Gentle, Energetic, or Strict.
- **Doomscrolling "Arena":** Tracks the time you've reclaimed from standard fast-paced media feeds and turns that data into positive reinforcement. 
- **Wellness Quests:** Encourages healthy offline behaviors through daily gamified quests such as breathing exercises, stretching, hydration tracking, and gratitude journaling.
- **Local Privacy & Persistence:** Your usage data, streaks, and focus metrics are stored entirely locally on your device via Room Database.

## 🛠 Tech Stack

- **Language:** Kotlin
- **UI Toolkit:** Jetpack Compose & Material Design 3
- **Local Database:** Room (SQLite)
- **Architecture:** MVVM (Model-View-ViewModel) + Clean Architecture
- **Network & AI:** Retrofit, OkHttp, and direct integration with the Gemini API (using `gemini-3.5-flash`).

## 🚀 Getting Started

### Prerequisites
- [Android Studio](https://developer.android.com/studio) (latest stable version)
- JDK 17+
- A Google Gemini API Key

### Setting up the Environment
To run the project, you need to provide your own Gemini API Key.
1. Duplicate `.env.example` (or create a new `.env` file in the root directory).
2. Inside `.env`, add your API key:
   ```env
   GEMINI_API_KEY=your_actual_api_key_here
   ```
   *Note: `.env` is intentionally ignored in source control to keep your credentials safe.*

### Building the Project
1. Clone the repository.
2. Open the project in Android Studio.
3. Allow Gradle to sync the dependencies.
4. Run the application on your Android device or emulator. **Note:** To test the intervention features, you will need to grant the app Accessibility permissions when prompted.

## 🛡️ Privacy First
Aura Wellness requires accessibility permissions to detect when configured distracting applications are launched. It does not monitor screen contents, type logs, or persist the data outside your device. All tracking is maintained via a secure, local Room database. 

---
*Built to help you reclaim your focus and live mindfully.*
