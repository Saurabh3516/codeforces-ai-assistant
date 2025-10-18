package org.leetcodeapi.responses;

import org.leetcodeapi.models.Question;

import java.util.List;

public class ProblemListResponse {
    private ProblemsetQuestionList problemsetQuestionList;

    public ProblemsetQuestionList getProblemsetQuestionList() { return problemsetQuestionList; }
    public void setProblemsetQuestionList(ProblemsetQuestionList problemsetQuestionList) { this.problemsetQuestionList = problemsetQuestionList; }

    public static class ProblemsetQuestionList {
        private int total;
        private List<Question> questions;

        public int getTotal() { return total; }
        public void setTotal(int total) { this.total = total; }

        public List<Question> getQuestions() { return questions; }
        public void setQuestions(List<Question> questions) { this.questions = questions; }
    }
}
