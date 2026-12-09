
import java.util.List;

public class Job {

    private String jobTitle;
    private String requiredDegree;
    private double minimumCgpa;
    private int minimumExperience;
    private List<String> requiredSkills;
    private double minimumMatch;

    public Job(String jobTitle, String requiredDegree,
               double minimumCgpa, int minimumExperience,
               List<String> requiredSkills,
               double minimumMatch) {

        this.jobTitle = jobTitle;
        this.requiredDegree = requiredDegree;
        this.minimumCgpa = minimumCgpa;
        this.minimumExperience = minimumExperience;
        this.requiredSkills = requiredSkills;
        this.minimumMatch = minimumMatch;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public String getRequiredDegree() {
        return requiredDegree;
    }

    public double getMinimumCgpa() {
        return minimumCgpa;
    }

    public int getMinimumExperience() {
        return minimumExperience;
    }

    public List<String> getRequiredSkills() {
        return requiredSkills;
    }

    public double getMinimumMatch() {
        return minimumMatch;
    }
}

