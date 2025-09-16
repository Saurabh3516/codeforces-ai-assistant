#!/bin/bash
# Debug script to capture and analyze stdin input to the MCP server
# This helps identify what's actually being sent to the server

cd "$(dirname "$0")"

echo "🔍 Debugging MCP Server stdin input..." >&2
echo "📝 All stdin input will be logged to debug.log" >&2
echo "🚀 Starting server with input capture..." >&2

# Create a named pipe for debugging
PIPE_FILE="/tmp/mcp_debug_pipe_$$"
mkfifo "$PIPE_FILE"

# Function to cleanup pipe on exit
cleanup() {
    rm -f "$PIPE_FILE"
}
trap cleanup EXIT

# Start background process to capture and log all stdin input
{
    echo "=== MCP Server Debug Session Started: $(date) ===" >> debug.log
    while IFS= read -r line; do
        echo "[$(date '+%H:%M:%S')] STDIN: '$line'" >> debug.log
        echo "[$(date '+%H:%M:%S')] STDIN LENGTH: ${#line}" >> debug.log
        if [[ -z "$line" ]]; then
            echo "[$(date '+%H:%M:%S')] WARNING: Empty line received!" >> debug.log
        fi
        # Forward the line to the actual server
        echo "$line"
    done < "$PIPE_FILE"
} | /Users/saurabhmishr/Desktop/Configurations/maven-3.9.10/apache-maven-3.9.10/bin/mvn -q exec:java -Dexec.mainClass="com.codeforces.ai.assistant.codeforcesAIAssistantApplication.Main" &

# Redirect all stdin to our pipe for logging
cat > "$PIPE_FILE"
