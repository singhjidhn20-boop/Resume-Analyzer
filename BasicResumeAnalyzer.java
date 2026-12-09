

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
        String text = resumeText == null ? "" : resumeText.toLowerCase(Locale.ROOT);

        for (String skill : skillDatabase) {
            String escaped = java.util.regex.Pattern.quote(skill);
            if (skill.equals("c") || skill.equals("c++") || skill.equals("dsa")) {
                if (java.util.regex.Pattern.compile(
                        "(^|[^a-z0-9])" + escaped + "([^a-z0-9]|$)")
                        .matcher(text).find()) {
                    foundSkills.add(skill);
                }
            } else if (text.contains(skill)) {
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
