# PM-Mobile - Prasad Madhuranga's Engineering Portfolio App

A native Android application built with Kotlin and Jetpack Compose, featuring Material You design, offline-first architecture, and comprehensive admin features.

## 📱 Features

### Public Features
- **Content Management**: Blog, Articles, Tutorials, Projects, Glossary, News
- **Notion CMS Integration**: Real-time content from Notion databases
- **Offline Support**: Room database caching with offline-first strategy
- **Material You**: Dynamic colors and adaptive theming
- **Comments System**: Firebase Realtime Database integration
- **Bookmarks**: Local bookmark storage
- **Search**: Full-text search across all content
- **Reader Mode**: Distraction-free reading experience
- **Share**: Native Android sharing
- **Contact Form**: Direct contact submission

### Admin Features (Protected)
- **Admin Authentication**: TOTP 2FA with scrypt hashing
- **Cinema Studio**: TMDB integration for movies/TV shows
- **Content Insights**: Analytics dashboard
- **Invoice Management**: Create and manage invoices
- **Comment Moderation**: Approve/reject comments
- **Cache Management**: Purge content cache

## 🛠️ Tech Stack

### Architecture
- **Language**: Kotlin 2.1.0
- **Min SDK**: 26 (Android 8.0 Oreo)
- **Target SDK**: 35 (Android 15)
- **Pattern**: Clean Architecture + MVVM + Repository

### Core Libraries
- **UI**: Jetpack Compose + Material 3
- **Navigation**: Type-safe Navigation Compose
- **DI**: Hilt (Dagger)
- **Networking**: Retrofit 2 + OkHttp 4
- **Database**: Room Database
- **Async**: Coroutines + Flow
- **Serialization**: Kotlinx Serialization
- **Image Loading**: Coil 3
- **Firebase**: Realtime Database
- **Auth**: EncryptedSharedPreferences + DataStore

## 📦 Project Structure

```
pm-mobile/
├── app/                          # Main application module
├── core/
│   ├── auth/                     # Authentication logic
│   ├── common/                   # Shared utilities
│   ├── database/                 # Room database
│   ├── design-system/            # Material You theme
│   ├── model/                    # Domain models
│   ├── network/                  # Retrofit APIs
│   └── repository/               # Data repositories
└── feature/
    ├── home/                     # Home feature
    ├── settings/                 # Settings feature
    └── cinema/                   # Cinema feature
```

## 🚀 Building the App

### Prerequisites
- Android Studio Ladybug (2024.2+) or newer
- JDK 17
- Android SDK 35
- Kotlin 2.1.0

### Setup
1. Clone the repository:
   ```bash
   git clone https://github.com/prasad-kmd/pm-mobile.git
   cd pm-mobile
   ```

2. Set SDK location in `local.properties`:
   ```properties
   sdk.dir=/path/to/Android/Sdk
   ```

3. Configure Firebase (optional):
   - Add your `google-services.json` to `app/` directory

4. Build the app:
   ```bash
   ./gradlew assembleDebug
   ```

### Build Variants

**Debug Build**:
```bash
./gradlew assembleDebug
```
- Unminified code
- Application ID suffix: `.debug`
- Local API endpoints

**Release Build**:
```bash
./gradlew assembleRelease
```
- Minified and obfuscated
- Optimized resources
- Production API endpoints
- Requires signing key

### Generate Signed APK
1. Create a keystore:
   ```bash
   keytool -genkey -v -keystore release-key.jks -keyalg RSA -keysize 2048 \
   -validity 10000 -alias pm-mobile
   ```

2. Add signing config to `app/build.gradle.kts`:
   ```kotlin
   signingConfigs {
       create("release") {
           storeFile = file("release-key.jks")
           storePassword = "your-store-password"
           keyAlias = "pm-mobile"
           keyPassword = "your-key-password"
       }
   }
   
   buildTypes {
       release {
           signingConfig = signingConfigs.getByName("release")
       }
   }
   ```

3. Build signed APK:
   ```bash
   ./gradlew assembleRelease
   ```

## 📱 Usage

### First Launch
1. App loads with splash screen
2. Home dashboard displays recent content
3. Content is cached locally for offline access

### Admin Access
1. Navigate to Settings
2. Tap "Admin Login"
3. Enter credentials (TOTP 2FA required)
4. Access admin dashboard with all tools

### Navigation
- **Bottom Navigation**: Home, Search, Saved, More
- **Top App Bar**: Context-aware actions
- **Back Button**: System navigation
- **Deep Links**: Direct content access

## 🔐 Security

### Authentication
- Scrypt password hashing (N=16384, r=8, p=1)
- TOTP two-factor authentication
- Session-based authentication
- Trusted device support

### Data Protection
- Encrypted session storage
- Secure network communication (HTTPS)
- No sensitive data in logs (release builds)
- ProGuard obfuscation

## 🎨 Design System

### Material You
- Dynamic colors (Android 12+)
- Adaptive theming
- Light/Dark mode
- Custom typography (Outfit)

### Color Palette
- Primary: Dynamic from wallpaper
- Surface: Semantic tokens
- Error: Material 3 standard
- Custom: Brand-aligned colors

## 📊 Data Flow

```
UI (Compose)
    ↓
ViewModel (StateFlow)
    ↓
Use Cases
    ↓
Repository
    ↓
├── Network (API)
├── Database (Room)
└── Firebase (RTDB)
```

## 🧪 Testing

### Unit Tests
```bash
./gradlew test
```

### Instrumented Tests
```bash
./gradlew connectedAndroidTest
```

## 📝 Configuration

### Environment Variables
Create `local.properties`:
```properties
sdk.dir=/path/to/sdk
WEBSITE_BASE_URL=https://your-domain.com
FIREBASE_DATABASE_URL=your-firebase-url
TMDB_API_KEY=your-tmdb-key
```

### Build Configuration
- Version Code: Incremental integer
- Version Name: Semantic versioning (MAJOR.MINOR.PATCH)
- Application ID: `lk.prasad.kmd.blogfolio.v3`

## 🔄 API Endpoints

### Public APIs
- `/api/latest` - Recent content
- `/api/notion-image` - Image proxy
- `/api/cinema/*` - Cinema data
- `/api/comments` - Comments
- `/api/contact` - Contact form

### Admin APIs (Protected)
- `/api/admin/session` - Auth
- `/api/admin/insights` - Analytics
- `/api/admin/invoices` - Invoices
- `/api/admin/comments` - Moderation
- `/api/admin/cache/purge` - Cache

## 📱 Supported Devices

- **Minimum**: Android 8.0 (API 26)
- **Target**: Android 15 (API 35)
- **Coverage**: ~95% of active devices
- **Screen Sizes**: Phones and tablets
- **Orientations**: Portrait and landscape

## 🐛 Known Issues

1. **Reader Mode**: Content object not passed (Phase 4 limitation)
2. **Bookmark Button**: Not wired in detail screen
3. **Cinema Cache**: Network-only, no offline caching
4. **Search Index**: Limited to cached content

## 🔮 Future Enhancements

1. **Widgets**: Home screen widgets for quick access
2. **Notifications**: Push notifications for new content
3. **Offline Mode**: Full offline support with sync
4. **Analytics**: Crash reporting and usage analytics
5. **Performance**: Further optimizations
6. **Accessibility**: Full TalkBack support
7. **Internationalization**: Multi-language support

## 📄 License

CC BY-NC-ND 4.0 - Same as PM-Web_V3

## 👨‍💻 Developer

**Prasad Madhuranga**
- Mechatronics Engineering Undergraduate
- University of Peradeniya
- Kandy, Sri Lanka
- GitHub: [prasad-kmd](https://github.com/prasad-kmd)

## 🔗 Links

- Website: [PM-Web_V3](https://prasad-kmd.github.io/PM-Web_V3/)
- Repository: [pm-mobile](https://github.com/prasad-kmd/pm-mobile)
- Issues: [Bug Reports](https://github.com/prasad-kmd/pm-mobile/issues)

## 📞 Support

For issues and feature requests, please use the GitHub issue tracker.

---

**Built with ❤️ using Kotlin and Jetpack Compose**
