# Changelog

All notable changes to PM-Mobile will be documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.0.0/),
and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [1.0.0] - 2025-12-05

### Added
#### Phase 1: Foundation
- Android project setup with Gradle Kotlin DSL
- Multi-module architecture (app, core, feature)
- Material You theme with dynamic colors
- Jetpack Navigation with type-safe routes
- Hilt dependency injection setup
- App icon from website favicon
- Bottom navigation with 5 tabs

#### Phase 2: Data Layer
- Retrofit API services for Notion, Admin, Cinema, Contact
- Room database with offline-first caching
- Repository pattern implementation
- Kotlinx Serialization for all models
- Network monitoring and connectivity checks
- Flow-based reactive data streams

#### Phase 3: Public Content
- Home dashboard with profile card
- Content list screens for all 6 types
- Content detail with Notion block renderer
- Search screen with debounced input
- Glossary browser with A-Z navigation
- Taxonomy browser (Categories & Tags)
- Resume screen with formatted CV
- Legal pages (Privacy, Terms, Disclaimer)
- Notion block renderer (15 block types)

#### Phase 4: Interactions
- Comments system with Firebase Realtime DB
- Bookmarks with Room storage
- Contact form with validation
- Reader mode with font controls
- Share functionality (Android Intent)
- Discussion bottom sheet
- Bookmark toggle functionality

#### Phase 5: Admin Features
- Admin authentication with TOTP 2FA
- Admin dashboard with stats
- Cinema Studio admin screen
- Content Insights dashboard
- Invoice Studio management
- Comment moderation queue
- Cache management (purge)
- Protected admin routes
- Session management

#### Phase 6: Cinema Studio
- Cinema home with 4 sections (Trending, Popular, Recent, Watchlist)
- Search with 500ms debounce
- Detail screen with backdrop and metadata
- Person detail with biography
- Watchlist management
- TMDB API integration
- Material 3 design throughout

#### Phase 7: Polish & Release
- Enhanced ProGuard rules for release builds
- Comprehensive documentation
- Offline caching improvements
- Performance optimizations
- Error handling enhancements
- Production-ready configuration
- Signed APK build support

### Architecture
- Clean Architecture with MVVM pattern
- Repository pattern for data management
- Offline-first strategy with Room cache
- Reactive UI with StateFlow
- Type-safe navigation
- Modular design for scalability

### Security
- Scrypt password hashing
- TOTP two-factor authentication
- Encrypted session storage
- HTTPS-only communication
- ProGuard obfuscation
- No sensitive data in logs

### Performance
- Image caching with Coil
- Debounced search
- Lazy loading in lists
- Efficient state management
- Optimized database queries
- Minified release builds

### Compatibility
- Min SDK: 26 (Android 8.0)
- Target SDK: 35 (Android 15)
- Device coverage: ~95%
- Screen sizes: Phones and tablets
- Material You on Android 12+

### Known Limitations
- Reader mode requires content object (Phase 4)
- Bookmark button not wired in detail screen
- Cinema cache is network-only
- Search limited to cached content

## [Unreleased]

### Planned
- Home screen widgets
- Push notifications
- Full offline mode with sync
- Crash reporting integration
- Multi-language support
- Accessibility improvements
- Performance monitoring

---

## Version History

### Version Naming Convention
- **MAJOR**: Breaking changes, major feature additions
- **MINOR**: New features, backward compatible
- **PATCH**: Bug fixes, minor improvements

### Release Process
1. Update version in `app/build.gradle.kts`
2. Update CHANGELOG.md
3. Create signed APK
4. Test on multiple devices
5. Deploy to distribution channel
6. Tag release in Git

### Support Policy
- Latest major version: Full support
- Previous major version: Security fixes only
- Older versions: No support

---

For detailed information about each phase, see the phase summary documents:
- `PHASE1_SUMMARY.md`
- `PHASE2_SUMMARY.md`
- `PHASE3_SUMMARY.md`
- `PHASE4_SUMMARY.md`
- `PHASE5_SUMMARY.md`
- `PHASE6_SUMMARY.md`
- `PHASE7_SUMMARY.md`
