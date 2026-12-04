# 🚀 GitHub Actions Setup Instructions

Complete setup guide for PM-Mobile CI/CD automation.

---

## 📋 What You'll Get

✅ **Automatic Builds**
- Debug APK on every push/PR
- Signed release APK on version tags
- Lint checks and unit tests

✅ **Automated Releases**
- GitHub releases with APK
- Release notes from CHANGELOG
- Version tracking

✅ **Code Quality**
- Automated testing
- Lint reports
- Coverage tracking

---

## 🎯 Quick Start (15 minutes)

### Step 1: Generate Release Keystore (5 min)

**Linux/Mac:**
```bash
keytool -genkey -v -keystore release-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -alias pm-mobile
```

**Windows (PowerShell):**
```powershell
keytool -genkey -v -keystore release-key.jks ^
  -keyalg RSA -keysize 2048 -validity 10000 ^
  -alias pm-mobile
```

**Remember these passwords:**
- Keystore password
- Key password (can be same as keystore)

**⚠️ Important:** Save `release-key.jks` in a secure location!

---

### Step 2: Encode Keystore (1 min)

**Linux/Mac:**
```bash
base64 -w 0 release-key.jks > keystore-base64.txt
cat keystore-base64.txt
```

**Windows (PowerShell):**
```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes("release-key.jks")) | Out-File keystore-base64.txt
Get-Content keystore-base64.txt
```

**Copy the entire output** (it's a long string).

---

### Step 3: Configure GitHub Secrets (3 min)

1. Go to your GitHub repository
2. Click **Settings** → **Secrets and variables** → **Actions**
3. Click **New repository secret**
4. Add these 4 secrets:

| Name | Value | Example |
|------|-------|---------|
| `KEYSTORE_BASE64` | Base64 string from Step 2 | `UEkAAAAA...` |
| `KEYSTORE_PASSWORD` | Your keystore password | `myPassword123` |
| `KEY_ALIAS` | Key alias | `pm-mobile` |
| `KEY_PASSWORD` | Your key password | `myPassword123` |

**⚠️ Note:** Secret names must match exactly (case-sensitive).

---

### Step 4: Commit & Push Workflow (2 min)

```bash
# Add workflow files
git add .github/workflows/android.yml
git add GITHUB_ACTIONS_SETUP.md
git add GITHUB_ACTIONS_QUICK_REFERENCE.md
git add GITHUB_ACTIONS_INSTRUCTIONS.md

# Commit
git commit -m "Add GitHub Actions CI/CD workflow"

# Push
git push origin main
```

**✅ That's it!** The workflow will run automatically on your next push.

---

## 🏷️ Creating Your First Release

### Method 1: Git Commands (Recommended)

```bash
# 1. Update version in app/build.gradle.kts
#    versionCode = 2
#    versionName = "1.1.0"

# 2. Update CHANGELOG.md
#    ## [1.1.0] - 2025-12-05
#    ### Added
#    - New features

# 3. Commit and push
git add .
git commit -m "Release v1.1.0"
git push origin main

# 4. Create and push tag
git tag v1.1.0
git push origin v1.1.0
```

**What happens:**
- ✅ GitHub Actions builds signed release APK
- ✅ Creates GitHub release
- ✅ Uploads APK to release
- ✅ Generates release notes

### Method 2: One-liner

```bash
git add . && \
git commit -m "Release v1.1.0" && \
git push origin main && \
git tag v1.1.0 && \
git push origin v1.1.0
```

---

## 📊 Monitoring Builds

### View Workflow Status
```bash
# List recent runs
gh run list

# View specific run
gh run view <run-id>

# Watch run in progress
gh run watch <run-id>
```

### Download APKs
```bash
# Download latest artifacts
gh run download

# Download specific run
gh run download <run-id>
```

### View Releases
```bash
# List releases
gh release list

# View specific release
gh release view v1.1.0
```

---

## 🔧 Workflow Overview

### Trigger Conditions

| Event | Action |
|-------|--------|
| Push to `main` | Build debug APK, run tests |
| Push to `develop` | Build debug APK, run tests |
| Pull request | Build debug APK, run tests |
| Tag `v*` | Build release APK, create release |

### Build Jobs

1. **build** - Lint & tests
2. **build-debug** - Debug APK
3. **build-release** - Signed release APK (tags only)
4. **release** - GitHub release (tags only)
5. **quality** - Code quality checks

---

## 📦 What's Included

### Files Created

```
.github/
└── workflows/
    └── android.yml          # GitHub Actions workflow

GITHUB_ACTIONS_SETUP.md      # Detailed setup guide
GITHUB_ACTIONS_QUICK_REFERENCE.md  # Quick commands
GITHUB_ACTIONS_INSTRUCTIONS.md     # This file
```

### Files Modified

```
app/build.gradle.kts         # Added signing config for CI/CD
```

---

## ✅ Verification Checklist

After setup, verify:

- [ ] Workflow file committed to `.github/workflows/`
- [ ] All 4 GitHub secrets configured
- [ ] Push to main triggers build
- [ ] Debug APK builds successfully
- [ ] Tests pass
- [ ] Artifacts can be downloaded
- [ ] Tag creates release
- [ ] Release APK is signed

---

## 🐛 Troubleshooting

### Build Failed: "Keystore not found"
**Solution:** Check `KEYSTORE_BASE64` secret is set correctly

### Build Failed: "Invalid password"
**Solution:** Verify `KEYSTORE_PASSWORD` and `KEY_PASSWORD` match your keystore

### Release Not Created
**Solution:** Ensure tag starts with `v` (e.g., `v1.0.0`)

### Artifacts Expired
**Solution:** Download artifacts within retention period (30-90 days)

---

## 📚 Documentation

- **GITHUB_ACTIONS_SETUP.md** - Complete setup guide
- **GITHUB_ACTIONS_QUICK_REFERENCE.md** - Quick commands
- **GitHub Actions Docs** - https://docs.github.com/en/actions

---

## 🎯 Next Steps

1. ✅ **Commit workflow files** to your repository
2. ✅ **Set up GitHub secrets** (4 required)
3. ✅ **Test with a push** to main branch
4. ✅ **Create your first release** with a tag
5. ✅ **Download and test** the release APK

---

## 💡 Pro Tips

### Tip 1: Use Different Keystores
- Development keystore for debug builds
- Production keystore for release builds
- Never commit keystores to git

### Tip 2: Automate Version Updates
```bash
# Create a release script
#!/bin/bash
VERSION=$1
sed -i "s/versionCode = .*/versionCode = $((VERSION + 1))/" app/build.gradle.kts
sed -i "s/versionName = .*/versionName = \"$VERSION\"/" app/build.gradle.kts
git add .
git commit -m "Release v$VERSION"
git tag v$VERSION
git push origin main --tags
```

### Tip 3: Monitor Build Times
```bash
# Check average build time
gh run list --limit 10 | awk '{print $NF}'
```

### Tip 4: Add Notifications
Add Slack/Email notifications for build failures:
```yaml
- uses: 8398a7/action-slack@v3
  if: failure()
  with:
    status: ${{ job.status }}
    text: 'Build failed!'
```

---

## 🎉 You're All Set!

Your PM-Mobile project now has:

✅ **Automated CI/CD**  
✅ **Signed release builds**  
✅ **GitHub releases**  
✅ **Code quality checks**  
✅ **Artifact management**  

---

## 📞 Support

**Need help?**
1. Check `GITHUB_ACTIONS_SETUP.md` for detailed instructions
2. Check `GITHUB_ACTIONS_QUICK_REFERENCE.md` for commands
3. View workflow logs in GitHub Actions tab
4. Check GitHub Actions documentation

---

**Happy Building! 🚀**

---

*Last Updated: December 5, 2025*
