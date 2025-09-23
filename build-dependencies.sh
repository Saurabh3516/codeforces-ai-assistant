#!/bin/bash

# Codeforces AI Assistant - Self-Contained Build Script
# This script builds the required dependencies and bundles them into the project

set -e  # Exit on any error

echo "🚀 Building Codeforces AI Assistant with Local Dependencies"
echo "=========================================================="
echo ""

# Check if we're in the right directory
if [[ ! -f "pom.xml" ]] || [[ ! -d "src" ]]; then
    echo "❌ Error: Please run this script from the codeforces-ai-assistant project root"
    exit 1
fi

# Create libs directory if it doesn't exist
mkdir -p libs
echo "📁 Created libs directory: $(pwd)/libs"

# Check if the source dependencies exist in parent directory
if [[ ! -d "../codeforces-api" ]] || [[ ! -d "../java-sdk" ]]; then
    echo "⚠️  Warning: Source dependencies not found in parent directory"
    echo "   Expected: ../codeforces-api and ../java-sdk"
    echo "   Skipping dependency rebuild, using existing JARs if available"
else
    echo "🔨 Building dependencies from source..."
    
    # Build Codeforces API
    echo "🚀 Building Codeforces API..."
    (cd ../codeforces-api && mvn clean install shade:shade -DskipTests -q)
    cp ../codeforces-api/target/codeforces-api-0.0.1-with-dependencies.jar libs/
    cp ../codeforces-api/target/codeforces-api-0.0.1.jar libs/
    echo "✅ Codeforces API built and copied to libs/"

    # Build MCP SDK
    echo "🚀 Building MCP SDK..."
    (cd ../java-sdk/mcp && mvn clean install -DskipTests -q)
    cp ../java-sdk/mcp/target/mcp-0.13.0-SNAPSHOT.jar libs/
    echo "✅ MCP SDK built and copied to libs/"
fi

# Verify required JARs exist
CODEFORCES_JAR="libs/codeforces-api-0.0.1-with-dependencies.jar"
MCP_JAR="libs/mcp-0.13.0-SNAPSHOT.jar"

if [[ ! -f "$CODEFORCES_JAR" ]]; then
    echo "❌ Error: $CODEFORCES_JAR not found"
    echo "   Please ensure the Codeforces API dependency is available"
    exit 1
fi

if [[ ! -f "$MCP_JAR" ]]; then
    echo "❌ Error: $MCP_JAR not found"
    echo "   Please ensure the MCP SDK dependency is available"
    exit 1
fi

echo "✅ All required dependencies found in libs/"

# Build main project
echo "🚀 Building Codeforces AI Assistant..."
mvn clean install -DskipTests
echo "✅ Codeforces AI Assistant built successfully!"

echo ""
echo "🎉 Build Complete!"
echo ""
echo "📦 Available JAR files in libs/:"
ls -lh libs/
echo ""
echo "🚀 Final application JAR:"
ls -lh target/codeforces-ai-assistant-with-dependencies.jar
echo ""
echo "✨ Project is now ready for distribution!"
echo "   Anyone can now:"
echo "   1. Clone this project"
echo "   2. chmod +x build-dependencies.sh"
echo "   3. ./build-dependencies.sh"
echo "   4. java -jar target/codeforces-ai-assistant-with-dependencies.jar"
