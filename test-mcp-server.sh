#!/bin/bash
# Test script to verify MCP server is working correctly
# This sends a proper MCP initialization sequence to test the server

cd "$(dirname "$0")"

echo "🧪 Testing MCP Server with proper JSON-RPC messages..."
echo ""

# Build the server first
echo "📦 Building the server..."
/Users/saurabhmishr/Desktop/Configurations/maven-3.9.10/apache-maven-3.9.10/bin/mvn -q compile

if [ $? -ne 0 ]; then
    echo "❌ Build failed!"
    exit 1
fi

echo "✅ Build successful!"
echo ""

# Start the server and send test messages
echo "🚀 Starting server and sending MCP initialization..."
echo ""

# Create a test JSON-RPC message for MCP initialization
cat << 'EOF' | timeout 10s /Users/saurabhmishr/Desktop/Configurations/maven-3.9.10/apache-maven-3.9.10/bin/mvn -q exec:java -Dexec.mainClass="com.codeforces.ai.assistant.codeforcesAIAssistantApplication.Main"
{"jsonrpc": "2.0", "id": 1, "method": "initialize", "params": {"protocolVersion": "2024-11-05", "capabilities": {"roots": {"listChanged": true}}, "clientInfo": {"name": "test-client", "version": "1.0.0"}}}
EOF

echo ""
echo "🔍 Test completed. If you see JSON responses above, the server is working!"
echo "📝 The empty input error suggests Claude Desktop isn't sending proper MCP messages."
