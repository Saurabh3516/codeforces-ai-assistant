package com.codeforces.ai.assistant.tools;

import com.codeforces.ai.assistant.services.CodeforcesService;
import io.modelcontextprotocol.spec.McpSchema.CallToolRequest;
import io.modelcontextprotocol.spec.McpSchema.CallToolResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import ru.covariance.codeforcesapi.entities.User;
// Removed StepVerifier import - testing synchronously instead

import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

/**
 * Unit tests for GetUserDetailsTool
 */
class GetUserDetailsToolTest {

    @Mock
    private CodeforcesService codeforcesService;

    private GetUserDetailsTool getUserDetailsTool;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        getUserDetailsTool = new GetUserDetailsTool(codeforcesService);
    }

    @Test
    void shouldReturnToolDefinition() {
        var tool = getUserDetailsTool.getTool();
        
        assertThat(tool.name()).isEqualTo("get_user_details");
        assertThat(tool.description()).contains("Retrieve comprehensive information");
    }

    @Test
    void shouldHandleValidUserRequest() throws Exception {
        // Given
        String handle = "tourist";
        User mockUser = new User();
        mockUser.setHandle(handle);
        mockUser.setFirstName("Gennady");
        mockUser.setLastName("Korotkevich");
        mockUser.setEmail("tourist@example.com");
        mockUser.setCountry("Belarus");
        mockUser.setCity("Gomel");
        mockUser.setOrganization("ITMO University");
        mockUser.setRating(3800);
        mockUser.setMaxRating(3900);
        mockUser.setRank("legendary grandmaster");
        mockUser.setMaxRank("legendary grandmaster");
        mockUser.setRegistrationTimeSeconds(1234567890);
        mockUser.setLastOnlineTimeSeconds(1640995200);
        mockUser.setAvatar("https://avatar.url");
        mockUser.setTitlePhoto("https://title.url");
        mockUser.setContribution(100);
        mockUser.setFriendOfCount(5000);
        
        when(codeforcesService.getUserInfo(handle)).thenReturn(Optional.of(mockUser));
        
        CallToolRequest request = new CallToolRequest(
            "get_user_details",
            Map.of("handle", handle)
        );

        // When
        CallToolResult result = getUserDetailsTool.handle(null, request).block();
        
        // Then
        assertThat(result.isError()).isFalse();
        assertThat(result.content()).hasSize(1);
        
        String content = result.content().get(0).toString();
        assertThat(content).contains("tourist");
        assertThat(content).contains("Gennady");
        assertThat(content).contains("Korotkevich");
        assertThat(content).contains("3800"); // rating
    }

    @Test
    void shouldHandleUserNotFound() throws Exception {
        // Given
        String handle = "nonexistentuser";
        when(codeforcesService.getUserInfo(handle)).thenReturn(Optional.empty());
        
        CallToolRequest request = new CallToolRequest(
            "get_user_details",
            Map.of("handle", handle)
        );

        // When
        CallToolResult result = getUserDetailsTool.handle(null, request).block();
        
        // Then
        assertThat(result.isError()).isTrue();
        assertThat(result.content().get(0).toString()).contains("User not found");
    }

    @Test
    void shouldHandleEmptyHandle() {
        // Given
        CallToolRequest request = new CallToolRequest(
            "get_user_details",
            Map.of("handle", "")
        );

        // When
        CallToolResult result = getUserDetailsTool.handle(null, request).block();
        
        // Then
        assertThat(result.isError()).isTrue();
        assertThat(result.content().get(0).toString()).contains("Handle is required");
    }
}
