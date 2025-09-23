# Railway Deployment Guide for Codeforces AI Assistant

This guide will help you deploy your Java MCP server to Railway for **free** with auto-deployment from GitHub.

## 🚂 **What is Railway?**

Railway is a deployment platform that:
- ✅ **Free tier**: $5 credit monthly (resets each month)
- ✅ **Auto-deploys** from GitHub pushes
- ✅ **Zero configuration** for Java applications
- ✅ **Persistent URLs** (no sleeping like Heroku free tier)
- ✅ **Built-in monitoring** and logs

## 📋 **Prerequisites**

1. **GitHub account** (to store your code)
2. **Railway account** (free signup)
3. **Your code pushed to GitHub**

## 🚀 **Step-by-Step Deployment**

### **Step 1: Prepare Your GitHub Repository**

1. **Create a GitHub repository** (if not already done):
   ```bash
   # In your project directory
   git remote add origin https://github.com/yourusername/codeforces-ai-assistant.git
   git branch -M main
   git push -u origin main
   ```

2. **Ensure all files are committed**:
   ```bash
   git add .
   git commit -m "Ready for Railway deployment"
   git push
   ```

### **Step 2: Sign Up for Railway**

1. **Visit**: https://railway.app/
2. **Sign up** with your GitHub account (recommended)
3. **Verify your account** via email

### **Step 3: Deploy Your Project**

1. **Click "Deploy from GitHub"** on Railway dashboard
2. **Connect your GitHub account** (if not done during signup)
3. **Select your repository**: `codeforces-ai-assistant`
4. **Choose deployment branch**: `main`
5. **Click "Deploy"**

Railway will automatically:
- ✅ Detect it's a Java project (from `pom.xml`)
- ✅ Run your `build-dependencies.sh` script
- ✅ Build the fat JAR with dependencies
- ✅ Start your MCP server

### **Step 4: Configure Environment (Optional)**

1. **Go to your project** in Railway dashboard
2. **Click "Variables"** tab
3. **Add any needed environment variables**:
   - `LOG_LEVEL=INFO`
   - `ENVIRONMENT=production`

### **Step 5: Get Your URL**

1. **In Railway dashboard**, go to your project
2. **Click "Settings"** → **"Domains"**
3. **Generate domain** - you'll get something like:
   ```
   https://codeforces-ai-assistant-production.up.railway.app
   ```

## 🔧 **Testing Your Deployment**

### **Test 1: Health Check**
```bash
curl https://your-app.up.railway.app/health
```

### **Test 2: MCP Protocol (if HTTP endpoints added)**
```bash
curl -X POST https://your-app.up.railway.app/mcp \
  -H "Content-Type: application/json" \
  -d '{"jsonrpc": "2.0", "id": 1, "method": "tools/list"}'
```

### **Test 3: Logs**
- **In Railway dashboard**: Click "Deployments" → "View Logs"
- **Via CLI**: `railway logs` (after installing Railway CLI)

## 📊 **Monitoring Your Application**

### **Railway Dashboard**
- **CPU/Memory usage**
- **Request metrics**
- **Error logs**
- **Deployment history**

### **Free Tier Limits**
- **$5 credit/month** (resets monthly)
- **Sleeps after 1 hour** of inactivity (on free tier)
- **512MB RAM** maximum
- **1 vCPU** shared

## 🔄 **Auto-Deployment Setup**

**Already configured!** Every time you push to GitHub:

1. **Make changes** to your code
2. **Commit and push**:
   ```bash
   git add .
   git commit -m "Update MCP server"
   git push
   ```
3. **Railway automatically deploys** the changes
4. **Check deployment** in Railway dashboard

## 🌐 **Connecting to Your MCP Server**

### **Option 1: Direct HTTP Connection**
If you add HTTP endpoints to your Java server:
```
https://your-app.up.railway.app/mcp
```

### **Option 2: MCP Remote Proxy**
For stdio MCP clients like Claude Desktop:
```bash
npx mcp-remote https://your-app.up.railway.app/sse
```

### **Option 3: Cloudflare Tunnel (Advanced)**
For additional security and custom domains:
- Set up Cloudflare Tunnel
- Point to your Railway URL
- Get custom domain like `mcp.yourdomain.com`

## 🐛 **Troubleshooting**

### **Build Failures**
1. **Check logs** in Railway dashboard
2. **Verify `build-dependencies.sh`** runs locally
3. **Ensure all dependencies** are in `libs/` folder

### **Runtime Errors**
1. **Check application logs** in Railway
2. **Verify JAR file** is created in `target/`
3. **Test locally** with same JAR file

### **Connection Issues**
1. **Verify URL** is accessible
2. **Check Railway domain** configuration
3. **Test with curl** commands above

## 💰 **Cost Management**

### **Free Tier Tips**
- **Monitor usage** in Railway dashboard
- **$5 credit** usually covers small MCP servers
- **Upgrade to Pro** ($5/month) for always-on service

### **Usage Optimization**
- **Efficient logging** (avoid DEBUG level in production)
- **Resource limits** in `railway.toml`
- **Monitor CPU/memory** usage

## 🔗 **Useful Links**

- **Railway Documentation**: https://docs.railway.app/
- **Railway Status**: https://status.railway.app/
- **Railway Discord**: Join for community support
- **GitHub Repository**: Your code repository

## 🎉 **Success!**

Once deployed, your MCP server will be accessible globally at:
```
https://your-unique-name.up.railway.app
```

You can now connect Claude Desktop, MCP Inspector, or any MCP client to your remote server!

---

## 📝 **Next Steps**

1. **Test your deployment** using the steps above
2. **Add HTTP endpoints** to your Java server (optional)
3. **Set up custom domain** with Cloudflare (optional)
4. **Monitor and optimize** based on usage

Your Codeforces AI Assistant is now live and globally accessible! 🚀
