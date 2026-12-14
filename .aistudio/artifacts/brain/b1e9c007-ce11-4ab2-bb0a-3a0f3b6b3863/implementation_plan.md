# Sufiya AI — Companion App for Infinix GT 30 (Android 16)

A dark-themed, cyber-neon personal AI companion app named **Sufiya AI**, tailored for the Infinix GT 30 gaming aesthetic running Android 16. The app features conversational AI powered by Gemini, seamless Hindi, English, and Hinglish multilingual switching, voice input/output, interactive feminine avatar presence, and persistent local chat history.

---

## User Review & Critical Decisions

> [!IMPORTANT]
> The clarifying questions were dismissed, so standard recommended defaults tailored for the **Infinix GT 30** running **Android 16** have been selected:
> - **Visual Direction**: Dark cyber-luxe theme with neon cyan (`#00F0FF`) and energetic electric amber/rose (`#FF0055` / `#FFB800`) accents matching the Infinix GT series design language.
> - **Avatar Representation**: Dynamic animated avatar widget with state-responsive pulsing rings (Idle, Listening, Thinking, Speaking) alongside a high-fidelity generated companion portrait.
> - **Voice Interaction**: Native Android `SpeechRecognizer` for microphone input with graceful fallback, plus Android `TextToSpeech` (TTS) for vocalized responses in Hindi and English.
> - **AI Integration**: Gemini 3.5 Flash via secure REST endpoint with API key loaded via `BuildConfig.GEMINI_API_KEY` (configured via AI Studio Secrets).
> - **Persistence**: Local Room database for fast offline conversation history and settings persistence.

---

## 1. Overview & Core Concept

- **What It Does**: Sufiya AI is a responsive, empathetic, and culturally aware companion assistant. Users can talk or text with Sufiya in **Hindi (हिंदी)**, **English**, or colloquial **Hinglish** (e.g., *"Sufiya, aaj ka weather kaisa hai?"*). Sufiya replies in the matching dialect and tone with real-time streaming/typing feel and audio playback.
- **Target Device & Platform**: Optimized for Infinix GT 30 (high refresh rate display, gaming-inspired geometric styling, Android 16 / API 36 edge-to-edge support).
- **Key Value**: A fast, visually striking on-device conversational interface with zero latency hiccups, resilient offline handling, and authentic multilingual communication.

---

## 2. User Experience & Visual Design

### Key User Flows
1. **Home & Active Chat**:
   - Top Bar: Sufiya AI badge, status indicator ("Online & Listening"), quick language switcher chip (EN / HI / HINGLISH), and Settings cog icon.
   - Companion Header: High-fidelity feminine avatar with glowing orbital status rings reflecting AI state (Idle, Listening, Thinking, Speaking).
   - Message Stream: Bubble list with user queries (neon-bordered dark card) and Sufiya responses (soft surface card with copy, re-listen, and timestamp actions).
   - Bottom Input Dock: Pill-shaped message field, active microphone button with voice-wave animation, and tactile send button.
2. **Speech Interaction**:
   - Tapping mic triggers speech recognition with a real-time listening sheet/wave overlay. Transcribed speech automatically populates the input or sends directly.
   - Speaker button on any Sufiya response reads aloud using Android TTS configured to Hindi/English voices.
3. **Settings Screen**:
   - System persona tone adjustment (Friendly, Professional, Playful, Cyberpunk).
   - Default response language (Hindi, English, Hinglish).
   - Voice audio autoplay toggle.
   - API Key configuration status indicator.
   - Clear conversation history action with confirmation dialog.

### Visual Identity & Theme
- **Theme**: Cyber-Luxe Dark (Deep Onyx `#0D0E15`, Carbon Surface `#161824`, Neon Cyan `#00F5FF`, Cyber Magenta `#FF2A6D`).
- **Typography**: Clean, readable typography with crisp weights, adhering strictly to Android 16 Dynamic Insets & Material 3 guidelines.
- **Micro-Interactions**: Spring physics on message arrivals, subtle pulsing glow on the avatar while Sufiya generates responses, and tactile haptic vibration on button taps.

---

## 3. Key Product Decisions & Trade-Offs

- **Decision 1: Direct Gemini REST API vs Firebase AI**
  - *Chosen*: Direct REST client using Retrofit/OkHttp targeting `gemini-3.5-flash` with `BuildConfig.GEMINI_API_KEY`.
  - *Why*: Instant, zero-friction setup without requiring complex external Firebase project binding, while providing strict prompt engineering for Hindi/Hinglish/English fidelity.
- **Decision 2: Multilingual Support Strategy (Hindi / English / Hinglish)**
  - *Chosen*: System prompt instruction matrix that dynamically injects the chosen language preference into each Gemini API request context, ensuring Sufiya naturally replies in fluent Devanagari Hindi, Romanized Hinglish, or clear English.
- **Decision 3: Voice Architecture**
  - *Chosen*: Android native `SpeechRecognizer` for input + native `android.speech.tts.TextToSpeech` for output.
  - *Why*: Does not consume extra external API quotas, works with zero latency, and supports Indian English and Hindi locales natively installed on modern Android 16 devices.
- **Decision 4: Local Persistence via Room**
  - *Chosen*: Room Database (`MessageEntity`, `ConversationDao`) with Flow-based reactive queries.
  - *Why*: Instant UI startup, message persistence across restarts, and offline searchability without requiring cloud login credentials.

---

## 4. Technical Architecture & Data Strategy

### System Architecture Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                       Sufiya AI UI                          │
│                                                             │
│   ┌───────────────────────┐       ┌──────────────────────┐  │
│   │     ChatScreen        │       │    SettingsScreen    │  │
│   │  - AvatarStatusWidget │       │  - Language Selector │  │
│   │  - MessageBubbleList  │       │  - Persona Tone      │  │
│   │  - VoiceInputBar      │       │  - History Clearer   │  │
│   └───────────┬───────────┘       └──────────┬───────────┘  │
│               │                              │              │
│               └──────────────┬───────────────┘              │
│                              ▼                              │
│                    SufiyaViewModel                          │
│     (StateFlow: Messages, AIState, Language, VoiceState)    │
│            │                             │                  │
│            ▼                             ▼                  │
│   ┌──────────────────┐          ┌───────────────────────┐   │
│   │  AudioService    │          │  SufiyaRepository     │   │
│   │  - SpeechRecog   │          │  - Room Database      │   │
│   │  - TextToSpeech  │          │  - Gemini REST Client │   │
│   └──────────────────┘          └───────────┬───────────┘   │
└─────────────────────────────────────────────┼───────────────┘
                                              ▼
                         ┌─────────────────────────────┐
                         │    Gemini 3.5 Flash API     │
                         │ (System Instruction Matrix) │
                         └─────────────────────────────┘
```

### Data Entities & State Model
- **`ChatMessage`**: `id`, `text`, `sender` (`USER` vs `SUFIYA`), `timestamp`, `language`, `isError`.
- **`AIState`**: `IDLE`, `LISTENING`, `THINKING`, `SPEAKING`, `ERROR`.
- **`AppLanguage`**: `ENGLISH`, `HINDI`, `HINGLISH`.
- **`SufiyaUiState`**: `messages`, `currentLanguage`, `aiState`, `inputText`, `isTtsEnabled`, `errorMessage`.

---

## Phased Implementation Milestones

### Milestone 1: App Foundation & Core Interface
1. Update `metadata.json` and `strings.xml` to "Sufiya AI".
2. Configure permissions in `AndroidManifest.xml` (`INTERNET`, `RECORD_AUDIO`).
3. Generate high-quality feminine avatar asset (`img_sufiya_avatar.png`) and modern adaptive app icon.
4. Build `Theme.kt` with Infinix GT inspired cyber-luxe dark palette.
5. Implement Room database (`AppDatabase`, `ChatMessageEntity`, `ChatDao`).
6. Build `SufiyaViewModel` managing chat state, language toggle, and TTS/STT hooks.
7. Construct complete `ChatScreen` with feminine avatar header, glowing state indicator, message history list, voice input button, and language selector.
8. Construct `SettingsScreen` with persona settings and conversation controls.

### Milestone 2: Gemini API Integration & Multilingual Engine
1. Configure `.env.example` with `GEMINI_API_KEY`.
2. Implement Retrofit network layer with Moshi/JSON serialization for `gemini-3.5-flash:generateContent`.
3. Build prompt engineering pipeline for Hindi, English, and natural Hinglish dialect responses.
4. Implement native `SpeechRecognizer` launcher with permission checks and `TextToSpeech` playback engine.
5. Integrate error handling, retry states, and offline feedback.
6. Verify compilation and test suite with Robolectric.
