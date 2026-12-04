# GitHub Actions - Quick Reference

## 🚀 Common Commands

### View Workflow Status
```bash
# List all workflow runs
gh run list

# View specific run
gh run view <run-id>

# Watch run in progress
gh run watch <run-id>
```

### Trigger Workflow
```bash
# Trigger on current branch
gh workflow run android.yml

# Trigger on specific branch
gh workflow run android.yml --ref main
```

### Download Artifacts
```bash
# Download latest artifacts
gh run download

# Download specific run
gh run download <run-id>

# Download specific artifact
gh run download <run-id> -n app-debug
```

---

## 🏷️ Creating Releases

### Quick Release (Recommended)
```bash
# 1. Update version in app/build.gradle.kts
# versionCode = 2
# versionName = "1.1.0"

# 2. Commit changes
git add .
git commit -m "Release v1.1.0"

# 3. Push to main
git push origin main

# 4. Create and push tag
git tag v1.1.0
git push origin v1.1.0
```

### One-liner Release
```bash
# Update version, commit, tag, and push
git add . && \
git commit -m "Release v1.1.0" && \
git push origin main && \
git tag v1.1.0 && \
git push origin v1.1.0
```

---

## 🔐 GitHub Secrets Setup

### Required Secrets (4)

| Secret Name | Value | Description |
|-------------|-------|-------------|
| `KEYSTORE_BASE64` | Base64 string | Encoded keystore file |
| `KEYSTORE_PASSWORD` | Password | Keystore password |
| `KEY_ALIAS` | `pm-mobile` | Key alias |
| `KEY_PASSWORD` | Password | Key password |

### Setup Commands

**Generate keystore:**
```bash
keytool -genkey -v -keystore release-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias pm-mobile
```

**Encode keystore:**
```bash
# Linux/Mac
base64 -w 0 release-key.jks > keystore-base64.txt

# Windows PowerShell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("release-key.jks")) | Out-File keystore-base64.txt
```

---

## 📊 Workflow Jobs

| Job | Trigger | Output |
|-----|---------|--------|
| `build` | Push/PR | Test results, lint reports |
| `build-debug` | Push/PR | Debug APK |
| `build-release` | Tag (v*) | Signed release APK |
| `release` | Tag (v*) | GitHub release with APK |
| `quality` | Push/PR | Code quality reports |

---

## 📦 Artifact Retention

| Artifact | Retention | Location |
|----------|-----------|----------|
| Debug APK | 30 days | Actions → Artifacts |
| Release APK | 90 days | Actions → Artifacts |
| Test Results | 7 days | Actions → Artifacts |
| Lint Results | 7 days | Actions → Artifacts |

---

## 🎯 Common Scenarios

### Scenario 1: Test a Pull Request
```bash
# Push to feature branch
git push origin feature/new-feature

# Create PR to main
gh pr create --title "New Feature" --body "Description"

# Workflow automatically runs
gh run list --limit 5
```

### Scenario 2: Build Debug APK Manually
```bash
# Trigger workflow
gh workflow run android.yml

# Wait for completion
gh run watch

# Download debug APK
gh run download --dir ./artifacts
```

### Scenario 3: Create Emergency Hotfix
```bash
# Fix the issue
# ...

# Update version (patch)
# versionCode = 3
# versionName = "1.0.1"

# Commit and tag
git add .
git commit -m "Hotfix: Fix critical bug"
git tag v1.0.1
git push origin main --tags

# Release created automatically
gh release view v1.0.1
```

---

## 🔧 Troubleshooting Commands

### View Failed Run Logs
```bash
# Get latest failed run
gh run list --status failure --limit 1

# View logs
gh run view <run-id> --log
```

### Re-run Failed Job
```bash
# Re-run entire workflow
gh run rerun <run-id>

# Re-run specific job
gh run rerun <run-id> --job <job-id>
```

### Cancel Running Workflow
```bash
# List running workflows
gh run list --status in_progress

# Cancel specific run
gh run cancel <run-id>
```

---

## 📝 Version Update Checklist

Before creating a release:

1. **Update Version**
   ```kotlin
   // app/build.gradle.kts
   versionCode = 2        // Increment
   versionName = "1.1.0"  // Update
   ```

2. **Update CHANGELOG**
   ```markdown
   ## [1.1.0] - 2025-12-05
   
   ### Added
   - New feature
   ```

3. **Commit Changes**
   ```bash
   git add .
   git commit -m "Release v1.1.0"
   ```

4. **Create Tag**
   ```bash
   git tag v1.1.0
   git push origin main --tags
   ```

---

## 🎨 Customization Examples

### Add Firebase Distribution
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

### Add Slack Notification
```yaml
notify-slack:
  needs: build-release
  runs-on: ubuntu-latest
  steps:
    - uses: rtCamp/action-slack-notify@v2
      env:
        SLACK_WEBHOOK: ${{ secrets.SLACK_WEBHOOK }}
        SLACK_MESSAGE: 'New release: ${{ github.ref }}'
```

### Add Play Store Deployment
```yaml
deploy-playstore:
  needs: build-release
  runs-on: ubuntu-latest
  steps:
    - uses: r0adkll/upload-google-play@v1
      with:
        serviceAccountJsonPlainText: ${{ secrets.PLAY_STORE_JSON }}
        packageName: lk.prasad.kmd.blogfolio.v3
        releaseFiles: app/build/outputs/apk/release/app-release.apk
        track: internal
```

---

## 📞 Useful Links

- **Workflow Runs:** https://github.com/USER/REPO/actions
- **Artifacts:** https://github.com/USER/REPO/actions?query=is%3Asuccess
- **Releases:** https://github.com/USER/REPO/releases
- **Secrets:** https://github.com/USER/REPO/settings/secrets/actions

---

## ✅ Quick Setup Checklist

- [ ] Generate keystore
- [ ] Encode keystore to base64
- [ ] Add 4 GitHub secrets
- [ ] Commit workflow file
- [ ] Push to main (test build)
- [ ] Create test tag (test release)
- [ ] Download and test APK
- [ ] Update documentation

---

**Happy Building! 🚀**
