# Nitin AI — YouTube Autopilot

Private, single-user Android app for operating the **Shocking Facts Hindi TV** YouTube channel.

## Product direction
- No in-app login or multi-user SaaS features.
- Focus on amazing facts / science / mystery Hindi Shorts.
- Minimal interface; prioritize working integrations.
- Requested publishing mode: fully automatic.
- Upload frequency should be decided from channel performance.
- Every upload must pass factual, copyright/licensing, originality and quality checks.

## Current Android build
The existing MyBrows Android project has been repurposed with a first native dashboard:
- Channel shortcut
- Locally saved starter topic selection
- Requested Autopilot configuration display
- YouTube API setup shortcut
- YouTube Studio shortcut

**Important:** Starter topics are local examples, not live AI research. YouTube OAuth, YouTube Data/Analytics API, OpenAI, Gemini, media sourcing, video rendering and automatic publishing are not connected yet. The dashboard does not upload videos.

## Required next integrations
1. Google Cloud project with YouTube Data API v3 and OAuth consent/client configuration.
2. YouTube Analytics API authorization for channel reporting.
3. Secure server-side secrets and token storage (never embed API keys or OAuth client secrets in the Android APK).
4. OpenAI and Gemini API credentials.
5. Video pipeline with licensed footage, narration, captions, rendering and checks.
6. Upload queue with scheduling, retries, quota handling and publish audit logs.

## Security
This is a personal app, but removing app login does not make embedded credentials safe. Keep provider secrets and refresh tokens on a protected backend. Use HTTPS and least-privilege OAuth scopes.
