import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class ResumeServer {
    private static PostgreSQLRepository repository = new PostgreSQLRepository();
    private static boolean databaseConnected = false;
    private static final Map<String, Map<String, String>> DEMO_ACCOUNTS = createDemoAccounts();

    private static Map<String, Map<String, String>> createDemoAccounts() {
        Map<String, Map<String, String>> accounts = new LinkedHashMap<>();
        accounts.put("student@synapse.demo", demoAccount("Student", "student123", "student-token", "Jordan Lee"));
        accounts.put("employer@synapse.demo", demoAccount("Employer", "employer123", "employer-token", "Priya Nair"));
        accounts.put("admin@synapse.demo", demoAccount("College Admin", "admin123", "admin-token", "Dr. Alex Kim"));
        accounts.put("demo@synapse.ai", demoAccount("Administrator", "demo123", "synapse-demo-token", "Alex Kim"));
        return accounts;
    }

    private static Map<String, String> demoAccount(String role, String password, String token, String name) {
        Map<String, String> account = new LinkedHashMap<>();
        account.put("role", role);
        account.put("password", password);
        account.put("token", token);
        account.put("name", name);
        return account;
    }

    private static final List<Map<String, Object>> CANDIDATES = Arrays.asList(
        candidate("Aarav Sharma", "B.Tech CSE", 8.7, 3, "Java Developer", 92, "Eligible"),
        candidate("Maya Chen", "B.Tech IT", 9.1, 4, "Frontend Engineer", 89, "Eligible"),
        candidate("Leo Martins", "B.E. CSE", 7.9, 2, "Backend Engineer", 84, "Eligible"),
        candidate("Nina Patel", "MCA", 8.4, 3, "Full Stack Developer", 81, "Eligible"),
        candidate("Owen Brooks", "B.Tech CSE", 7.6, 1, "QA Engineer", 76, "Review"),
        candidate("Sara Wilson", "B.Sc. CS", 8.2, 5, "Data Analyst", 73, "Review"),
        candidate("Ethan Park", "B.Tech IT", 7.4, 2, "Frontend Engineer", 71, "Review"),
        candidate("Zara Khan", "M.Tech CSE", 9.3, 6, "Backend Engineer", 94, "Eligible"),
        candidate("Liam Davis", "B.E. IT", 7.1, 1, "Java Developer", 68, "Review"),
        candidate("Isha Roy", "BCA", 8.8, 3, "Full Stack Developer", 87, "Eligible"),
        candidate("Noah Garcia", "B.Tech CSE", 6.9, 2, "QA Engineer", 64, "Review"),
        candidate("Emma Stone", "MCA", 8.5, 4, "Data Analyst", 79, "Eligible")
    );

    private static final List<Map<String, Object>> JOBS = Arrays.asList(
        job("Java Developer", "Engineering", "Bengaluru", "B.Tech CSE", 7.0, 0, 60.0, 3, "Java", "SQL", "Spring", "DSA"),
        job("Frontend Engineer", "Product", "Remote", "B.Tech IT", 7.5, 1, 65.0, 4, "HTML", "CSS", "JavaScript", "React"),
        job("Backend Engineer", "Platform", "Pune", "B.E. CSE", 7.0, 2, 70.0, 2, "Java", "SQL", "Spring", "MySQL"),
        job("Full Stack Developer", "Digital", "Hyderabad", "MCA", 7.5, 1, 60.0, 3, "Java", "React", "SQL", "Git")
    );

    public static void main(String[] args) throws IOException {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "8080"));
        databaseConnected = repository.connectAndInitialize();
        HttpServer server = HttpServer.create(new java.net.InetSocketAddress(port), 0);

        server.createContext("/api/auth/demo", exchange -> {
            if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
                send(exchange, 204, "");
                return;
            }
            if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                send(exchange, 405, "{\"error\":\"Method not allowed\"}");
                return;
            }
            Map<String, String> body = parseFormJson(readBody(exchange));
            String email = body.getOrDefault("email", "").toLowerCase(Locale.ROOT);
            Map<String, String> account = DEMO_ACCOUNTS.get(email);
            Map<String, String> databaseUser = databaseConnected
                ? repository.authenticate(email, body.getOrDefault("password", "")) : null;
            if (databaseUser == null) {
                if (account == null || !account.get("password").equals(body.getOrDefault("password", ""))) {
                    send(exchange, 401, "{\"error\":\"Invalid demo credentials\"}");
                    return;
                }
            } else {
                account = new LinkedHashMap<>();
                account.put("role", databaseUser.get("role"));
                account.put("name", databaseUser.get("name"));
                account.put("token", roleToken(databaseUser.get("role")));
            }
            if (account == null) {
                send(exchange, 401, "{\"error\":\"Invalid demo credentials\"}");
                return;
            }
            send(exchange, 200, "{\"token\":\"" + account.get("token")
                + "\",\"user\":{\"name\":\"" + escapeJson(account.get("name"))
                + "\",\"email\":\"" + escapeJson(email)
                + "\",\"role\":\"" + escapeJson(account.get("role")) + "\"}}");
        });

        server.createContext("/api/stats", exchange -> requireAuth(exchange, () ->
            send(exchange, 200, statsJson())));
        server.createContext("/api/candidates", exchange -> requireAuth(exchange, () -> {
            List<Map<String, Object>> candidates = databaseConnected
                ? repository.candidates() : CANDIDATES;
            send(exchange, 200, "{\"candidates\":" + listJson(candidates) + "}");
        }));
        server.createContext("/api/jobs", exchange -> requireAuth(exchange, () -> {
            if ("POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                Map<String, String> body = parseFormJson(readBody(exchange));
                if (!databaseConnected) {
                    send(exchange, 503, "{\"error\":\"PostgreSQL is unavailable\"}");
                    return;
                }
                try {
                    repository.insertJob(body);
                    send(exchange, 201, "{\"created\":true}");
                } catch (Exception exception) {
                    send(exchange, 500, "{\"error\":\"Could not create job\"}");
                }
            } else {
                List<Map<String, Object>> jobs = databaseConnected ? repository.jobs() : JOBS;
                send(exchange, 200, "{\"jobs\":" + listJson(jobs) + "}");
            }
        }));
        server.createContext("/api/analyze", exchange -> {
            requireAuth(exchange, () -> {
                if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
                    send(exchange, 405, "{\"error\":\"Method not allowed\"}");
                    return;
                }
                analyze(exchange);
            });
        });
        server.createContext("/api/health", exchange -> send(exchange, 200,
            "{\"status\":\"ok\",\"service\":\"Resume Analyzer\",\"database\":\""
                + (databaseConnected ? "postgresql" : "fallback")
                + "\",\"date\":\"" + LocalDate.now() + "\"}"));
        server.createContext("/", ResumeServer::serveStatic);

        server.setExecutor(null);
        server.start();
        System.out.println("Synapse Resume Intelligence running at http://localhost:" + port);
    }

    private static Map<String, Object> candidate(String name, String degree, double cgpa, int experience,
                                                 String role, int match, String status) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("name", name);
        data.put("degree", degree);
        data.put("cgpa", cgpa);
        data.put("experience", experience);
        data.put("role", role);
        data.put("match", match);
        data.put("status", status);
        return data;
    }

    private static Map<String, Object> job(String title, String department, String location, String degree,
                                           double minimumCgpa, int minimumExperience, double minimumMatch,
                                           int openings, String... skills) {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("title", title);
        data.put("department", department);
        data.put("location", location);
        data.put("degree", degree);
        data.put("minimumCgpa", minimumCgpa);
        data.put("minimumExperience", minimumExperience);
        data.put("minimumMatch", minimumMatch);
        data.put("openings", openings);
        data.put("requiredSkills", Arrays.asList(skills));
        return data;
    }

    private static void requireAuth(HttpExchange exchange, Runnable action) {
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 204, "");
            return;
        }
        String authorization = exchange.getRequestHeaders().getFirst("Authorization");
        boolean authenticated = false;
        if (authorization != null && authorization.startsWith("Bearer ")) {
            String token = authorization.substring("Bearer ".length());
            authenticated = DEMO_ACCOUNTS.values().stream()
                .anyMatch(account -> account.get("token").equals(token));
            authenticated = authenticated || "student-token".equals(token)
                || "employer-token".equals(token)
                || "admin-token".equals(token)
                || "synapse-demo-token".equals(token);
        }
        if (authenticated) {
            action.run();
        } else {
            send(exchange, 401, "{\"error\":\"Demo authentication required\"}");
        }
    }

    private static String roleToken(String role) {
        if ("Student".equals(role)) return "student-token";
        if ("Employer".equals(role)) return "employer-token";
        if ("College Admin".equals(role)) return "admin-token";
        return "synapse-demo-token";
    }

    private static void analyze(HttpExchange exchange) {
        Map<String, String> body = parseFormJson(readBody(exchange));
        String name = body.getOrDefault("name", "Candidate");
        String degree = body.getOrDefault("degree", "B.Tech CSE");
        double cgpa = parseDouble(body.get("cgpa"), 0);
        int experience = parseInt(body.get("experience"), 0);
        String resumeText = body.getOrDefault("resumeText", "");
        int jobId = parseInt(body.get("jobId"), 0);

        List<Map<String, Object>> availableJobs = databaseConnected ? repository.jobs() : JOBS;
        Map<String, Object> jobData = availableJobs.isEmpty()
            ? JOBS.get(0)
            : availableJobs.get(Math.max(0, Math.min(jobId, availableJobs.size() - 1)));
        List<String> requiredSkills = new ArrayList<>();
        for (Object skill : (List<?>) jobData.get("requiredSkills")) {
            requiredSkills.add(String.valueOf(skill).toLowerCase(Locale.ROOT));
        }
        Job job = new Job(
            (String) jobData.get("title"),
            (String) jobData.get("degree"),
            (Double) jobData.get("minimumCgpa"),
            (Integer) jobData.get("minimumExperience"),
            requiredSkills,
            (Double) jobData.get("minimumMatch"));
        Candidate candidate = new Candidate(name, degree, cgpa, experience, resumeText);
        BasicResumeAnalyzer analyzer = new BasicResumeAnalyzer();
        List<String> detected = analyzer.extractSkills(resumeText);
        double match = analyzer.calculateMatch(detected, job.getRequiredSkills());
        boolean eligible = new JobEligibilityChecker().checkEligibility(candidate, job, match);
        List<String> missing = new ArrayList<>(job.getRequiredSkills());
        missing.removeAll(detected);
        boolean degreeEligible = candidate.getDegree().equalsIgnoreCase(job.getRequiredDegree());
        boolean cgpaEligible = candidate.getCgpa() >= job.getMinimumCgpa();
        boolean experienceEligible = candidate.getExperience() >= job.getMinimumExperience();
        boolean skillsEligible = match >= job.getMinimumMatch();

        String json = "{"
            + "\"candidate\":\"" + escapeJson(name) + "\""
            + ",\"degree\":\"" + escapeJson(degree) + "\""
            + ",\"cgpa\":" + cgpa
            + ",\"experience\":" + experience
            + ",\"jobId\":" + jobId
            + ",\"jobTitle\":\"" + escapeJson(job.getJobTitle()) + "\""
            + ",\"matchPercentage\":" + round(match)
            + ",\"eligible\":" + eligible
            + ",\"checks\":{\"degree\":" + degreeEligible
                + ",\"cgpa\":" + cgpaEligible
                + ",\"experience\":" + experienceEligible
                + ",\"skills\":" + skillsEligible + "}"
            + ",\"detectedSkills\":" + stringListJson(detected)
            + ",\"missingSkills\":" + stringListJson(missing)
            + "}";
        Map<String, Object> persisted = new LinkedHashMap<>();
        persisted.put("candidate", name);
        persisted.put("degree", degree);
        persisted.put("cgpa", cgpa);
        persisted.put("experience", experience);
        persisted.put("jobId", parseInt(String.valueOf(jobData.getOrDefault("id", jobId + 1)), 1));
        persisted.put("matchPercentage", round(match));
        persisted.put("eligible", eligible);
        persisted.put("detectedSkills", detected);
        persisted.put("missingSkills", missing);
        if (databaseConnected) {
            try { repository.saveAnalysis(persisted); } catch (Exception ignored) {}
        }
        send(exchange, 200, json);
    }

    private static String statsJson() {
        int eligible = 0;
        double matchTotal = 0;
        for (Map<String, Object> candidate : CANDIDATES) {
            matchTotal += (Integer) candidate.get("match");
            if ("Eligible".equals(candidate.get("status"))) eligible++;
        }
        int averageMatch = (int) Math.round(matchTotal / CANDIDATES.size());
        String metrics = "["
            + metric("Total candidates", "12", "+3", "this month")
            + "," + metric("Eligible profiles", String.valueOf(eligible), "+12%", "from last week")
            + "," + metric("Average match", averageMatch + "%", "+8.4%", "vs last month")
            + "," + metric("Open requisitions", "12", "+2", "active roles")
            + "," + metric("Profiles reviewed", "48", "+18%", "this month")
            + "," + metric("Skill gaps found", "31", "-9%", "fewer gaps")
            + "," + metric("Shortlisted", "17", "+5", "this week")
            + "," + metric("Interviews", "9", "+3", "scheduled")
            + "," + metric("Offer conversion", "67%", "+4%", "this quarter")
            + "," + metric("Time to shortlist", "1.8d", "-0.6d", "improvement")
            + "," + metric("Remote candidates", "5", "+2", "available")
            + "," + metric("Hiring coverage", "82%", "+6%", "active")
            + "]";
        int[] alignment = {43, 58, 52, 68, 74, 82, 76, 88};
        return "{\"metrics\":" + metrics + ",\"skillAlignment\":[" + joinInts(alignment) + "]}";
    }

    private static String metric(String label, String value, String delta, String context) {
        return "{\"label\":\"" + escapeJson(label) + "\",\"value\":\"" + escapeJson(value)
            + "\",\"delta\":\"" + escapeJson(delta) + "\",\"context\":\"" + escapeJson(context) + "\"}";
    }

    private static String candidatesJson() {
        List<String> rows = new ArrayList<>();
        for (Map<String, Object> candidate : CANDIDATES) rows.add(mapJson(candidate));
        return "[" + String.join(",", rows) + "]";
    }

    private static String listJson(List<Map<String, Object>> items) {
        List<String> rows = new ArrayList<>();
        for (Map<String, Object> item : items) rows.add(mapJson(item));
        return "[" + String.join(",", rows) + "]";
    }

    private static String jobsJson() {
        List<String> rows = new ArrayList<>();
        for (Map<String, Object> job : JOBS) rows.add(mapJson(job));
        return "[" + String.join(",", rows) + "]";
    }

    private static String mapJson(Map<String, Object> map) {
        List<String> fields = new ArrayList<>();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            Object value = entry.getValue();
            String encoded;
            if (value instanceof String) {
                encoded = "\"" + escapeJson((String) value) + "\"";
            } else if (value instanceof List) {
                encoded = stringListJson((List<?>) value);
            } else {
                encoded = String.valueOf(value);
            }
            fields.add("\"" + escapeJson(entry.getKey()) + "\":" + encoded);
        }
        return "{" + String.join(",", fields) + "}";
    }

    private static String stringListJson(List<?> values) {
        List<String> items = new ArrayList<>();
        for (Object value : values) items.add("\"" + escapeJson(String.valueOf(value)) + "\"");
        return "[" + String.join(",", items) + "]";
    }

    private static String joinInts(int[] values) {
        List<String> items = new ArrayList<>();
        for (int value : values) items.add(String.valueOf(value));
        return String.join(",", items);
    }

    private static void serveStatic(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            send(exchange, 405, "{\"error\":\"Method not allowed\"}");
            return;
        }
        String path = exchange.getRequestURI().getPath();
        if (path.equals("/") || path.isBlank()) path = "/index.html";
        Path file = resolveWebRoot().resolve(path.substring(1)).normalize();
        if (!file.startsWith(resolveWebRoot().normalize())) {
            send(exchange, 404, "{\"error\":\"Not found\"}");
            return;
        }
        if (!Files.isRegularFile(file)) {
            send(exchange, 404, "{\"error\":\"Not found\"}");
            return;
        }
        byte[] bytes = Files.readAllBytes(file);
        String contentType = path.endsWith(".css") ? "text/css"
            : path.endsWith(".js") ? "application/javascript"
            : "text/html";
        exchange.getResponseHeaders().set("Content-Type", contentType + "; charset=utf-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream output = exchange.getResponseBody()) {
            output.write(bytes);
        }
    }

    private static Path resolveWebRoot() {
        Path cwdWeb = Path.of("web").toAbsolutePath().normalize();
        if (Files.isDirectory(cwdWeb)) return cwdWeb;

        Path parentWeb = Path.of("../web").toAbsolutePath().normalize();
        if (Files.isDirectory(parentWeb)) return parentWeb;

        return cwdWeb;
    }

    private static Map<String, String> parseFormJson(String json) {
        Map<String, String> values = new LinkedHashMap<>();
        Pattern pattern = Pattern.compile("\"([^\"]+)\"\\s*:\\s*(?:\"((?:\\\\.|[^\"\\\\])*)\"|([^,}\\s]+))");
        Matcher matcher = pattern.matcher(json);
        while (matcher.find()) {
            String key = matcher.group(1);
            String value = matcher.group(2) != null ? matcher.group(2).replace("\\\"", "\"") : matcher.group(3);
            values.put(key, value);
        }
        return values;
    }

    private static double parseDouble(String value, double fallback) {
        try { return Double.parseDouble(value); } catch (Exception ignored) { return fallback; }
    }

    private static int parseInt(String value, int fallback) {
        try { return Integer.parseInt(value); } catch (Exception ignored) { return fallback; }
    }

    private static double round(double value) {
        return Math.round(value * 100.0) / 100.0;
    }

    private static String readBody(HttpExchange exchange) {
        try {
            return new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            return "{}";
        }
    }

    private static String escapeJson(String value) {
        return value.replace("\\", "\\\\").replace("\"", "\\\"")
            .replace("\n", "\\n").replace("\r", "\\r").replace("\t", "\\t");
    }

    private static void send(HttpExchange exchange, int status, String body) {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        String allowedOrigins = System.getenv().getOrDefault("ALLOWED_ORIGIN", "*");
        String requestOrigin = exchange.getRequestHeaders().getFirst("Origin");
        String allowedOrigin = "*";
        if (!"*".equals(allowedOrigins) && requestOrigin != null) {
            allowedOrigin = "null";
            for (String origin : allowedOrigins.split(",")) {
                if (origin.trim().equalsIgnoreCase(requestOrigin.trim())) {
                    allowedOrigin = requestOrigin;
                    break;
                }
            }
        }
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", allowedOrigin);
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Authorization, Content-Type");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        if ("OPTIONS".equalsIgnoreCase(exchange.getRequestMethod())) {
            status = 204;
            body = "";
        }
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        try {
            exchange.sendResponseHeaders(status, bytes.length);
            try (OutputStream output = exchange.getResponseBody()) {
                output.write(bytes);
            }
        } catch (IOException ignored) {
        }
    }
}
