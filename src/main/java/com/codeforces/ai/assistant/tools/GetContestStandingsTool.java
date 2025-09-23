package com.codeforces.ai.assistant.tools;

import com.codeforces.ai.assistant.services.CodeforcesService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.modelcontextprotocol.server.McpAsyncServerExchange;
import io.modelcontextprotocol.spec.McpSchema.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import reactor.core.publisher.Mono;
import ru.covariance.codeforcesapi.CodeforcesApiException;
import ru.covariance.codeforcesapi.entities.ContestStandings;
import ru.covariance.codeforcesapi.entities.RanklistRow;

import java.util.List;
import java.util.Map;

import static com.codeforces.ai.assistant.constants.ToolsConstants.*;

public class GetContestStandingsTool {
    
    private static final Logger logger = LoggerFactory.getLogger(GetContestStandingsTool.class);
    
    private final CodeforcesService codeforcesService;
    private final ObjectMapper objectMapper;
    private final Tool tool;

    public GetContestStandingsTool(CodeforcesService codeforcesService) {
        this.codeforcesService = codeforcesService;
        this.objectMapper = new ObjectMapper();

        this.tool = new Tool(
                GET_CONTEST_STANDINGS_TOOL_NAME,
                GET_CONTEST_STANDINGS_TOOL_DESCRIPTION,
                GET_CONTEST_STANDINGS_SCHEMA
        );

        logger.info("GetContestStandingsTool initialized");
    }
    
    public Tool getTool() {
        return tool;
    }
    
    @SuppressWarnings("unchecked")
    public Mono<CallToolResult> handle(McpAsyncServerExchange exchange, CallToolRequest request) {
        return Mono.fromCallable(() -> {
            logger.info("Processing get_contest_standings request");
            
            try {
                Map<String, Object> arguments = objectMapper.convertValue(
                    request.arguments(), 
                    new TypeReference<Map<String, Object>>() {}
                );
                
                Integer contestId = (Integer) arguments.get(CONTEST_ID);
                if (contestId == null) {
                    return createErrorResult("Contest ID is required");
                }
                
                Integer from = (Integer) arguments.get(FROM);
                Integer count = (Integer) arguments.get(COUNT);
                List<String> handles = (List<String>) arguments.get(HANDLES);
                Integer room = (Integer) arguments.get(ROOM);
                Boolean showUnofficial = (Boolean) arguments.get(SHOW_UNOFFICIAL);
                
                logger.debug("Fetching contest standings for contest: {}", contestId);
                
                ContestStandings standings = codeforcesService.getContestStandings(contestId, from, count, handles, room, showUnofficial);
                
                String response = buildStandingsResponse(standings, contestId);
                
                logger.info("Successfully retrieved contest standings for contest: {}", contestId);
                
                return new CallToolResult(
                    List.of(new TextContent(response)),
                    false
                );
                
            } catch (CodeforcesApiException e) {
                logger.error("Codeforces API error: {}", e.getMessage());
                return createErrorResult("Failed to fetch contest standings: " + e.getMessage());
                
            } catch (Exception e) {
                logger.error("Unexpected error processing request: {}", e.getMessage(), e);
                return createErrorResult("Internal error: " + e.getMessage());
            }
        });
    }
    
    private String buildStandingsResponse(ContestStandings standings, Integer contestId) {
        StringBuilder response = new StringBuilder();
        
        response.append("# 🏆 Contest Standings\n\n");
        
        // Contest info
        if (standings.getContest() != null) {
            response.append("## Contest Information\n");
            response.append("**Contest:** ").append(standings.getContest().getName()).append("\n");
            response.append("**Contest ID:** ").append(contestId).append("\n");
            response.append("**Phase:** ").append(standings.getContest().getPhase()).append("\n\n");
        }
        
        // Standings
        if (standings.getRows() != null && !standings.getRows().isEmpty()) {
            response.append("## 📊 Standings\n\n");
            
            int displayCount = Math.min(standings.getRows().size(), 20);
            for (int i = 0; i < displayCount; i++) {
                RanklistRow row = standings.getRows().get(i);
                response.append("### ").append(row.getRank()).append(". ");
                
                if (row.getParty() != null && row.getParty().getMembers() != null && !row.getParty().getMembers().isEmpty()) {
                    response.append(row.getParty().getMembers().get(0).getHandle());
                }
                response.append("\n");
                
                response.append("- **Points:** ").append(row.getPoints()).append("\n");
                response.append("- **Penalty:** ").append(row.getPenalty()).append("\n");
                
                if (row.getSuccessfulHackCount() > 0) {
                    response.append("- **Successful Hacks:** ").append(row.getSuccessfulHackCount()).append("\n");
                }
                
                response.append("\n");
            }
            
            if (standings.getRows().size() > displayCount) {
                response.append("*Showing top ").append(displayCount).append(" out of ").append(standings.getRows().size()).append(" participants*\n");
            }
        }
        
        response.append("---\n");
        response.append("🔗 **Contest URL:** https://codeforces.com/contest/").append(contestId);
        
        return response.toString();
    }
    
    private CallToolResult createErrorResult(String errorMessage) {
        return new CallToolResult(
            List.of(new TextContent("❌ Error: " + errorMessage)),
            true
        );
    }
}
