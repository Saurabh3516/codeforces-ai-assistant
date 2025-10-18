package org.leetcodeapi.models.User;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.leetcodeapi.models.User.Badge;
import org.leetcodeapi.models.User.Profile;
import org.leetcodeapi.models.User.SubmitStats;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class UserProfile {
    private String username;
    private Profile profile;
    private Badge contestBadge;
    private SubmitStats submitStatsGlobal;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public Profile getProfile() {
        return profile;
    }

    public void setProfile(Profile profile) {
        this.profile = profile;
    }

    public Badge getContestBadge() { return contestBadge; }
    public void setContestBadge(Badge contestBadge) { this.contestBadge = contestBadge; }

    public SubmitStats getSubmitStatsGlobal() {
        return submitStatsGlobal;
    }

    public void setSubmitStatsGlobal(SubmitStats submitStatsGlobal) {
        this.submitStatsGlobal = submitStatsGlobal;
    }

    // getters & setters
}







