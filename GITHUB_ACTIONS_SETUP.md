# GitHub Actions CI/CD Setup Guide

This guide explains how to set up GitHub Actions for automated building and releasing of PM-Mobile.

---

## 🎯 Overview

The GitHub Actions workflow provides:

✅ **Automatic Builds**
- Debug APK on every push/PR
- Release APK on version tags (v*)
- Lint checks and unit tests

✅ **Artifact Management**
- APK files stored for 30-90 days
- Test results and lint reports

✅ **Automated Releases**
- GitHub releases created on tags
- Release notes from CHANGELOG.md
- APK attached to releases

✅ **Code Quality**
- Lint checks
- Unit tests
- Coverage reports

---

## 📋 Prerequisites

- GitHub repository with PM-Mobile code
- GitHub account with write access
- Android keystore for signing release builds

---

## 🔑 Step 1: Generate Release Keystore

### Option A: Generate New Keystore (Recommended)

**On Linux/Mac:**
```bash
keytool -genkey -v -keystore release-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias pm-mobile
```

**On Windows:**
```cmd
keytool -genkey -v -keystore release-key.jks ^
  -keyalg RSA -keysize 2048 -validity 10000 ^
  -alias pm-mobile
```

**You'll be prompted for:**
1. **Keystore password** - Remember this!
2. **Name and organization** - Can be anything
3. **Key password** - Can be same as keystore password (recommended)

### Option B: Use Existing Keystore

If you already have a keystore, locate your `.jks` or `.keystore` file.

**Important:** Keep your keystore file and passwords secure!

---

## 🔐 Step 2: Encode Keystore for GitHub

GitHub Actions needs the keystore as a base64-encoded string.

**On Linux/Mac:**
```bash
base64 -w 0 release-key.jks > keystore-base64.txt
cat keystore-base64.txt
```

**On Windows (PowerShell):**
```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("release-key.jks")) | Out-File -Encoding ASCII keystore-base64.txt
Get-Content keystore-base64.txt
```

**Copy the entire output** - you'll need it for GitHub secrets.

---

## ⚙️ Step 3: Configure GitHub Secrets

### Navigate to Repository Settings

1. Go to your GitHub repository
2. Click **Settings** tab
3. Click **Secrets and variables** → **Actions**
4. Click **New repository secret**

### Required Secrets

Add these 4 secrets:

#### 1. KEYSTORE_BASE64
- **Name:** `KEYSTORE_BASE64`
- **Value:** The base64 string from Step 2
- **Description:** Base64-encoded release keystore

#### 2. KEYSTORE_PASSWORD
- **Name:** `KEYSTORE_PASSWORD`
- **Value:** Your keystore password
- **Description:** Password for the keystore file

#### 3. KEY_ALIAS
- **Name:** `KEY_ALIAS`
- **Value:** `pm-mobile` (or your alias)
- **Description:** Key alias in the keystore

#### 4. KEY_PASSWORD
- **Name:** `KEY_PASSWORD`
- **Value:** Your key password
- **Description:** Password for the key (often same as keystore)

### Optional Secrets

#### GITHUB_TOKEN
- Automatically provided by GitHub
- Used for creating releases
- No action needed

---

## 🚀 Step 4: Trigger Workflows

### Automatic Triggers

The workflow runs automatically on:

1. **Push to main/develop**
   - Builds debug APK
   - Runs tests
   - Runs lint

2. **Pull Request to main/develop**
   - Builds debug APK
   - Runs tests
   - Runs lint

3. **Tag push (v*)**
   - Builds release APK (signed)
   - Creates GitHub release
   - Uploads APK to release

### Manual Trigger

You can manually trigger the workflow:

1. Go to **Actions** tab
2. Select **Android CI/CD** workflow
3. Click **Run workflow**
4. Choose branch and click **Run workflow**

---

## 🏷️ Step 5: Create a Release

### Method 1: Git Tag (Recommended)

```bash
# Update version in app/build.gradle.kts
# versionCode = 2
# versionName = "1.1.0"

# Commit and push
git add .
git commit -m "Release v1.1.0"
git push origin main

# Create and push tag
git tag v1.1.0
git push origin v1.1.0
```

**What happens:**
1. GitHub Actions detects the tag
2. Builds signed release APK
3. Creates GitHub release
4. Uploads APK to release
5. Generates release notes from CHANGELOG.md

### Method 2: GitHub UI

1. Go to **Releases** page
2. Click **Draft a new release**
3. Click **Choose a tag** → **Create new tag**
4. Enter tag name: `v1.1.0`
5. Set release title
6. Add release notes
7. Click **Publish release**

**Note:** This won't trigger the workflow. Use git tag method instead.

---

## 📊 Step 6: View Build Results

### View Workflow Runs

1. Go to **Actions** tab
2. Click on a workflow run
3. View logs, artifacts, and results

### Download Artifacts

1. Click on a workflow run
2. Scroll to **Artifacts** section
3. Click to download:
   - `app-debug` - Debug APK
   - `app-release` - Release APK (tags only)
   - `test-results` - Test reports
   - `lint-results` - Lint reports

### View Release

1. Go to **Releases** page (right sidebar)
2. Click on a release
3. Download APK from assets

---

## 🔧 Workflow File Structure

```
.github/
└── workflows/
    └── android.yml
```

### Workflow Jobs

1. **build** - Runs lint and tests
2. **build-debug** - Builds debug APK
3. **build-release** - Builds signed release APK (tags only)
4. **release** - Creates GitHub release (tags only)
5. **quality** - Code quality checks

---

## 🎨 Customization

### Change Branches

Edit `.github/workflows/android.yml`:

```yaml
on:
  push:
    branches: [ main, develop, staging ]  # Add/remove branches
```

### Change Artifact Retention

```yaml
- name: Upload Debug APK
  uses: actions/upload-artifact@v4
  with:
    retention-days: 60  # Change from 30
```

### Add Build Variants

Add a new job for different build types:

```yaml
build-staging:
  runs-on: ubuntu-latest
  steps:
    - name: Build Staging APK
      run: ./gradlew assembleStaging
```

### Add Deployment

Add deployment to Firebase App Distribution:

```yaml
deploy-firebase:
  needs: build-release
  runs-on: ubuntu-latest
  steps:
    - uses: wzieba/Firebase-Distribution-Github-Action@v1
      with:
        appId: ${{ secrets.FIREBASE_APP_ID }}
        token: ${{ secrets.FIREBASE_TOKEN }}
        groups: testers
        file: app/build/outputs/apk/release/app-release.apk
```

---

## 🐛 Troubleshooting

### Issue: "Keystore file not found"

**Solution:**
- Check `KEYSTORE_BASE64` secret is set correctly
- Ensure base64 encoding is complete (no line breaks)
- Verify the secret name exactly matches

### Issue: "Invalid keystore password"

**Solution:**
- Verify `KEYSTORE_PASSWORD` matches your keystore
- Check for extra spaces or characters
- Re-encode the keystore if needed

### Issue: "Build failed"

**Solution:**
1. Check the Actions tab for error logs
2. Look for compilation errors
3. Check if all dependencies are resolved
4. Verify Java version (should be 17)

### Issue: "Release not created"

**Solution:**
- Ensure tag starts with `v` (e.g., `v1.0.0`)
- Check `GITHUB_TOKEN` has write permissions
- Verify workflow ran successfully

### Issue: "Artifacts not available"

**Solution:**
- Artifacts expire after retention period (30-90 days)
- Download artifacts before they expire
- Check workflow completed successfully

---

## 📝 Best Practices

### 1. Keep Secrets Secure
- Never commit keystore files
- Never share passwords
- Rotate keys periodically
- Use different keystores for dev/prod

### 2. Version Control
- Use semantic versioning (v1.0.0)
- Update CHANGELOG.md before tagging
- Tag only stable releases
- Keep git history clean

### 3. Build Optimization
- Enable Gradle caching (already done)
- Use parallel builds
- Skip unnecessary tasks
- Monitor build times

### 4. Testing
- Write unit tests for critical logic
- Run tests on every PR
- Check code coverage
- Fix failing tests immediately

### 5. Documentation
- Update README.md with changes
- Document breaking changes
- Keep CHANGELOG.md current
- Add migration guides

---

## 🎯 Workflow Summary

### On Push/PR to main/develop:
```
✅ Checkout code
✅ Setup JDK 17
✅ Run lint
✅ Run unit tests
✅ Build debug APK
✅ Upload artifacts
```

### On Tag Push (v*):
```
✅ Checkout code
✅ Setup JDK 17
✅ Decode keystore
✅ Build signed release APK
✅ Create GitHub release
✅ Upload APK to release
✅ Generate release notes
```

---

## 📞 Support

### Documentation
- [GitHub Actions Docs](https://docs.github.com/en/actions)
- [Android Build Guide](https://developer.android.com/studio/build)
- [Keystore Guide](https://developer.android.com/studio/publish/app-signing)

### Common Commands

**View workflow runs:**
```bash
gh run list
```

**View specific run:**
```bash
gh run view <run-id>
```

**Download artifacts:**
```bash
gh run download <run-id>
```

**Trigger workflow:**
```bash
gh workflow run android.yml
```

---

## ✅ Checklist

Before your first release:

- [ ] Keystore generated and saved securely
- [ ] Keystore encoded to base64
- [ ] All 4 GitHub secrets configured
- [ ] Workflow tested on push to main
- [ ] Debug APK builds successfully
- [ ] Tests pass
- [ ] Lint clean
- [ ] Release build tested locally
- [ ] CHANGELOG.md updated
- [ ] Version updated in build.gradle.kts
- [ ] Tag created and pushed

---

## 🎉 You're All Set!

Your GitHub Actions workflow is now configured and ready to:

✅ Build debug APKs automatically  
✅ Run tests on every change  
✅ Create signed release APKs  
✅ Generate GitHub releases  
✅ Manage artifacts  

**Next Steps:**
1. Commit and push the workflow file
2. Set up GitHub secrets
3. Test with a push to main
4. Create your first release tag

**Happy Building! 🚀**

---

*Last Updated: December 5, 2025*
