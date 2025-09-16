#!/bin/bash
# Test script to send proper JSON-RPC messages to verify server functionality

cd "$(dirname "$0")"

echo "🧪 Testing MCP Server with proper JSON-RPC messages..."
echo ""

# Build first
echo "📦 Building server..."
/Users/saurabhmishr/Desktop/Configurations/maven-3.9.10/apache-maven-3.9.10/bin/mvn -q compile exec:java-resources

if [ $? -ne 0 ]; then
    echo "❌ Build failed!"
    exit 1
fi

echo "✅ Build successful!"
echo ""

# Test with proper MCP initialization sequence
echo "🚀 Sending MCP initialization sequence..."
echo ""

{
    # 1. Initialize request
    echo '{"jsonrpc": "2.0", "id": 1, "method": "initialize", "params": {"protocolVersion": "2024-11-05", "capabilities": {}, "clientInfo": {"name": "test-client", "version": "1.0.0"}}}'
    
    # 2. Initialized notification
    echo '{"jsonrpc": "2.0", "method": "notifications/initialized"}'
    
    # 3. List tools request
    echo '{"jsonrpc": "2.0", "id": 2, "method": "tools/list"}'
    
    # Small delay to allow processing
    sleep 1
    
} | timeout 5s /Users/saurabhmishr/Desktop/Configurations/maven-3.9.10/apache-maven-3.9.10/bin/mvn -q exec:java -Dexec.mainClass="com.codeforces.ai.assistant.codeforcesAIAssistantApplication.Main"

echo ""
echo "🔍 If you see JSON responses above, the server works correctly!"
echo "📝 The issue is likely with Claude Desktop's connection/configuration."
