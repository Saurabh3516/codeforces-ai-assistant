import ru.covariance.codeforcesapi.CodeforcesApi;
import ru.covariance.codeforcesapi.entities.Submission;
import java.util.List;

public class test_user_submissions {
    public static void main(String[] args) {
        try {
            CodeforcesApi api = new CodeforcesApi();
            System.out.println("Testing userStatus with handle KnightWithSword...");
            
            List<Submission> submissions = api.userStatus("KnightWithSword", 1, 5);
            
            System.out.println("Success! Found " + submissions.size() + " submissions");
            if (!submissions.isEmpty()) {
                Submission first = submissions.get(0);
                System.out.println("First submission ID: " + first.getId());
                System.out.println("Verdict: " + first.getVerdict());
                if (first.getProblem() != null) {
                    System.out.println("Problem: " + first.getProblem().getName());
                }
            }
            
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
