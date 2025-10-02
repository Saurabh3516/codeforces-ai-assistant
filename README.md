# 🤖 Codeforces AI Assistant

An intelligent **MCP (Model Context Protocol) server** that brings Codeforces competitive programming insights directly to **Claude Desktop**. Get user profiles, find problems, analyze contests, and track performance using natural language queries!

## ✨ Features

- **🔍 User Analysis**: Get comprehensive user profiles, ratings, ranks, and statistics
- **🎯 Problem Discovery**: Search problems by tags, difficulty, rating ranges with smart filtering
- **🏆 Contest Insights**: Access contest standings, submissions, and rating changes
- **📊 Performance Tracking**: Monitor rating history, submission patterns, and trends
- **📝 Recent Activity**: Track recent submissions, actions, and blog posts
- **👥 Community Data**: Browse rated users and community statistics

## 🛠 Available Tools (12 Total)

| Tool | Description | Example Query |
|------|-------------|---------------|
| `get_user_details` | User profiles, ratings, ranks | *"Show me tourist's profile"* |
| `search_problems` | Find problems by tags/difficulty | *"Find 1500-rated DP problems"* |
| `get_user_submissions` | Submission history with filters | *"Get my recent submissions"* |
| `get_contests` | Contest listings and details | *"Show upcoming contests"* |
| `get_user_rating_history` | Rating progression over time | *"Track my rating changes"* |
| `get_contest_standings` | Contest leaderboards | *"Get Div 2 standings"* |
| `get_contest_submissions` | Contest-specific submissions | *"Show contest submissions"* |
| `get_contest_rating_changes` | Rating changes after contests | *"Rating changes for Round 900"* |
| `get_rated_users` | Browse rated user lists | *"Show top rated users"* |
| `get_recent_submissions` | Platform-wide recent activity | *"Recent submissions"* |
| `get_recent_actions` | Recent platform activities | *"Latest platform actions"* |
| `get_user_blogs` | User blog posts | *"Show user's blog posts"* |

## 🚀 Quick Start for Users

**Want to use this with Claude Desktop? Choose your method:**

### Method 1: Pre-built JAR (Recommended for Users)
**Perfect for trying out the tools without any setup!**

1. **Download the JAR**:
   - Go to [GitHub Releases](https://github.com/Saurabh3516/codeforces-ai-assistant/releases)
   - Download `codeforces-ai-assistant-with-dependencies.jar`
   - Place it anywhere on your system

2. **Configure Claude Desktop**:
   ```json
   {
     "mcpServers": {
       "codeforces-ai-assistant": {
         "command": "java",
         "args": [
           "-jar",
           "/FULL/PATH/TO/codeforces-ai-assistant-with-dependencies.jar"
         ]
       }
     }
   }
   ```
   
3. **Restart Claude Desktop** and look for the 🔧 hammer icon!

### Method 2: Shell Script (For Development/Customization)
**Perfect if you want to modify the code or contribute!**

1. **Clone and build**:
   ```bash
   git clone https://github.com/Saurabh3516/codeforces-ai-assistant.git
   cd codeforces-ai-assistant
   chmod +x build-dependencies.sh
   ./build-dependencies.sh
   ```

2. **Configure Claude Desktop**:
   ```json
   {
     "mcpServers": {
       "codeforces-ai-assistant": {
         "command": "/FULL/PATH/TO/codeforces-ai-assistant/start-mcp-server.sh"
       }
     }
   }
   ```

3. **Restart Claude Desktop** and start coding!

## 📋 Prerequisites

- **Java 17+** (required for running)
- **Maven 3.6+** (only for development/building)
- **Claude Desktop** (for MCP integration)

## 🛠 Developer Setup

This project is **completely self-contained** with all dependencies bundled locally.

### Option 1: Use Pre-built Dependencies (Recommended)

```bash
# Clone and build (dependencies already included)
git clone https://github.com/Saurabh3516/codeforces-ai-assistant.git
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

### Development Commands

```bash
# Build the project
mvn clean package

# Run with Maven (development)
./start-mcp-server.sh

# Run JAR directly
java -jar target/codeforces-ai-assistant-with-dependencies.jar

# Skip tests during build
mvn clean package -DskipTests
```

## 📁 Project Structure

```
codeforces-ai-assistant/
├── src/main/java/com/codeforces/ai/assistant/
│   ├── application/               # 🚀 Main application entry
│   ├── constants/                 # 📝 Constants and configurations
│   ├── server/                    # 🖥️ MCP server implementation
│   ├── services/                  # 🔧 Codeforces API service layer
│   ├── tools/                     # 🛠️ 12 MCP tools implementation
│   └── utils/                     # 🔨 Utility classes
├── src/main/resources/
│   ├── schema/                    # 📋 JSON schemas for tools
│   └── logback.xml               # 📊 Logging configuration
├── libs/                          # 📦 Local dependency JARs
│   ├── codeforces-api-*.jar       # Codeforces API library
│   └── mcp-*.jar                  # MCP SDK library
├── target/                        # 🔨 Build output
│   └── codeforces-ai-assistant-with-dependencies.jar  # 📦 Fat JAR
├── build-dependencies.sh          # 🚀 Build script
├── start-mcp-server.sh           # 🎯 Development server script
├── pom.xml                        # ⚙️ Maven configuration
└── README.md                      # 📚 This file
```

## 🎯 Usage Examples

Once configured with Claude Desktop, you can ask natural language questions:

### User Analysis
- *"Show me tourist's profile and recent performance"*
- *"Get user details for handle 'Petr'"*
- *"What's my current rating and rank?"*

### Problem Discovery
- *"Find some 1500-rated dynamic programming problems"*
- *"Search for graph problems between 1600-1800 rating"*
- *"Show me recent problems with 'greedy' tag"*

### Contest Insights
- *"Get the standings for the last Div 2 contest"*
- *"Show rating changes from Codeforces Round 900"*
- *"What contests are happening this week?"*

### Performance Tracking
- *"Show my submission history for the last month"*
- *"Track my rating progression over time"*
- *"Analyze my recent contest performance"*

## 🔧 Configuration Details

### Claude Desktop Config File Locations
- **macOS**: `~/Library/Application Support/Claude/claude_desktop_config.json`
- **Windows**: `%APPDATA%\Claude\claude_desktop_config.json`
- **Linux**: `~/.config/Claude/claude_desktop_config.json`

### Important Notes
- **Use absolute paths** to avoid path resolution issues
- **Avoid spaces in directory names** when possible
- **Restart Claude Desktop** completely after config changes
- **Look for 🔧 hammer icon** to confirm MCP server is loaded

## 🚨 Troubleshooting

### Common Issues

**Issue**: "Server disconnected" error
- **Solution**: Check that Java 17+ is installed and JAR path is correct

**Issue**: "Unable to access jarfile" error  
- **Solution**: Use absolute path to JAR file in configuration

**Issue**: Tools not appearing in Claude Desktop
- **Solution**: Completely quit and restart Claude Desktop

**Issue**: Path with spaces causing problems
- **Solution**: Use full absolute paths in JSON configuration

### Verification Steps
1. **Test Java**: `java -version` (should show 17+)
2. **Test JAR**: `java -jar /path/to/codeforces-ai-assistant-with-dependencies.jar`
3. **Check config**: Verify JSON syntax in Claude Desktop config
4. **Restart Claude**: Completely quit and restart Claude Desktop

## 🤝 Contributing

We welcome contributions! Here's how to get started:

1. **Fork the repository**
2. **Create a feature branch**: `git checkout -b feature/amazing-feature`
3. **Make your changes** and test thoroughly
4. **Follow the existing code style** and use constants from `ToolsConstants.java`
5. **Commit your changes**: `git commit -m 'Add amazing feature'`
6. **Push to the branch**: `git push origin feature/amazing-feature`
7. **Open a Pull Request**

### Development Guidelines
- Use constants from `ToolsConstants.java` instead of hardcoded strings
- Add comprehensive logging for debugging
- Include JSON schema validation for new tools
- Test with both Maven and JAR execution methods
- Update documentation for any new features

## 📄 License

This project is open source and available under the [MIT License](LICENSE).

## 🙏 Acknowledgments

- **Codeforces** for providing the excellent competitive programming platform and API
- **Model Context Protocol (MCP)** team for the amazing protocol specification
- **Claude Desktop** for MCP integration support
- **Competitive Programming Community** for inspiration and feedback

## 📞 Support & Contact

- **GitHub Issues**: [Report bugs or request features](https://github.com/Saurabh3516/codeforces-ai-assistant/issues)
- **Discussions**: [Join the conversation](https://github.com/Saurabh3516/codeforces-ai-assistant/discussions)
- **LinkedIn**: [Connect with the developer](https://linkedin.com/in/saurabh-mishra-profile)

---

**Made with ❤️ for the competitive programming community!**

*Enhance your competitive programming journey with AI-powered insights!* 🚀

