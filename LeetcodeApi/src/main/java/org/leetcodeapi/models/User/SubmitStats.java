package org.leetcodeapi.models.User;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.leetcodeapi.models.User.AcSubmission;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public class SubmitStats {
    private List<AcSubmission> acSubmissionNum;

    public List<AcSubmission> getAcSubmissionNum() {
        return acSubmissionNum;
    }

    public void setAcSubmissionNum(List<AcSubmission> acSubmissionNum) {
        this.acSubmissionNum = acSubmissionNum;
    }
    // getters & setters
}
