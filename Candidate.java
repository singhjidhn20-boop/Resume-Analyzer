public class Candidate {

    private String name;
    private String degree;
    private double cgpa;
    private int experience;
    private String resumeText;

    // Constructor
    public Candidate(String name, String degree,
                     double cgpa, int experience,
                     String resumeText) {

        this.name = name;
        this.degree = degree;
        this.cgpa = cgpa;
        this.experience = experience;
        this.resumeText = resumeText;
    }

    // Getter methods
    public String getName() {
        return name;
    }

    public String getDegree() {
        return degree;
    }

    public double getCgpa() {
        return cgpa;
    }

    public int getExperience() {
        return experience;
    }

    public String getResumeText() {
        return resumeText;
    }
}

