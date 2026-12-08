#!/bin/bash

# Configuration
PACKAGE_NAME="com.c2cwl.cmygallery.debug"
MAIN_ACTIVITY="com.dot.gallery.feature_node.presentation.main.MainActivity"

# Use system ADB or fall back
ADB=$(command -v adb) || { echo "adb not found"; exit 1; }

echo "🚀 Building and installing clean debug APK..."
./gradlew :app:installUniversalWithMLDebug

if [ $? -eq 0 ]; then
    echo "✅ Install successful. Launching $PACKAGE_NAME..."
    "$ADB" shell am start -n "$PACKAGE_NAME/$MAIN_ACTIVITY"
else
    echo "❌ Build or Install failed."
    exit 1
fi
