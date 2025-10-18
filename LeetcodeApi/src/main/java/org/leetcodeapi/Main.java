package org.leetcodeapi;

import org.leetcodeapi.models.Question;
import org.leetcodeapi.models.User.UserProfile;

import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) throws IOException {
        LeetCodeClient client = new LeetCodeClient();

        // Create request using factory
        List<Question> questions = client.getProblemsetQuestions(5, 0);

        questions.forEach(q -> {
            System.out.println("Title: " + q.getTitle());
            System.out.println("Slug: " + q.getTitleSlug());
            System.out.println("Difficulty: " + q.getDifficulty());
            System.out.println("AC Rate: " + q.getAcRate());
            System.out.println("-----");
        });

        UserProfile user = client.getUserInfo("Manjunath0408");

        System.out.println("Username: " + user.getUsername());
        System.out.println("Name: " + user.getProfile().getRealName());
        System.out.println("Ranking: " + user.getProfile().getRanking());
        System.out.println("Company: " + user.getProfile().getCompany());
        System.out.println("Country: " + user.getProfile().getCountryName());

        System.out.println("Badges:" + user.getContestBadge().getName());

        System.out.println("Problems solved:");
        user.getSubmitStatsGlobal().getAcSubmissionNum().forEach(s ->
                System.out.println(s.getDifficulty() + ": " + s.getCount())
        );
    }
}