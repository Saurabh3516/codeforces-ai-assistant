import ru.covariance.codeforcesapi.CodeforcesApi;
import ru.covariance.codeforcesapi.entities.Submission;
import java.util.List;

public class test_contest_status {
    public static void main(String[] args) {
        try {
            CodeforcesApi api = new CodeforcesApi();
            System.out.println("Testing contestStatus with handle KnightWithSword...");
            
            List<Submission> submissions = api.contestStatus(1000, "KnightWithSword", 1, 5);
            
            System.out.println("Success! Found " + submissions.size() + " submissions");
            if (!submissions.isEmpty()) {
                Submission first = submissions.get(0);
                System.out.println("First submission ID: " + first.getId());
                System.out.println("Contest ID: " + first.getContestId());
                System.out.println("Author: " + first.getAuthor());
            }
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
