#!/bin/bash
# Simple script to start the Codeforces MCP Server
# This can be used directly by Claude/Cursor MCP configuration

cd "$(dirname "$0")"
/Users/saurabhmishr/Desktop/Configurations/maven-3.9.10/apache-maven-3.9.10/bin/mvn -q exec:java -Dexec.mainClass="com.codeforces.ai.assistant.codeforcesAIAssistantApplication.Main"
