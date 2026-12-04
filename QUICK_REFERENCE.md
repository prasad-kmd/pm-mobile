# Quick Reference Guide

## 🚀 Quick Start

### Prerequisites
- Android Studio Ladybug (2024.2+) or newer
- JDK 17
- Android SDK 35

### Setup (5 minutes)
```bash
# 1. Clone repository
git clone https://github.com/prasad-kmd/pm-mobile.git
cd pm-mobile

# 2. Set SDK location
echo "sdk.dir=/path/to/Android/Sdk" > local.properties

# 3. Build debug APK
./build.sh debug

# 4. Install on device
adb install app/build/outputs/apk/debug/app-debug.apk
```

---

## 📱 Build Commands

### Using Build Script (Recommended)
```bash
# Debug build
./build.sh debug

# Release build
./build.sh release

# Clean build
./build.sh clean

# Run tests
./build.sh test

# Signed release
./build.sh signed

# Show info
./build.sh info
```

### Using Gradle Directly
```bash
# Debug APK
./gradlew assembleDebug

# Release APK
./gradlew assembleRelease

# Clean
./gradlew clean

# Tests
./gradlew test

# Install debug
./gradlew installDebug
```

---

## 🏗️ Project Structure

### Key Directories
```
pm-mobile/
├── app/                    # Main app module
├── core/                   # Core libraries
│   ├── auth/              # Authentication
│   ├── database/          # Room database
│   ├── design-system/     # Material You theme
│   ├── model/             # Domain models
│   ├── network/           # Retrofit APIs
│   └── repository/        # Data repositories
└── feature/               # Feature modules
    ├── home/              # Home & content
    ├── settings/          # Settings
    └── cinema/            # Cinema Studio
```

### Important Files
```
README.md                  # Full documentation
CHANGELOG.md              # Version history
PROJECT_SUMMARY.md        # Project overview
build.sh                  # Build script
local.properties          # SDK location
app/build.gradle.kts      # App configuration
app/proguard-rules.pro    # Release optimization
```

---

## 🔧 Configuration

### Environment Variables
Create `local.properties`:
```properties
sdk.dir=/path/to/Android/Sdk
```

### Optional: Firebase
Add `app/google-services.json` for Firebase features

### Optional: API Keys
For TMDB API (Cinema feature):
```kotlin
// In app/build.gradle.kts
buildConfigField("String", "TMDB_API_KEY", "\"your-key-here\"")
```

---

## 📦 Build Variants

### Debug
- Local API endpoints
- No minification
- Debug suffix: `.debug`
- APK: ~15MB
- Use for development

### Release
- Production endpoints
- Full minification
- ProGuard obfuscation
- APK: ~8-10MB
- Use for distribution

---

## 🧪 Testing

### Run All Tests
```bash
./build.sh test
```

### Unit Tests Only
```bash
./gradlew test
```

### Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

### Lint Check
```bash
./gradlew lint
```

---

## 🎨 Key Features

### Public (17 features)
- Home dashboard
- Content lists (6 types)
- Search with debouncing
- Glossary browser
- Taxonomy browser
- Comments system
- Bookmarks
- Contact form
- Reader mode
- Offline support

### Admin (6 features)
- TOTP authentication
- Admin dashboard
- Cinema Studio (TMDB)
- Content Insights
- Invoice Studio
- Comment Moderation

---

## 📊 Stats

| Metric | Value |
|--------|-------|
| Files | 159 |
| Kotlin Files | 105 |
| Lines of Code | 10,681 |
| Modules | 11 |
| Screens | 30+ |
| Min SDK | 26 (Android 8.0) |
| Target SDK | 35 (Android 15) |
| Debug APK | ~15MB |
| Release APK | ~8-10MB |

---

## 🐛 Troubleshooting

### Build Fails: SDK Not Found
```bash
# Fix: Set SDK path
echo "sdk.dir=/path/to/sdk" > local.properties
```

### Build Fails: Out of Memory
```bash
# Fix: Increase Gradle memory
export GRADLE_OPTS="-Xmx4g"
```

### APK Too Large
```bash
# Fix: Use release build
./build.sh release
```

### Tests Fail
```bash
# Fix: Clean and rebuild
./build.sh clean
./build.sh test
```

---

## 📱 Installation

### Via ADB
```bash
# Debug
adb install app/build/outputs/apk/debug/app-debug.apk

# Release
adb install app/build/outputs/apk/release/app-release.apk
```

### Via Android Studio
1. Open project in Android Studio
2. Select device/emulator
3. Click Run (▶) button

---

## 🔐 Admin Access

### Default Credentials
- **Username:** Set in website backend
- **Password:** Set in website backend
- **TOTP:** Required for 2FA

### Login Flow
1. Navigate to Settings
2. Tap "Admin Login"
3. Enter username/password
4. Enter TOTP code
5. Access admin dashboard

---

## 📚 Documentation

### Quick Links
- **README.md** - Full setup guide
- **CHANGELOG.md** - Version history
- **PROJECT_SUMMARY.md** - Project overview
- **PHASE1-7_SUMMARY.md** - Phase details

### KDoc
All public APIs have KDoc comments. View in Android Studio or generated docs.

---

## 🎯 Common Tasks

### Add New Content Type
1. Add to `ContentType` enum in `core/model/Content.kt`
2. Create screen in `feature/home/content/`
3. Add navigation route in `app/navigation/NavRoutes.kt`
4. Add to navigation graph in `app/navigation/PMNavGraph.kt`

### Add New API Endpoint
1. Add method to appropriate service in `core/network/api/`
2. Create repository method in `core/repository/`
3. Use in ViewModel

### Add New Screen
1. Create composable in appropriate feature module
2. Add ViewModel (if needed)
3. Add navigation route
4. Add to navigation graph

---

## 🚀 Deployment

### Pre-Release Checklist
- [ ] All tests pass
- [ ] Lint clean
- [ ] No TODOs in code
- [ ] Documentation updated
- [ ] Version bumped
- [ ] CHANGELOG updated
- [ ] Release APK built
- [ ] Tested on devices

### Release Process
1. Update version in `app/build.gradle.kts`
2. Update `CHANGELOG.md`
3. Build signed APK: `./build.sh signed`
4. Test on multiple devices
5. Deploy to distribution
6. Tag in Git

---

## 💡 Tips & Tricks

### Speed Up Build
```bash
# Use Gradle daemon
./gradlew --daemon

# Parallel execution
./gradlew assembleDebug --parallel

# Configure on demand
./gradlew assembleDebug --configure-on-demand
```

### Debug Compose
```kotlin
// Enable Compose debugger
// In Android Studio: Tools -> Compose -> Layout Inspector
```

### Profile Performance
```bash
# Use Android Profiler
# Profile -> CPU/Memory/Network
```

---

## 📞 Support

### Issues
Report at: https://github.com/prasad-kmd/pm-mobile/issues

### Questions
Check documentation first, then ask in Issues.

### Contributing
1. Fork repository
2. Create feature branch
3. Make changes
4. Submit pull request

---

**Happy Coding! 🎉**

*Last Updated: December 5, 2025*
