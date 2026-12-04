#!/bin/bash

# ============================================================================
# PM-Mobile Build Script
# ============================================================================
# Usage: ./build.sh [debug|release|clean|test]
# ============================================================================

set -e  # Exit on error

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Functions
print_header() {
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
    echo -e "${BLUE}  $1${NC}"
    echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
}

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_warning() {
    echo -e "${YELLOW}⚠ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

print_info() {
    echo -e "${BLUE}ℹ $1${NC}"
}

# Check if Android SDK is available
check_sdk() {
    if [ ! -f "local.properties" ]; then
        print_error "local.properties not found"
        print_info "Please create local.properties with sdk.dir=/path/to/sdk"
        exit 1
    fi

    if ! grep -q "sdk.dir" local.properties; then
        print_error "sdk.dir not set in local.properties"
        exit 1
    fi
}

# Build debug APK
build_debug() {
    print_header "Building Debug APK"

    check_sdk

    print_info "Starting debug build..."
    ./gradlew assembleDebug --stacktrace

    if [ $? -eq 0 ]; then
        print_success "Debug APK built successfully!"
        print_info "APK location: app/build/outputs/apk/debug/app-debug.apk"
        print_info "To install: adb install app/build/outputs/apk/debug/app-debug.apk"
    else
        print_error "Debug build failed"
        exit 1
    fi
}

# Build release APK
build_release() {
    print_header "Building Release APK"

    check_sdk

    print_warning "Release build requires signing configuration"
    print_info "Ensure you have configured signing in app/build.gradle.kts"

    print_info "Starting release build..."
    ./gradlew assembleRelease --stacktrace

    if [ $? -eq 0 ]; then
        print_success "Release APK built successfully!"
        print_info "APK location: app/build/outputs/apk/release/app-release.apk"

        # Show APK size
        if [ -f "app/build/outputs/apk/release/app-release.apk" ]; then
            APK_SIZE=$(du -h app/build/outputs/apk/release/app-release.apk | cut -f1)
            print_info "APK size: $APK_SIZE"
        fi
    else
        print_error "Release build failed"
        exit 1
    fi
}

# Clean build
clean_build() {
    print_header "Cleaning Build"

    print_info "Cleaning build artifacts..."
    ./gradlew clean

    print_info "Removing build directories..."
    rm -rf app/build
    rm -rf core/*/build
    rm -rf feature/*/build

    print_success "Build cleaned successfully!"
}

# Run tests
run_tests() {
    print_header "Running Tests"

    print_info "Running unit tests..."
    ./gradlew test

    if [ $? -eq 0 ]; then
        print_success "Unit tests passed!"
    else
        print_error "Unit tests failed"
        exit 1
    fi

    print_info "Running lint checks..."
    ./gradlew lint

    print_success "Lint checks completed!"
}

# Generate signed APK
generate_signed() {
    print_header "Generating Signed APK"

    print_warning "This will create a signed release APK"
    print_info "Make sure you have:"
    echo "  1. Created a keystore"
    echo "  2. Configured signing in app/build.gradle.kts"
    echo "  3. Set the correct passwords"

    read -p "Continue? (y/n) " -n 1 -r
    echo
    if [[ ! $REPLY =~ ^[Yy]$ ]]; then
        print_info "Cancelled"
        exit 0
    fi

    build_release

    print_success "Signed APK generated!"
    print_info "Location: app/build/outputs/apk/release/app-release.apk"
}

# Show project info
show_info() {
    print_header "Project Information"

    echo -e "${BLUE}Project:${NC} PM-Mobile"
    echo -e "${BLUE}Package:${NC} lk.prasad.kmd.blogfolio.v3"
    echo -e "${BLUE}Version:${NC} 1.0.0"
    echo -e "${BLUE}Min SDK:${NC} 26 (Android 8.0)"
    echo -e "${BLUE}Target SDK:${NC} 35 (Android 15)"
    echo -e "${BLUE}Kotlin:${NC} 2.1.0"
    echo ""
    echo -e "${BLUE}Modules:${NC}"
    echo "  - app (main application)"
    echo "  - core:auth"
    echo "  - core:common"
    echo "  - core:database"
    echo "  - core:design-system"
    echo "  - core:model"
    echo "  - core:network"
    echo "  - core:repository"
    echo "  - feature:home"
    echo "  - feature:settings"
    echo "  - feature:cinema"
    echo ""
    echo -e "${BLUE}Build Variants:${NC}"
    echo "  - debug (local endpoints, no minification)"
    echo "  - release (production endpoints, optimized)"
}

# Main script
main() {
    print_header "PM-Mobile Build Script"

    case "$1" in
        debug)
            build_debug
            ;;
        release)
            build_release
            ;;
        clean)
            clean_build
            ;;
        test)
            run_tests
            ;;
        signed)
            generate_signed
            ;;
        info)
            show_info
            ;;
        *)
            print_info "Usage: ./build.sh [debug|release|clean|test|signed|info]"
            echo ""
            echo "Commands:"
            echo "  debug   - Build debug APK"
            echo "  release - Build release APK"
            echo "  clean   - Clean build artifacts"
            echo "  test    - Run unit tests and lint"
            echo "  signed  - Generate signed release APK"
            echo "  info    - Show project information"
            ;;
    esac
}

# Run main function
main "$@"
