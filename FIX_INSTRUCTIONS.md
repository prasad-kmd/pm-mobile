# 🔧 Build Fix Instructions

## What Was Fixed

### 1. Base URL Updated
- Changed from `https://prasad-kmd.github.io/PM-Web_V3/` to `https://prasad-madhuranga.vercel.app/`
- Updated in: `app/build.gradle.kts`, `NetworkModule.kt`, `ContentDetailScreen.kt`

### 2. Google Services Configuration
- Added `app/google-services.json` with both release and debug package clients
- Updated `.gitignore` to allow committing the file
- **Note:** This is a placeholder file. For production, replace with the real file from Firebase Console.

### 3. Missing Dependencies Added
- `core/common/build.gradle.kts`: Added Hilt dependency (for NetworkMonitor)
- `core/model/build.gradle.kts`: Added coroutines + core:common dependency

### 4. Code Fixes
- `Type.kt`: Moved `OutfitFontFamily` declaration before `PMTypography` to fix initialization order
- `NetworkModule.kt`: Updated base URL
- `ContentDetailScreen.kt`: Updated base URL

### 5. Cleanup Required
- **Delete** `gradle-wrapper.jar` from repository root (it was placed there by mistake)
- The correct location is `gradle/wrapper/gradle-wrapper.jar` (already there)

---

## How to Apply

### Step 1: Copy Files
Extract the zip and copy files to your repo, maintaining the directory structure:

```bash
# Navigate to your repo
cd /path/to/your/pm-mobile

# Copy all files from the extracted fix package
cp -r /path/to/extracted/pm-mobile-build-fix/* .
```

### Step 2: Delete Duplicate JAR
```bash
# Remove the incorrectly placed jar at root
rm -f gradle-wrapper.jar
```

### Step 3: Commit and Push
```bash
git add -A
git commit -m "Fix: Update base URL, add missing dependencies, fix build errors"
git push origin main
```

---

## Files Modified/Added

| File | Action | Reason |
|------|--------|--------|
| `.gitignore` | Modified | Allow committing google-services.json |
| `app/build.gradle.kts` | Modified | Updated base URL |
| `app/google-services.json` | Added | Firebase configuration |
| `core/common/build.gradle.kts` | Modified | Added Hilt dependency |
| `core/model/build.gradle.kts` | Modified | Added coroutines + core:common |
| `core/network/.../NetworkModule.kt` | Modified | Updated base URL |
| `core/design-system/.../Type.kt` | Modified | Fixed initialization order |
| `feature/home/.../ContentDetailScreen.kt` | Modified | Updated base URL |
| `gradle-wrapper.jar` (root) | **DELETE** | Wrong location |

---

## Expected Result

After these changes, GitHub Actions should:
- ✅ Pass Gradle wrapper initialization
- ✅ Pass lint checks
- ✅ Pass unit tests
- ✅ Build debug APK successfully

---

## Important Notes

1. **Google Services JSON**: The included file has placeholder data. For real Firebase functionality, download the actual file from Firebase Console.

2. **Base URL**: Now points to your actual website at `https://prasad-madhuranga.vercel.app/`

3. **Duplicate JAR**: Make sure to delete `gradle-wrapper.jar` from the repository root! Only `gradle/wrapper/gradle-wrapper.jar` should exist.

---

## Troubleshooting

If the build still fails:
1. Verify `gradle-wrapper.jar` is only in `gradle/wrapper/` (not at root)
2. Check that all 8 files were copied correctly
3. Ensure `google-services.json` is committed (not ignored)
4. Check GitHub Actions logs for specific error messages
