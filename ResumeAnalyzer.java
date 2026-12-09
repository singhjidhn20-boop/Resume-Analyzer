
import java.util.List;

public interface ResumeAnalyzer {

    List<String> extractSkills(String resumeText);

    double calculateMatch(
        List<String> candidateSkills,
        List<String> requiredSkills
    );
}

