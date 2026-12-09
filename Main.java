

import java.util.*;

public class Main {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        System.out.println("================================");
        System.out.println(" RESUME ANALYZER SYSTEM");
        System.out.println("================================");

        // Candidate input
        System.out.print("Enter candidate name: ");
        String name = sc.nextLine();

        System.out.print("Enter degree: ");
        String degree = sc.nextLine();

        System.out.print("Enter CGPA: ");
        double cgpa = sc.nextDouble();

        System.out.print("Enter experience (years): ");
        int experience = sc.nextInt();

        sc.nextLine();

        System.out.println("Enter resume text:");
        String resumeText = sc.nextLine();

        // Create candidate object
        Candidate candidate = new Candidate(
            name, degree, cgpa, experience, resumeText
        );

        // Job requirements
        List<String> requiredSkills = Arrays.asList(
            "java", "sql", "html", "css", "dsa"
        );

        Job job = new Job(
            "Java Developer",
            "B.Tech CSE",
            7.0,
            0,
            requiredSkills,
            60.0
        );

        // Resume analysis
        ResumeAnalyzer analyzer =
            new BasicResumeAnalyzer();

        List<String> skills =
            analyzer.extractSkills(resumeText);

        System.out.println("\n===== RESUME ANALYSIS =====");

        System.out.println("Detected Skills: " + skills);

        System.out.println("Required Skills: " +
            requiredSkills);

        // Find missing skills
        List<String> missingSkills =
            new ArrayList<>(requiredSkills);

        missingSkills.removeAll(skills);

        System.out.println("Missing Skills: " +
            missingSkills);

        // Calculate percentage
        double matchPercentage =
            analyzer.calculateMatch(
                skills, requiredSkills
            );

        System.out.println("Match Percentage: " +
            String.format("%.2f", matchPercentage) + "%");

        // Eligibility checking
        JobEligibilityChecker checker =
            new JobEligibilityChecker();

        checker.showResult(
            candidate, job, matchPercentage
        );

        sc.close();
    }
}
