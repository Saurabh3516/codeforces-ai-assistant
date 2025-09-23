# Codeforces AI Assistant

An intelligent MCP (Model Context Protocol) server for competitive programming assistance on Codeforces.

## Features

- **User Details**: Get comprehensive user information, ratings, and statistics
- **Problem Analysis**: Analyze problems, get difficulty ratings and tags
- **Contest Information**: Access contest details, standings, and results
- **Submission Tracking**: Track and analyze user submissions
- **Rating Insights**: Monitor rating changes and performance trends

## Prerequisites

- Java 17 or higher
- Maven 3.6+

## Quick Start

This project is **completely self-contained** with all dependencies bundled locally.

### Option 1: Use Pre-built Dependencies (Recommended)

```bash
# Clone and build (dependencies already included)
git clone <repository-url>
cd codeforces-ai-assistant
chmod +x build-dependencies.sh
./build-dependencies.sh
```

### Option 2: Build from Source Dependencies

If you have the source dependencies available:

```bash
# Make sure ../codeforces-api and ../java-sdk exist
./build-dependencies.sh
```

### Run the Application

```bash
java -jar target/codeforces-ai-assistant-with-dependencies.jar
```

## Project Structure

```
codeforces-ai-assistant/
├── libs/                          # 📦 Local dependency JARs
│   ├── codeforces-api-*.jar       # Codeforces API library
│   └── mcp-*.jar                  # MCP SDK library
├── src/                           # 💻 Source code
├── target/                        # 🔨 Build output
├── build-dependencies.sh          # 🚀 Build script
├── pom.xml                        # ⚙️ Maven configuration
└── README.md                      # 📚 This file
```

## Usage

The server implements the MCP protocol and can be integrated with Claude Desktop or other MCP-compatible clients.

### Available Tools

- `get_user_details`: Retrieve detailed user information including rating, rank, and statistics
- `get_user_submissions`: Get user's submission history with filtering options
- `search_problems`: Search and filter Codeforces problems
- `get_contests`: Retrieve contest information and standings

## Configuration

Add to your Claude Desktop configuration:
```json
{
  "mcpServers": {
    "codeforces": {
      "command": "java",
      "args": ["-jar", "/path/to/codeforces-ai-assistant/target/codeforces-ai-assistant-with-dependencies.jar"]
    }
  }
}
```

## Development

### Build from Source
```bash
./build-dependencies.sh
```

### Run Tests
```bash
mvn test
```

### Debug Mode
```bash
./debug-stdio-input.sh
```

## Distribution

This project is designed to be **completely portable**:

1. **All dependencies** are bundled in the `libs/` folder
2. **No external Maven dependencies** required after building
3. **Single JAR deployment** - just run the fat JAR
4. **Easy sharing** - just zip and share the entire project folder

## Notes

- The `libs/` folder contains pre-built JAR dependencies
- The project uses Maven system dependencies for local JARs
- All external dependencies (Jackson, Reactor, SLF4J) are included in the final JAR
- No internet connection required after initial build