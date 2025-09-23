# Cloudflare Workers Deployment for Codeforces AI Assistant

This directory contains the Cloudflare Workers deployment configuration for the Codeforces AI Assistant. Since Cloudflare Workers run JavaScript/WebAssembly and cannot directly execute Java applications, this deployment provides an HTTP API wrapper that directly calls the Codeforces API.

## Features

- 🚀 **Serverless Deployment**: Runs on Cloudflare's global edge network
- 🌐 **HTTP API**: RESTful endpoints for all MCP tools
- ⚡ **Fast Response Times**: Direct API calls without Java overhead
- 🔒 **CORS Support**: Browser-compatible for web applications
- 📊 **Built-in Monitoring**: Request logging and error tracking

## Available Endpoints

### Base URL
```
https://your-worker.your-subdomain.workers.dev
```

### API Endpoints

- `GET /` - API documentation
- `GET /health` - Health check
- `GET /tools` - List available tools
- `POST /tools/{tool_name}` - Execute a specific tool

### Supported Tools

1. **get_user_details** - Get user information
   ```bash
   POST /tools/get_user_details
   {"handle": "tourist"}
   ```

2. **search_problems** - Search for problems
   ```bash
   POST /tools/search_problems
   {"tags": ["dp", "graphs"], "difficulty": 2000}
   ```

3. **get_user_submissions** - Get user submissions
   ```bash
   POST /tools/get_user_submissions
   {"handle": "tourist", "count": 50}
   ```

4. **get_contests** - Get contests list
   ```bash
   POST /tools/get_contests
   {"gym": false}
   ```

5. **get_user_rating_history** - Get rating history
   ```bash
   POST /tools/get_user_rating_history
   {"handle": "tourist"}
   ```

## Prerequisites

1. **Node.js** (>=16.0.0)
2. **Cloudflare Account**
3. **Wrangler CLI** (Cloudflare's deployment tool)

## Setup Instructions

### 1. Install Dependencies

```bash
cd cloudflare
npm install -g wrangler
npm install
```

### 2. Authenticate with Cloudflare

```bash
wrangler login
```

### 3. Configure Your Worker

Edit `wrangler.toml` to customize:
- Worker name
- Custom domains (optional)
- Environment variables
- Resource limits

### 4. Development

Run locally for testing:
```bash
npm run dev
```

### 5. Deploy

#### Deploy to Staging
```bash
npm run deploy:staging
```

#### Deploy to Production
```bash
npm run deploy:production
```

## Configuration

### Custom Domain (Optional)

To use a custom domain:

1. Add your domain to Cloudflare
2. Update `wrangler.toml` routes section:
   ```toml
   [env.production]
   routes = [
     { pattern = "api.yourdomain.com/*", zone_name = "yourdomain.com" }
   ]
   ```

### Environment Variables

Add environment-specific configuration in `wrangler.toml`:

```toml
[vars]
ENVIRONMENT = "production"
API_VERSION = "1.0.0"
RATE_LIMIT = "1000"
```

## Usage Examples

### JavaScript/Browser

```javascript
// Get user details
const response = await fetch('https://your-worker.workers.dev/tools/get_user_details', {
  method: 'POST',
  headers: {
    'Content-Type': 'application/json',
  },
  body: JSON.stringify({
    handle: 'tourist'
  })
});

const data = await response.json();
console.log(data.result.users[0]);
```

### cURL

```bash
# Health check
curl https://your-worker.workers.dev/health

# Get user details
curl -X POST https://your-worker.workers.dev/tools/get_user_details \
  -H "Content-Type: application/json" \
  -d '{"handle": "tourist"}'

# Search problems
curl -X POST https://your-worker.workers.dev/tools/search_problems \
  -H "Content-Type: application/json" \
  -d '{"tags": ["dp"], "difficulty": 2000}'
```

### Python

```python
import requests

# Get user details
response = requests.post(
    'https://your-worker.workers.dev/tools/get_user_details',
    json={'handle': 'tourist'}
)

user_data = response.json()
print(user_data['result']['users'][0])
```

## Monitoring and Logs

### View Real-time Logs
```bash
npm run tail
```

### Cloudflare Dashboard
- Analytics: Monitor request volume and response times
- Logs: View detailed request/response logs
- Metrics: Track CPU usage and errors

## Advantages of This Approach

1. **Global Distribution**: Runs on Cloudflare's edge network
2. **No Cold Starts**: Unlike traditional serverless functions
3. **Built-in Security**: DDoS protection and rate limiting
4. **Cost Effective**: 100,000 requests/day on free tier
5. **Easy Scaling**: Automatic scaling to handle traffic spikes

## Limitations

- **Request Timeout**: 100ms CPU time limit (adjustable with paid plans)
- **Memory Limit**: 128MB (adjustable with paid plans)
- **No Persistent Storage**: Use KV storage for caching if needed

## Alternative Deployment Option

If you prefer to deploy the original Java application, consider:

1. **Cloudflare Tunnel**: Expose your local/server Java application
2. **External Hosting**: Deploy to services like Railway, Heroku, or DigitalOcean
3. **Cloudflare Load Balancer**: Route traffic to multiple Java instances

## Support

For issues or questions:
- Check Cloudflare Workers documentation
- Review Wrangler CLI documentation
- Monitor deployment logs for debugging

---

This deployment provides a production-ready, scalable solution for your Codeforces AI Assistant that leverages Cloudflare's global infrastructure for optimal performance.
