
public class JobEligibilityChecker {

    public boolean checkEligibility(
        Candidate candidate,
        Job job,
        double matchPercentage) {

        boolean degreeEligible =
            candidate.getDegree().equalsIgnoreCase(
                job.getRequiredDegree()
            );

        boolean cgpaEligible =
            candidate.getCgpa() >= job.getMinimumCgpa();

        boolean experienceEligible =
            candidate.getExperience() >=
            job.getMinimumExperience();

        boolean skillsEligible =
            matchPercentage >= job.getMinimumMatch();

        return degreeEligible &&
               cgpaEligible &&
               experienceEligible &&
               skillsEligible;
    }

    public void showResult(
        Candidate candidate,
        Job job,
        double matchPercentage) {

        System.out.println("\n===== ELIGIBILITY REPORT =====");

        System.out.println("Candidate: " +
            candidate.getName());

        System.out.println("Job: " +
            job.getJobTitle());

        System.out.println("Degree: " +
            candidate.getDegree());

        System.out.println("CGPA: " +
            candidate.getCgpa());

        System.out.println("Experience: " +
            candidate.getExperience() + " years");

        System.out.println("Skill Match: " +
            String.format("%.2f", matchPercentage) + "%");

        if (checkEligibility(candidate, job, matchPercentage)) {
            System.out.println("Status: ELIGIBLE");
        } else {
            System.out.println("Status: NOT ELIGIBLE");
        }
    }
}

