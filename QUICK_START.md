# 🚀 Quick Start - Codeforces AI Assistant for Claude Desktop

Get Codeforces competitive programming insights directly in Claude Desktop with just 3 simple steps!

## ⚡ 3-Step Setup (2 minutes)

### Step 1: Download the JAR File
1. Clone this repository: `git clone https://github.com/Saurabh3516/codeforces-ai-assistant.git`
2. Build the JAR: `cd codeforces-ai-assistant && mvn clean package`
3. Get the JAR: `target/codeforces-ai-assistant-with-dependencies.jar`
4. Save it anywhere on your system (remember the full path!)

### Step 2: Configure Claude Desktop
1. Open Claude Desktop configuration file:
   - **macOS**: `~/Library/Application Support/Claude/claude_desktop_config.json`
   - **Windows**: `%APPDATA%\Claude\claude_desktop_config.json`
   - **Linux**: `~/.config/Claude/claude_desktop_config.json`

2. Add this configuration (replace `{yourJarLocation}` with actual path):
```json
{
  "mcpServers": {
    "codeforces-ai-assistant": {
      "command": "java",
      "args": [
        "-jar",
        "{yourJarLocation}/codeforces-ai-assistant-with-dependencies.jar"
      ]
    }
  }
}
```

**Example:**
```json
{
  "mcpServers": {
    "codeforces-ai-assistant": {
      "command": "java",
      "args": [
        "-jar",
        "/Users/john/Downloads/codeforces-ai-assistant-with-dependencies.jar"
      ]
    }
  }
}
```

### Step 3: Restart Claude Desktop
1. Completely quit Claude Desktop
2. Restart Claude Desktop
3. Check **Claude > Settings > Developer** to verify the MCP server is connected - you now have Codeforces tools!

## 🎯 Available Tools

Once configured, you can ask Claude things like:

- **"Show me tourist's profile and recent performance"**
- **"Find some 1500-rated DP problems for practice"**
- **"Get the standings for Codeforces Round 900"**
- **"Analyze my submission history for user handle 'yourhandle'"**
- **"Show recent contest results and rating changes"**

## 🛠 What You Can Do

**12 powerful tools** for competitive programming insights! See the [full README](README.md#-available-tools-12-total) for complete details.

## ✅ Verification

After setup, start a new conversation in Claude Desktop and try:
```
"Get user details for handle 'tourist'"
```

You should see detailed information about the user including rating, rank, and statistics.

## 🆘 Troubleshooting

**Issue**: "Server disconnected" error
- **Solution**: Check Java 17+ is installed (`java -version`) and JAR path is correct

**Issue**: "Unable to access jarfile" error
- **Solution**: Use the **full absolute path** to your JAR file (no `~` or relative paths)

**Issue**: Tools not appearing
- **Solution**: Completely quit and restart Claude Desktop, then check **Claude > Settings > Developer**

**Issue**: Path with spaces causing problems
- **Solution**: Make sure your path is properly quoted in the JSON configuration

**Need more help?** Run the verification script: `./verify-setup.sh`

## 📞 Need Help?

- **GitHub Issues**: [Report bugs or get support](https://github.com/Saurabh3516/codeforces-ai-assistant/issues)
- **Full Documentation**: [See README.md](README.md) for complete setup guide
- **Verification Script**: Run `./verify-setup.sh` to diagnose issues

---

**🎉 Enjoy AI-powered competitive programming insights!**
