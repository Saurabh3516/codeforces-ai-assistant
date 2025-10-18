package org.leetcodeapi.responses;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.leetcodeapi.models.User.UserProfile;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserProfileResponse {

    private UserProfile matchedUser;

    public UserProfile getMatchedUser() { return matchedUser; }
    public void setMatchedUser(UserProfile matchedUser) { this.matchedUser = matchedUser; }
}
