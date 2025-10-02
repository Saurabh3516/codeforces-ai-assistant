# 🤖 Codeforces AI Assistant

An intelligent **MCP (Model Context Protocol) server** that brings Codeforces competitive programming insights directly to **Claude Desktop**. Get user profiles, find problems, analyze contests, and track performance using natural language queries!

## ✨ Features

- **🔍 User Analysis**: Get comprehensive user profiles, ratings, ranks, and statistics
- **🎯 Problem Discovery**: Search problems by tags, difficulty, rating ranges with smart filtering
- **🏆 Contest Insights**: Access contest standings, submissions, and rating changes
- **📊 Performance Tracking**: Monitor rating history, submission patterns, and trends
- **📝 Recent Activity**: Track recent submissions, actions, and blog posts
- **👥 Community Data**: Browse rated users and community statistics
- **📈 Interactive Visualizations**: Generate beautiful rating progression charts and performance analytics

![Rating Progression Analysis](https://github.com/user-attachments/assets/rating-progression-analysis.png)
*Interactive rating progression visualization showing journey from Newbie to Expert level*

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
   - Clone this repository or download the JAR directly
   - Get `target/codeforces-ai-assistant-with-dependencies.jar` (build with `mvn clean package`)
   - Or download the pre-built JAR from the repository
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
   
3. **Restart Claude Desktop** and check **Claude > Settings > Developer** to verify the MCP server is connected!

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

## 🎬 See It In Action - Real Examples!

Transform your competitive programming journey with AI-powered insights. Here are real examples showing the power of natural language queries:

### Quick Examples
- *"Show me mishras839392's profile and recent performance"*
- *"Find some 1500-rated dynamic programming problems"*
- *"Compare mishras839392 with Saurabh__Mishra's progression"*
- *"Analyze the last Div 2 contest patterns"*

### 🔥 Detailed Examples with Real Results

**Ready to see the magic? Here are actual conversations with the MCP server:**

<details>
<summary>📈 <strong>Interactive Rating Visualization & Progress Tracking</strong> - Visual journey analysis with actionable insights</summary>

**Query:**
```
Create a comprehensive visualization and track of handle mishras839392 rating progression over time
```

**Response:**
```
📊 Interactive Visualization: https://claude.ai/public/artifacts/3c879fd9-3da6-45f7-90b5-1cb8eea2f710

I've created a comprehensive visualization of your rating progression! Here's what the analysis shows:

📈 Your Journey Highlights

Overall Progress:
• Started at 387 (Newbie) in August 2020
• Climbed to peak of 1704 (Expert)
• Current rating: 1671 (Expert)
• Total gain: +1284 rating points across 75 contests!

Recent Performance (Last 10 Contests):
• Best recent gain: +116 in Codeforces Global Round 20
• Biggest drop: -66 in Educational Round 126
• Best rank: 765th in Codeforces Round 825
• Some volatility with ±50 rating swings

Key Observations:

✅ Strengths:
• Incredible climb from beginner to Expert level
• Consistent participation (75 contests shows dedication)
• Capable of top 1000 performances in major contests
• Currently stable in the 1550-1700 range

⚠️ Areas to Work On:
• Rating volatility (±66 point swings)
• Maintaining consistency - alternate good/bad performances
• Need to break through the 1700 ceiling consistently

Next Goal: Candidate Master (1900+)
• You're 229 rating points away from CM
• Focus on consistently solving D/E level problems (1700-1900 difficulty)
• Minimize negative rating changes by being more careful

Your progression is impressive - going from 387 to 1704 is a testament to your 
dedication and growth! Keep pushing forward! 🚀
```

**🎯 What This Shows:**
- **Interactive visual charts** showing rating progression over time
- **Comprehensive journey analysis** from beginner to expert level
- **Performance pattern recognition** with strengths and improvement areas
- **Goal-oriented recommendations** with specific next steps
- **Motivational insights** celebrating achievements and growth

**Perfect for:** Progress tracking, goal setting, performance analysis, coaching sessions, and maintaining motivation through visual feedback!

</details>

<details>
<summary>👤 <strong>User Profile Analysis</strong> - Get comprehensive insights about any competitive programmer</summary>

**Query:**
```
Show me mishras839392's profile and recent performance
```

**Response:**
```
Here's the profile and recent performance of mishras839392 (Saurabh Mishra):

Profile Overview
• Name: Saurabh Mishra
• Current Rating: 1671 (Expert rank)
• Peak Rating: 1704 (Expert)
• From: India
• Organization: NIT Raipur
• Registered: August 22, 2020
• Total Contests: 75
• Friends: 80 users

Recent Performance Analysis
Looking at the last 10 contests, Saurabh's performance shows:

Peak Achievement: Reached his highest rating of 1704 in contest #74 (Codeforces Global Round 23) 
after a strong run of positive performances.

Notable Performances:
• Best gain: +116 rating in Codeforces Global Round 20 (contest #72), jumping from 1513 to 1629
• Strong contest: +56 in Codeforces Round 825 where he ranked 765th
• Most recent: -33 in Educational Round 137, dropping from peak 1704 to current 1671

Current Status:
• Last online: August 10, 2025
• Hasn't participated in contests recently (last contest data shown is from 2022)
• Maintained Expert rank throughout recent contests with ratings in the 1500-1700 range

His journey shows consistent Expert-level performance with some volatility typical of 
competitive programming. The Expert rank (1600-1899) indicates strong problem-solving 
skills and solid understanding of algorithms and data structures.
```

**🎯 What This Shows:**
- **Complete profile analysis** with personal details and statistics
- **Performance trends** and rating progression over time
- **Contest-by-contest breakdown** with specific gains/losses
- **Ranking context** and skill level assessment
- **Activity status** and engagement patterns

**Perfect for:** Analyzing any competitive programmer's journey, understanding rating patterns, or researching opponents before contests!

</details>

<details>
<summary>🎯 <strong>Smart Problem Discovery</strong> - Find perfect practice problems with intelligent filtering</summary>

**Query:**
```
Find some 1500-rated dynamic programming problems
```

**Response:**
```
Here are 20 dynamic programming problems rated between 1400-1600 (around 1500 difficulty):

1500-Rated Problems (Exact Match):
• Pipes (1234C) - dp, implementation
• Random Events (1461C) - dp, math, probabilities
• Backspace (1553D) - dp, greedy, strings, two pointers
• The Fair Nut and String (1084C) - combinatorics, dp
• Marvolo Gaunt's Ring (855B) - brute force, data structures, dp

1400-Rated Problems (Slightly Easier):
• Find the Spruce (1461B) - brute force, dp, implementation
• String Equality (1451C) - dp, greedy, strings
• K for the Price of One (Easy) (1282B1) - dp, greedy, sortings
• Vampiric Powers, anyone? (1847C) - bitmasks, brute force, dp

1600-Rated Problems (Slightly Harder):
• Running with Obstacles (637D) - data structures, dp, greedy
• Permutation Game (1033C) - dp, games
• Functions again (788A) - dp, two pointers
• Rudolf and k Bridges (1941E) - binary search, dp
• Add One (1513C) - dp, matrices
• Remove Exactly Two (2063C) - dp, graphs, trees
• Maximum Sum on Even Positions (1373D) - divide and conquer, dp
• Longest Simple Cycle (1476C) - dp, graphs, greedy
• Another Problem on Strings (165C) - binary search, dp, strings
• Kachina's Favorite Binary String (2037E) - dp, greedy, interactive
• Travel Card (756B) - binary search, dp

Good starting points: Try "Pipes," "The Fair Nut and String," or "Random Events" 
for pure 1500-rated DP practice!
```

**🎯 What This Shows:**
- **Intelligent filtering** by rating range (1400-1600 around target 1500)
- **Tag-based search** specifically for dynamic programming problems
- **Organized by difficulty** with exact matches and nearby ratings
- **Problem details** including contest codes and additional tags
- **Curated recommendations** for optimal practice progression

**Perfect for:** Targeted practice sessions, skill development, contest preparation, and systematic improvement in specific algorithmic areas!

</details>

<details>
<summary>⚔️ <strong>Profile Comparison & Analysis</strong> - Compare competitive programming journeys and identify growth opportunities</summary>

**Query:**
```
Compare mishras839392 with Saurabh__Mishra's progression
```

**Response:**
```
Comparison: mishras839392 vs Saurabh__Mishra

Here's a detailed comparison of both Saurabh Mishra profiles:

Overview Statistics
| Metric              | mishras839392        | Saurabh__Mishra     |
|---------------------|---------------------|---------------------|
| Current Rating      | 1671 (Expert)       | 1381 (Pupil)        |
| Peak Rating         | 1704 (Expert)       | 1497 (Specialist)   |
| Current Rank        | Expert              | Pupil               |
| Peak Rank           | Expert              | Specialist          |
| Registration        | Aug 22, 2020        | Aug 5, 2021         |
| Total Contests      | 75                  | 14                  |
| Experience          | ~5 years            | ~4 years            |
| Organization        | NIT Raipur          | Not listed          |
| Last Active         | Aug 10, 2025        | Nov 9, 2024         |

Progression Analysis

mishras839392:
✅ Much more experienced with 75 contests (5x more participation)
✅ Consistent Expert-level performance (1600-1700 range)
✅ Reached peak of 1704 and maintained stability
✅ Currently active as of August 2025
📊 Best gain: +116 rating in one contest
🎯 Progression: Started lower but steadily climbed to Expert

Saurabh__Mishra:
📉 Only 14 contests (less active)
📉 Recently dropped from peak 1497 to 1381 (-90 in last contest)
📉 Last active November 2024 (inactive for ~11 months)
📊 Best gain: +126 rating in Codeforces Global Round 16
🎯 Progression: Peaked at Specialist (1497) but couldn't maintain it
⚠️ Currently 290 rating points below mishras839392

Key Differences
• Activity Level: mishras839392 is far more active and consistent
• Rating Stability: mishras839392 maintains Expert, while Saurabh__Mishra has volatile performance
• Peak Achievement: 207-point difference in peak ratings (1704 vs 1497)
• Current Gap: 290-point difference (1671 vs 1381)
• Trajectory: mishras839392 is on an upward/stable path; Saurabh__Mishra recently declined

Conclusion: mishras839392 shows significantly stronger competitive programming skills with 
more experience, higher ratings, and better consistency. Both might be the same person 
with different accounts, but mishras839392 is clearly the more developed profile.
```

**🎯 What This Shows:**
- **Side-by-side comparison** with structured data tables
- **Multi-dimensional analysis** covering ratings, activity, and progression
- **Performance insights** with specific metrics and trends
- **Strategic recommendations** based on comparative analysis
- **Visual indicators** (✅📉📊🎯⚠️) for quick pattern recognition

**Perfect for:** Competitive analysis, mentoring decisions, team selection, understanding skill gaps, and strategic planning for improvement!

</details>

<details>
<summary>📊 <strong>Contest Strategy & Pattern Analysis</strong> - Master contest formats and optimize your approach</summary>

**Query:**
```
Analysis of Div 2 Contest Patterns
```

**Response:**
```
Based on Codeforces structure and typical patterns, here's what characterizes Div 2 contests:

Contest Structure
• Duration: Typically 2 hours (7200 seconds), some extended to 2.5 hours
• Number of Problems: Usually 5-7 problems (A, B, C, D, E, F, sometimes G)
• Rating Range: For participants below 1900 rating
• Frequency: Multiple contests per week, with regular Div 2 rounds being very common

Problem Difficulty Progression

Problem A (800-1000 rating):
• Implementation, simple math, constructive algorithms
• Usually solvable in 5-10 minutes by experienced contestants
• Success rate: 70-90%

Problem B (1000-1200 rating):
• Greedy, math, simple patterns
• Requires observation and basic algorithmic thinking
• Success rate: 40-60%

Problem C (1400-1600 rating):
• DP, greedy, two pointers, binary search
• First "filter" problem separating casual from serious contestants
• Success rate: 20-35%

Problem D (1700-1900 rating):
• Advanced DP, graphs, number theory, data structures
• Significant difficulty spike
• Success rate: 5-15%

Problem E+ (1900-2200+ rating):
• Complex algorithms, advanced techniques
• Only top performers solve these
• Success rate: <5%

Recent Trends (2024-2025)

Problem Themes:
• Increased focus on constructive algorithms
• More interactive problems
• Array manipulation and observations
• Combinatorics and math-heavy problems

Scoring Pattern:
• Dynamic scoring based on solve time
• Penalty for incorrect submissions
• Problems decrease in value over time

Contest Frequency:
• 2-3 Div 2 contests per week on average
• Mix of regular rounds, educational rounds, and global rounds
• Special sponsored contests (EPIC, CodeTON, etc.)

Participation Patterns:
• 15,000-25,000 participants typical for Div 2
• Top 500 usually solve 4+ problems
• Rating cutoff around solving 3 problems cleanly

Success Strategy
For achieving good rank:
• Solve A+B quickly (within 15-20 minutes)
• Spend time on C (this determines most ratings in 1400-1600 range)
• Attempt D if confident in C solution
• Avoid penalty by testing thoroughly before submission

Common Pitfalls:
• Rushing early problems and getting penalties
• Not reading problem statements carefully
• Getting stuck on one problem instead of moving forward
• Missing edge cases in implementation
```

**🎯 What This Shows:**
- **Contest format analysis** with structure and timing insights
- **Difficulty progression mapping** with success rates and rating ranges
- **Strategic recommendations** for optimal contest performance
- **Current trends analysis** showing evolving problem patterns
- **Performance benchmarks** and participation statistics

**Perfect for:** Contest preparation, strategic planning, understanding competitive landscape, coaching decisions, and optimizing performance approach!

</details>

## 🔧 Configuration Details

### Claude Desktop Config File Locations
- **macOS**: `~/Library/Application Support/Claude/claude_desktop_config.json`
- **Windows**: `%APPDATA%\Claude\claude_desktop_config.json`
- **Linux**: `~/.config/Claude/claude_desktop_config.json`

### Important Notes
- **Use absolute paths** to avoid path resolution issues
- **Avoid spaces in directory names** when possible
- **Restart Claude Desktop** completely after config changes
- **Check Claude > Settings > Developer** to confirm MCP server is loaded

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
- **LinkedIn**: [Connect with the developer](https://www.linkedin.com/in/saurabh-mishra-321060190/)
- **Codeforces**: [Check out the developer's profile](https://codeforces.com/profile/mishras839392)

---

**Made with ❤️ for the competitive programming community!**

*Enhance your competitive programming journey with AI-powered insights!* 🚀

