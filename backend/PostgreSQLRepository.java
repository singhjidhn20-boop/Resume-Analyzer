import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

public class PostgreSQLRepository {
    private final String url;
    private final String user;
    private final String password;

    public PostgreSQLRepository() {
        String databaseUrl = System.getenv().get("DATABASE_URL");
        if (databaseUrl != null && databaseUrl.startsWith("postgres")) {
            URI uri = URI.create(databaseUrl);
            String host = uri.getHost();
            int port = uri.getPort() > 0 ? uri.getPort() : 5432;
            String database = uri.getPath().replaceFirst("^/", "");
            url = "jdbc:postgresql://" + host + ":" + port + "/" + database
                + (uri.getQuery() == null ? "?sslmode=require" : "?" + uri.getQuery());
            String userInfo = uri.getUserInfo();
            if (userInfo == null) {
                user = System.getenv().getOrDefault("PGUSER", "postgres");
                password = System.getenv().getOrDefault("PGPASSWORD", "");
            } else {
                String[] credentials = userInfo.split(":", 2);
                user = URLDecoder.decode(credentials[0], StandardCharsets.UTF_8);
                password = credentials.length > 1
                    ? URLDecoder.decode(credentials[1], StandardCharsets.UTF_8) : "";
            }
        } else {
            url = System.getenv().getOrDefault("POSTGRES_URL", "jdbc:postgresql://localhost:5432/resume_analyzer");
            user = System.getenv().getOrDefault("POSTGRES_USER", "resume_user");
            password = System.getenv().getOrDefault("POSTGRES_PASSWORD", "resume_pass");
        }
    }

    public boolean connectAndInitialize() {
        try {
            Class.forName("org.postgresql.Driver");
            try (Connection connection = connection()) {
                initialize(connection);
                seed(connection);
                return true;
            }
        } catch (Exception exception) {
            System.out.println("PostgreSQL unavailable; demo repository fallback active: " + exception.getMessage());
            return false;
        }
    }

    private Connection connection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    private void initialize(Connection connection) throws SQLException {
        String[] statements = {
            "CREATE TABLE IF NOT EXISTS users (id SERIAL PRIMARY KEY, email VARCHAR(255) UNIQUE NOT NULL, password_hash VARCHAR(64) NOT NULL, name VARCHAR(255) NOT NULL, role VARCHAR(50) NOT NULL)",
            "CREATE TABLE IF NOT EXISTS jobs (id SERIAL PRIMARY KEY, title VARCHAR(255) NOT NULL, department VARCHAR(255), location VARCHAR(255), degree VARCHAR(255), minimum_cgpa NUMERIC(3,1), minimum_experience INTEGER, minimum_match NUMERIC(5,1), openings INTEGER, required_skills TEXT)",
            "CREATE TABLE IF NOT EXISTS candidates (id SERIAL PRIMARY KEY, name VARCHAR(255) NOT NULL, degree VARCHAR(255), cgpa NUMERIC(3,1), experience INTEGER, role VARCHAR(255), match_score INTEGER, status VARCHAR(50))",
            "CREATE TABLE IF NOT EXISTS resume_analyses (id SERIAL PRIMARY KEY, candidate_name VARCHAR(255), degree VARCHAR(255), cgpa NUMERIC(3,1), experience INTEGER, job_id INTEGER, match_percentage NUMERIC(5,1), eligible BOOLEAN, detected_skills TEXT, missing_skills TEXT, created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP)"
        };
        try (Statement statement = connection.createStatement()) {
            for (String sql : statements) statement.execute(sql);
        }
    }

    private void seed(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM users")) {
            result.next();
            if (result.getInt(1) == 0) {
                seedUsers(connection);
                seedJobs(connection);
                seedCandidates(connection);
            }
        }
    }

    private void seedUsers(Connection connection) throws SQLException {
        String sql = "INSERT INTO users(email,password_hash,name,role) VALUES (?,?,?,?,?)";
        insertUser(connection, "student@synapse.demo", "student123", "Jordan Lee", "Student");
        insertUser(connection, "employer@synapse.demo", "employer123", "Priya Nair", "Employer");
        insertUser(connection, "admin@synapse.demo", "admin123", "Dr. Alex Kim", "College Admin");
    }

    private void insertUser(Connection connection, String email, String password, String name, String role) throws SQLException {
        String sql = "INSERT INTO users(email,password_hash,name,role) VALUES (?,?,?,?) ON CONFLICT(email) DO NOTHING";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email);
            statement.setString(2, sha256(password));
            statement.setString(3, name);
            statement.setString(4, role);
            statement.executeUpdate();
        }
    }

    private void seedJobs(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM jobs")) {
            result.next();
            if (result.getInt(1) > 0) return;
        }
        insertJob(connection, "Java Developer", "Engineering", "Bengaluru", "B.Tech CSE", 7.0, 0, 60.0, 3, "java,sql,spring,dsa");
        insertJob(connection, "Frontend Engineer", "Product", "Remote", "B.Tech IT", 7.5, 1, 65.0, 4, "html,css,javascript,react");
        insertJob(connection, "Backend Engineer", "Platform", "Pune", "B.E. CSE", 7.0, 2, 70.0, 2, "java,sql,spring,mysql");
        insertJob(connection, "Full Stack Developer", "Digital", "Hyderabad", "MCA", 7.5, 1, 60.0, 3, "java,react,sql,git");
    }

    private void seedCandidates(Connection connection) throws SQLException {
        try (Statement statement = connection.createStatement();
             ResultSet result = statement.executeQuery("SELECT COUNT(*) FROM candidates")) {
            result.next();
            if (result.getInt(1) > 0) return;
        }
        Object[][] rows = {
            {"Aarav Sharma","B.Tech CSE",8.7,3,"Java Developer",92,"Eligible"},
            {"Maya Chen","B.Tech IT",9.1,4,"Frontend Engineer",89,"Eligible"},
            {"Leo Martins","B.E. CSE",7.9,2,"Backend Engineer",84,"Eligible"},
            {"Nina Patel","MCA",8.4,3,"Full Stack Developer",81,"Eligible"},
            {"Owen Brooks","B.Tech CSE",7.6,1,"QA Engineer",76,"Review"},
            {"Sara Wilson","B.Sc. CS",8.2,5,"Data Analyst",73,"Review"},
            {"Ethan Park","B.Tech IT",7.4,2,"Frontend Engineer",71,"Review"},
            {"Zara Khan","M.Tech CSE",9.3,6,"Backend Engineer",94,"Eligible"},
            {"Liam Davis","B.E. IT",7.1,1,"Java Developer",68,"Review"},
            {"Isha Roy","BCA",8.8,3,"Full Stack Developer",87,"Eligible"},
            {"Noah Garcia","B.Tech CSE",6.9,2,"QA Engineer",64,"Review"},
            {"Emma Stone","MCA",8.5,4,"Data Analyst",79,"Eligible"}
        };
        String sql = "INSERT INTO candidates(name,degree,cgpa,experience,role,match_score,status) VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (Object[] row : rows) {
                for (int i = 0; i < row.length; i++) statement.setObject(i + 1, row[i]);
                statement.addBatch();
            }
            statement.executeBatch();
        }
    }

    public Map<String, String> authenticate(String email, String password) {
        String sql = "SELECT name,role FROM users WHERE email=? AND password_hash=?";
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, email.toLowerCase());
            statement.setString(2, sha256(password));
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    Map<String, String> user = new LinkedHashMap<>();
                    user.put("name", result.getString("name"));
                    user.put("role", result.getString("role"));
                    return user;
                }
            }
        } catch (SQLException exception) {
            System.out.println("Authentication database error: " + exception.getMessage());
        }
        return null;
    }

    public List<Map<String, Object>> jobs() {
        List<Map<String, Object>> jobs = new ArrayList<>();
        String sql = "SELECT id,title,department,location,degree,minimum_cgpa,minimum_experience,minimum_match,openings,required_skills FROM jobs ORDER BY id";
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                Map<String, Object> job = new LinkedHashMap<>();
                job.put("id", result.getInt("id"));
                job.put("title", result.getString("title"));
                job.put("department", result.getString("department"));
                job.put("location", result.getString("location"));
                job.put("degree", result.getString("degree"));
                job.put("minimumCgpa", result.getDouble("minimum_cgpa"));
                job.put("minimumExperience", result.getInt("minimum_experience"));
                job.put("minimumMatch", result.getDouble("minimum_match"));
                job.put("openings", result.getInt("openings"));
                job.put("requiredSkills", split(result.getString("required_skills")));
                jobs.add(job);
            }
        } catch (SQLException exception) {
            System.out.println("Jobs database error: " + exception.getMessage());
        }
        return jobs;
    }

    public List<Map<String, Object>> candidates() {
        List<Map<String, Object>> candidates = new ArrayList<>();
        String sql = "SELECT name,degree,cgpa,experience,role,match_score,status FROM candidates ORDER BY match_score DESC";
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {
            while (result.next()) {
                Map<String, Object> candidate = new LinkedHashMap<>();
                candidate.put("name", result.getString("name"));
                candidate.put("degree", result.getString("degree"));
                candidate.put("cgpa", result.getDouble("cgpa"));
                candidate.put("experience", result.getInt("experience"));
                candidate.put("role", result.getString("role"));
                candidate.put("match", result.getInt("match_score"));
                candidate.put("status", result.getString("status"));
                candidates.add(candidate);
            }
        } catch (SQLException exception) {
            System.out.println("Candidates database error: " + exception.getMessage());
        }
        return candidates;
    }

    public void insertJob(Map<String, String> body) throws SQLException {
        try (Connection connection = connection()) {
            insertJob(connection, body.get("title"), body.get("department"), body.get("location"),
                body.get("degree"), parseDouble(body.get("minimumCgpa"), 0),
                parseInt(body.get("minimumExperience"), 0), parseDouble(body.get("minimumMatch"), 60),
                1, body.getOrDefault("requiredSkills", "").replace("\n", ","));
        }
    }

    private void insertJob(Connection connection, String title, String department, String location,
                           String degree, double cgpa, int experience, double match, int openings,
                           String skills) throws SQLException {
        String sql = "INSERT INTO jobs(title,department,location,degree,minimum_cgpa,minimum_experience,minimum_match,openings,required_skills) VALUES (?,?,?,?,?,?,?,?,?)";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, title);
            statement.setString(2, department);
            statement.setString(3, location);
            statement.setString(4, degree);
            statement.setDouble(5, cgpa);
            statement.setInt(6, experience);
            statement.setDouble(7, match);
            statement.setInt(8, openings);
            statement.setString(9, skills);
            statement.executeUpdate();
        }
    }

    public void saveAnalysis(Map<String, Object> result) throws SQLException {
        String sql = "INSERT INTO resume_analyses(candidate_name,degree,cgpa,experience,job_id,match_percentage,eligible,detected_skills,missing_skills) VALUES (?,?,?,?,?,?,?,?,?)";
        try (Connection connection = connection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, (String) result.get("candidate"));
            statement.setString(2, (String) result.get("degree"));
            statement.setDouble(3, (Double) result.get("cgpa"));
            statement.setInt(4, (Integer) result.get("experience"));
            statement.setInt(5, (Integer) result.get("jobId"));
            statement.setDouble(6, (Double) result.get("matchPercentage"));
            statement.setBoolean(7, (Boolean) result.get("eligible"));
            statement.setString(8, String.join(",", (List<String>) result.get("detectedSkills")));
            statement.setString(9, String.join(",", (List<String>) result.get("missingSkills")));
            statement.executeUpdate();
        }
    }

    private static List<String> split(String value) {
        List<String> values = new ArrayList<>();
        if (value == null) return values;
        for (String item : value.split(",")) if (!item.trim().isEmpty()) values.add(item.trim());
        return values;
    }

    private static double parseDouble(String value, double fallback) {
        try { return Double.parseDouble(value); } catch (Exception ignored) { return fallback; }
    }

    private static int parseInt(String value, int fallback) {
        try { return Integer.parseInt(value); } catch (Exception ignored) { return fallback; }
    }

    public static String sha256(String value) {
        try {
            java.security.MessageDigest digest = java.security.MessageDigest.getInstance("SHA-256");
            StringBuilder result = new StringBuilder();
            for (byte item : digest.digest(value.getBytes(java.nio.charset.StandardCharsets.UTF_8))) {
                result.append(String.format("%02x", item));
            }
            return result.toString();
        } catch (Exception exception) {
            throw new RuntimeException(exception);
        }
    }
}
