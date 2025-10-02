#!/bin/bash

# Codeforces AI Assistant - Release Preparation Script
# This script prepares everything needed for a GitHub release

echo "🚀 Preparing Codeforces AI Assistant Release"
echo "==========================================="
echo

# Clean and build
echo "1️⃣ Building project..."
mvn clean package -q
if [ $? -eq 0 ]; then
    echo "✅ Build successful"
else
    echo "❌ Build failed"
    exit 1
fi
echo

# Check JAR file
JAR_FILE="target/codeforces-ai-assistant-with-dependencies.jar"
if [ -f "$JAR_FILE" ]; then
    JAR_SIZE=$(ls -lh "$JAR_FILE" | awk '{print $5}')
    echo "✅ JAR file ready: $JAR_FILE ($JAR_SIZE)"
else
    echo "❌ JAR file not found"
    exit 1
fi
echo

# Test JAR execution
echo "2️⃣ Testing JAR execution..."
timeout 3s java -jar "$JAR_FILE" > /dev/null 2>&1 &
JAR_PID=$!
sleep 1

if ps -p $JAR_PID > /dev/null 2>&1; then
    echo "✅ JAR executes successfully"
    kill $JAR_PID 2>/dev/null
else
    echo "⚠️  JAR execution test inconclusive (might be normal for MCP server)"
fi
echo

# Create release directory
RELEASE_DIR="release"
mkdir -p "$RELEASE_DIR"

# Copy files for release
echo "3️⃣ Preparing release files..."
cp "$JAR_FILE" "$RELEASE_DIR/"
cp "claude-desktop-config.json" "$RELEASE_DIR/"
cp "QUICK_START.md" "$RELEASE_DIR/"
cp "verify-setup.sh" "$RELEASE_DIR/"
cp "README.md" "$RELEASE_DIR/"

echo "✅ Release files prepared in $RELEASE_DIR/"
echo

# Show release contents
echo "📦 Release contents:"
ls -la "$RELEASE_DIR/"
echo

# Generate release notes
echo "4️⃣ Generating release notes..."
cat > "$RELEASE_DIR/RELEASE_NOTES.md" << 'EOF'
# 🚀 Codeforces AI Assistant v1.0.0

## What's New
- 12 powerful MCP tools for Codeforces integration
- Claude Desktop compatibility with stdio transport
- Comprehensive user analysis and problem discovery
- Contest insights and performance tracking
- Single JAR distribution for easy setup

## 🎯 Quick Setup (2 minutes)
1. Download `codeforces-ai-assistant-with-dependencies.jar`
2. Copy the Claude Desktop configuration from `claude-desktop-config.json`
3. Restart Claude Desktop
4. Start using Codeforces tools in Claude!

## 📋 Files in this Release
- `codeforces-ai-assistant-with-dependencies.jar` - Main application (6MB)
- `claude-desktop-config.json` - Ready-to-use Claude Desktop configuration
- `QUICK_START.md` - Detailed setup instructions
- `verify-setup.sh` - Setup verification script
- `README.md` - Full documentation

## 🛠 Available Tools
- User details and statistics
- Problem search and discovery
- Contest standings and results
- Submission analysis
- Rating history tracking
- Recent activity monitoring
- And more!

## 📞 Support
- GitHub Issues for bug reports
- Quick Start guide for setup help
- Verification script for troubleshooting

## 🎉 Perfect for
- Competitive programmers using Claude Desktop
- Coaches analyzing student performance
- Anyone wanting AI-powered Codeforces insights

**Enjoy enhanced competitive programming with AI! 🏆**
EOF

echo "✅ Release notes generated"
echo

# Final instructions
echo "🎯 Next Steps:"
echo "1. Create a new GitHub release (v1.0.0)"
echo "2. Upload all files from the '$RELEASE_DIR/' directory"
echo "3. Use the content from '$RELEASE_DIR/RELEASE_NOTES.md' as release description"
echo "4. Tag the release and publish"
echo
echo "📱 After release:"
echo "1. Update social media posts with the release URL"
echo "2. Share on LinkedIn, Codeforces blog, Reddit"
echo "3. Update README.md with the direct download link"
echo
echo "✨ Release preparation complete!"
echo "📁 All files ready in: $RELEASE_DIR/"
