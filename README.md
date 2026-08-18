# ⚡ J.A.R.V.I.S AI — Android App

> Just A Rather Very Intelligent System — Iron Man style AI Assistant

## ✨ Features
- 🎙️ Voice recognition (tap orb to speak)
- 🤖 Gemini AI powered responses (streams in real-time)
- 📱 Open any app by voice
- 📞 Make calls by name
- 💬 Send WhatsApp messages
- 🔦 Control flashlight, volume
- ⏰ Set alarms & timers
- 🌐 Web search
- 📷 Open camera
- 🔔 Read notifications
- 🎨 Iron Man HUD animations, orb, particles, radar

---

## 🚀 Setup & Build

### Step 1 — Fork/Clone this repo
```bash
git clone https://github.com/YOUR_USERNAME/JarvisAI.git
```

### Step 2 — Add Gemini API Key as GitHub Secret
1. Go to your repo → **Settings** → **Secrets and variables** → **Actions**
2. Click **New repository secret**
3. Name: `GEMINI_API_KEY`
4. Value: Your key from [Google AI Studio](https://aistudio.google.com/app/apikey)

### Step 3 — Push to GitHub
```bash
git add .
git commit -m "Initial Jarvis AI"
git push origin main
```

### Step 4 — Download APK
1. Go to **Actions** tab in your repo
2. Click the latest workflow run
3. Download `jarvis-ai-debug` artifact
4. Install APK on your Android device

---

## 📁 Project Structure
```
JarvisAI/
├── app/src/main/java/com/jarvis/ai/
│   ├── data/
│   │   ├── local/          # Room database
│   │   ├── remote/         # Gemini API
│   │   └── repository/     # Data layer
│   ├── di/                 # Hilt DI
│   ├── domain/model/       # Data models + commands
│   ├── presentation/
│   │   ├── ui/
│   │   │   ├── components/ # Orb, HUD, animations
│   │   │   ├── screens/    # MainActivity, Splash
│   │   │   └── theme/      # Colors, Typography
│   │   └── viewmodel/
│   ├── service/            # Accessibility, Notifications, Foreground
│   └── utils/              # CommandParser, CommandExecutor, SpeechManager
└── .github/workflows/build.yml
```

---

## 🎤 Voice Commands (Examples)
- *"Hey Jarvis, open WhatsApp"*
- *"Call Mom"*
- *"Send message to John — I'll be late"*
- *"Search quantum computing on web"*
- *"Set alarm for 7 AM"*
- *"Turn on flashlight"*
- *"Volume up"*
- *"Take screenshot"*
- *"What's the weather today?"*
- *"Explain black holes"*

---

## ⚙️ First Launch Permissions
Grant these when prompted:
- Microphone (voice)
- Contacts (calls/messages)
- Phone (make calls)
- Camera
- Location
- Notifications

Also enable in Settings:
- **Accessibility** → Jarvis AI
- **Notification Access** → Jarvis AI

---

## 🛠️ Tech Stack
- Kotlin + Jetpack Compose
- Gemini 1.5 Flash API
- Hilt DI
- Room Database
- MVVM + Clean Architecture
- Android SpeechRecognizer + TTS
- GitHub Actions CI/CD
