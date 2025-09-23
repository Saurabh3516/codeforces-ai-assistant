/**
 * Cloudflare Worker for Codeforces AI Assistant MCP Server
 * This worker acts as an HTTP-to-MCP bridge, allowing web clients to interact with the MCP server
 */

// CORS headers for browser compatibility
const corsHeaders = {
  'Access-Control-Allow-Origin': '*',
  'Access-Control-Allow-Methods': 'GET, POST, PUT, DELETE, OPTIONS',
  'Access-Control-Allow-Headers': 'Content-Type, Authorization',
};

// Available MCP tools and their schemas
const AVAILABLE_TOOLS = {
  'get_user_details': {
    description: 'Get user details from Codeforces API',
    parameters: {
      type: 'object',
      properties: {
        handle: { type: 'string', description: 'Codeforces user handle' }
      },
      required: ['handle']
    }
  },
  'search_problems': {
    description: 'Search for problems on Codeforces',
    parameters: {
      type: 'object',
      properties: {
        tags: { type: 'array', items: { type: 'string' }, description: 'Problem tags to filter by' },
        difficulty: { type: 'number', description: 'Problem difficulty rating' }
      }
    }
  },
  'get_user_submissions': {
    description: 'Get user submissions from Codeforces',
    parameters: {
      type: 'object',
      properties: {
        handle: { type: 'string', description: 'Codeforces user handle' },
        from: { type: 'number', description: 'Start index (1-based)' },
        count: { type: 'number', description: 'Number of submissions to return' }
      },
      required: ['handle']
    }
  },
  'get_contests': {
    description: 'Get contests from Codeforces',
    parameters: {
      type: 'object',
      properties: {
        gym: { type: 'boolean', description: 'Include gym contests' }
      }
    }
  },
  'get_user_rating_history': {
    description: 'Get user rating history from Codeforces',
    parameters: {
      type: 'object',
      properties: {
        handle: { type: 'string', description: 'Codeforces user handle' }
      },
      required: ['handle']
    }
  }
};

export default {
  async fetch(request, env, ctx) {
    const url = new URL(request.url);
    
    // Handle CORS preflight requests
    if (request.method === 'OPTIONS') {
      return new Response(null, { headers: corsHeaders });
    }

    // Root endpoint - API documentation
    if (url.pathname === '/') {
      return new Response(JSON.stringify({
        name: 'Codeforces AI Assistant API',
        description: 'HTTP API wrapper for Codeforces MCP Server',
        version: '1.0.0',
        endpoints: {
          '/': 'This documentation',
          '/health': 'Health check endpoint',
          '/tools': 'List available tools',
          '/tools/{tool_name}': 'Execute a specific tool'
        },
        available_tools: Object.keys(AVAILABLE_TOOLS)
      }, null, 2), {
        headers: { 'Content-Type': 'application/json', ...corsHeaders }
      });
    }

    // Health check endpoint
    if (url.pathname === '/health') {
      return new Response(JSON.stringify({
        status: 'healthy',
        timestamp: new Date().toISOString(),
        version: '1.0.0'
      }), {
        headers: { 'Content-Type': 'application/json', ...corsHeaders }
      });
    }

    // List available tools
    if (url.pathname === '/tools' && request.method === 'GET') {
      return new Response(JSON.stringify({
        tools: AVAILABLE_TOOLS
      }, null, 2), {
        headers: { 'Content-Type': 'application/json', ...corsHeaders }
      });
    }

    // Execute tool endpoint
    if (url.pathname.startsWith('/tools/') && request.method === 'POST') {
      const toolName = url.pathname.substring(7); // Remove '/tools/'
      
      if (!AVAILABLE_TOOLS[toolName]) {
        return new Response(JSON.stringify({
          error: 'Tool not found',
          available_tools: Object.keys(AVAILABLE_TOOLS)
        }), {
          status: 404,
          headers: { 'Content-Type': 'application/json', ...corsHeaders }
        });
      }

      try {
        const requestBody = await request.json();
        
        // Call the actual Codeforces API directly (since we can't run Java in Workers)
        const result = await executeCodeforcesTool(toolName, requestBody);
        
        return new Response(JSON.stringify({
          tool: toolName,
          result: result,
          timestamp: new Date().toISOString()
        }), {
          headers: { 'Content-Type': 'application/json', ...corsHeaders }
        });
        
      } catch (error) {
        return new Response(JSON.stringify({
          error: 'Failed to execute tool',
          message: error.message,
          tool: toolName
        }), {
          status: 500,
          headers: { 'Content-Type': 'application/json', ...corsHeaders }
        });
      }
    }

    // 404 for unknown endpoints
    return new Response(JSON.stringify({
      error: 'Endpoint not found',
      available_endpoints: ['/', '/health', '/tools', '/tools/{tool_name}']
    }), {
      status: 404,
      headers: { 'Content-Type': 'application/json', ...corsHeaders }
    });
  }
};

/**
 * Execute Codeforces API calls directly from the worker
 * This bypasses the need for the Java MCP server in a serverless environment
 */
async function executeCodeforcesTool(toolName, parameters) {
  const BASE_URL = 'https://codeforces.com/api';
  
  switch (toolName) {
    case 'get_user_details':
      const userResponse = await fetch(`${BASE_URL}/user.info?handles=${parameters.handle}`);
      const userData = await userResponse.json();
      
      if (userData.status !== 'OK') {
        throw new Error(`Codeforces API error: ${userData.comment || 'Unknown error'}`);
      }
      
      return {
        users: userData.result,
        metadata: {
          fetched_at: new Date().toISOString(),
          api_endpoint: 'user.info'
        }
      };

    case 'search_problems':
      const problemsResponse = await fetch(`${BASE_URL}/problemset.problems`);
      const problemsData = await problemsResponse.json();
      
      if (problemsData.status !== 'OK') {
        throw new Error(`Codeforces API error: ${problemsData.comment || 'Unknown error'}`);
      }
      
      let filteredProblems = problemsData.result.problems;
      
      // Apply tag filter if provided
      if (parameters.tags && parameters.tags.length > 0) {
        filteredProblems = filteredProblems.filter(problem => 
          parameters.tags.some(tag => 
            problem.tags && problem.tags.includes(tag)
          )
        );
      }
      
      // Apply difficulty filter if provided
      if (parameters.difficulty) {
        filteredProblems = filteredProblems.filter(problem => 
          problem.rating === parameters.difficulty
        );
      }
      
      return {
        problems: filteredProblems.slice(0, 50), // Limit to 50 problems
        total_found: filteredProblems.length,
        filters_applied: {
          tags: parameters.tags || [],
          difficulty: parameters.difficulty || null
        },
        metadata: {
          fetched_at: new Date().toISOString(),
          api_endpoint: 'problemset.problems'
        }
      };

    case 'get_user_submissions':
      const submissionsUrl = `${BASE_URL}/user.status?handle=${parameters.handle}` +
        (parameters.from ? `&from=${parameters.from}` : '') +
        (parameters.count ? `&count=${parameters.count}` : '&count=50');
      
      const submissionsResponse = await fetch(submissionsUrl);
      const submissionsData = await submissionsResponse.json();
      
      if (submissionsData.status !== 'OK') {
        throw new Error(`Codeforces API error: ${submissionsData.comment || 'Unknown error'}`);
      }
      
      return {
        submissions: submissionsData.result,
        metadata: {
          fetched_at: new Date().toISOString(),
          api_endpoint: 'user.status',
          parameters: parameters
        }
      };

    case 'get_contests':
      const contestsUrl = `${BASE_URL}/contest.list` + 
        (parameters.gym ? '?gym=true' : '');
      
      const contestsResponse = await fetch(contestsUrl);
      const contestsData = await contestsResponse.json();
      
      if (contestsData.status !== 'OK') {
        throw new Error(`Codeforces API error: ${contestsData.comment || 'Unknown error'}`);
      }
      
      return {
        contests: contestsData.result,
        metadata: {
          fetched_at: new Date().toISOString(),
          api_endpoint: 'contest.list',
          includes_gym: parameters.gym || false
        }
      };

    case 'get_user_rating_history':
      const ratingResponse = await fetch(`${BASE_URL}/user.rating?handle=${parameters.handle}`);
      const ratingData = await ratingResponse.json();
      
      if (ratingData.status !== 'OK') {
        throw new Error(`Codeforces API error: ${ratingData.comment || 'Unknown error'}`);
      }
      
      return {
        rating_changes: ratingData.result,
        metadata: {
          fetched_at: new Date().toISOString(),
          api_endpoint: 'user.rating'
        }
      };

    default:
      throw new Error(`Tool '${toolName}' is not implemented`);
  }
}
