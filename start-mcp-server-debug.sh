#!/bin/bash
# Debug-enabled script to start the Codeforces MCP Server
# This enables Java debugging on port 5005
# Usage: ./start-mcp-server-debug.sh [debug_port]

cd "$(dirname "$0")"

# Default debug port
DEBUG_PORT=${1:-5005}

echo "🐛 Starting Codeforces MCP Server in DEBUG mode"
echo "📍 Debug port: $DEBUG_PORT"
echo "🔗 Connect your IDE debugger to localhost:$DEBUG_PORT"
echo "⏸️  Server will wait for debugger connection before starting..."
echo ""

# Maven exec with debug flags
/Users/saurabhmishr/Desktop/Configurations/maven-3.9.10/apache-maven-3.9.10/bin/mvn -q exec:java \
  -Dexec.mainClass="com.codeforces.ai.assistant.codeforcesAIAssistantApplication.Main" \
  -Dexec.args="-agentlib:jdwp=transport=dt_socket,server=y,suspend=y,address=*:$DEBUG_PORT"
