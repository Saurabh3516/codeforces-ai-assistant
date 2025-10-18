package org.leetcodeapi;

public class Queries {
    public static final String PROBLEM_LIST = """
        query problemsetQuestionList($categorySlug: String, $limit: Int, $skip: Int, $filters: QuestionListFilterInput) {
          problemsetQuestionList: questionList(
            categorySlug: $categorySlug
            limit: $limit
            skip: $skip
            filters: $filters
          ) {
            total: totalNum
            questions: data {
              acRate
              difficulty
              frontendQuestionId: questionFrontendId
              title
              titleSlug
            }
          }
        }
        """;

    public static final String USER_INFO = """
        query getUserInfo($username: String!) {
          matchedUser(username: $username) {
            username
            profile {
              realName
              userAvatar
              ranking
              countryName
              company
            }
            contestBadge {
              name
              icon
            }
            submitStatsGlobal {
              acSubmissionNum {
                difficulty
                count
              }
            }
          }
        }
    """;

    // Add other queries here...
}