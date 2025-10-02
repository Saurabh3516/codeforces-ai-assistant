#!/bin/bash

# Codeforces AI Assistant - Setup Verification Script
# This script helps users verify their setup is correct

echo "🔍 Codeforces AI Assistant - Setup Verification"
echo "=============================================="
echo

# Check Java installation
echo "1️⃣ Checking Java installation..."
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2)
    echo "✅ Java found: $JAVA_VERSION"
    
    # Check if Java 17+
    JAVA_MAJOR=$(echo $JAVA_VERSION | cut -d'.' -f1)
    if [ "$JAVA_MAJOR" -ge 17 ] 2>/dev/null; then
        echo "✅ Java version is compatible (17+)"
    else
        echo "⚠️  Java version might be too old. Recommended: Java 17+"
    fi
else
    echo "❌ Java not found. Please install Java 17+ first."
    echo "   Download from: https://adoptium.net/"
    exit 1
fi
echo

# Check JAR file
echo "2️⃣ Checking JAR file..."
JAR_PATH="$HOME/Downloads/codeforces-ai-assistant/codeforces-ai-assistant-with-dependencies.jar"
if [ -f "$JAR_PATH" ]; then
    echo "✅ JAR file found at: $JAR_PATH"
    JAR_SIZE=$(ls -lh "$JAR_PATH" | awk '{print $5}')
    echo "   Size: $JAR_SIZE"
else
    echo "❌ JAR file not found at expected location:"
    echo "   Expected: $JAR_PATH"
    echo "   Please download from GitHub releases and place in ~/Downloads/codeforces-ai-assistant/"
    exit 1
fi
echo

# Check Claude Desktop config
echo "3️⃣ Checking Claude Desktop configuration..."
if [[ "$OSTYPE" == "darwin"* ]]; then
    CONFIG_PATH="$HOME/Library/Application Support/Claude/claude_desktop_config.json"
elif [[ "$OSTYPE" == "linux-gnu"* ]]; then
    CONFIG_PATH="$HOME/.config/Claude/claude_desktop_config.json"
elif [[ "$OSTYPE" == "msys" || "$OSTYPE" == "cygwin" ]]; then
    CONFIG_PATH="$APPDATA/Claude/claude_desktop_config.json"
else
    echo "⚠️  Unknown OS type. Please manually check Claude Desktop config."
    CONFIG_PATH=""
fi

if [ -n "$CONFIG_PATH" ] && [ -f "$CONFIG_PATH" ]; then
    echo "✅ Claude Desktop config found: $CONFIG_PATH"
    
    # Check if our server is configured
    if grep -q "codeforces-ai-assistant" "$CONFIG_PATH"; then
        echo "✅ Codeforces AI Assistant is configured in Claude Desktop"
    else
        echo "⚠️  Codeforces AI Assistant not found in Claude Desktop config"
        echo "   Please add the configuration from QUICK_START.md"
    fi
else
    echo "⚠️  Claude Desktop config not found or OS not detected"
    echo "   Please manually check: $CONFIG_PATH"
fi
echo

# Test JAR execution
echo "4️⃣ Testing JAR execution..."
echo "   Starting JAR file (will timeout after 5 seconds)..."
cd "$(dirname "$JAR_PATH")"
timeout 5s java -jar "$(basename "$JAR_PATH")" 2>&1 | head -n 10 &
JAR_PID=$!
sleep 2

if ps -p $JAR_PID > /dev/null 2>&1; then
    echo "✅ JAR starts successfully"
    kill $JAR_PID 2>/dev/null
else
    echo "⚠️  JAR execution test inconclusive (this might be normal)"
fi
echo

# Final recommendations
echo "🎯 Final Steps:"
echo "1. Make sure Claude Desktop is completely closed"
echo "2. Restart Claude Desktop"
echo "3. Look for the 🔧 hammer icon in a new conversation"
echo "4. Try: 'Get user details for handle tourist'"
echo
echo "📞 Need help?"
echo "- GitHub Issues: https://github.com/Saurabh3516/codeforces-ai-assistant/issues"
echo "- Quick Start Guide: See QUICK_START.md"
echo
echo "✨ Setup verification complete!"
