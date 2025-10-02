# Pre-built JAR Distribution

This folder contains pre-built JAR files for easy distribution and download.

## Current Release

**File**: `codeforces-ai-assistant-with-dependencies.jar`
- **Version**: 1.0.0-SNAPSHOT
- **Size**: ~6.3 MB
- **Dependencies**: All dependencies included (fat JAR)
- **Java Version**: Requires Java 17+

## Download & Usage

1. **Download**: Right-click the JAR file above and select "Save link as..." or "Download"
2. **Save**: Place it anywhere on your computer (remember the full path)
3. **Configure**: Add to your Claude Desktop configuration
4. **Run**: Restart Claude Desktop and start asking questions!

## Configuration Example

```json
{
  "mcpServers": {
    "codeforces-ai-assistant": {
      "command": "java",
      "args": ["-jar", "/path/to/your/codeforces-ai-assistant-with-dependencies.jar"]
    }
  }
}
```

Replace `/path/to/your/` with the actual path where you saved the JAR file.

## Support

For setup help, issues, or questions:
- **GitHub Issues**: [Report problems](https://github.com/Saurabh3516/codeforces-ai-assistant/issues)
- **Documentation**: Check the main README.md for detailed setup instructions
