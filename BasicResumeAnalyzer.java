

import java.util.*;

public class BasicResumeAnalyzer implements ResumeAnalyzer {

    // Available skills for detection
    private final List<String> skillDatabase =
        Arrays.asList(
            "java", "python", "c", "c++",
            "sql", "html", "css", "javascript",
            "react", "spring", "oops",
            "dsa", "mysql", "git"
        );

    // Extract skills from resume
    @Override
    public List<String> extractSkills(String resumeText) {

        List<String> foundSkills = new ArrayList<>();

        String text = resumeText.toLowerCase();

        for (String skill : skillDatabase) {

            if (text.contains(skill)) {
                foundSkills.add(skill);
            }
        }

        return foundSkills;
    }

    // Calculate matching percentage
    @Override
    public double calculateMatch(
        List<String> candidateSkills,
        List<String> requiredSkills) {

        if (requiredSkills.isEmpty()) {
            return 0;
        }

        int matched = 0;

        for (String skill : requiredSkills) {

            if (candidateSkills.contains(
                skill.toLowerCase())) {

                matched++;
            }
        }

        return (matched * 100.0) /
               requiredSkills.size();
    }
}
