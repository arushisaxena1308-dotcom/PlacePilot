package placement;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import placement.ApplicationDao.ApplyResult;
import placement.Models.Company;
import placement.Models.Student;

/** Web server + routing. Uses only the JDK (com.sun.net.httpserver), no Tomcat needed. */
public final class Main {
    private static final Map<String, String> SESSIONS = new ConcurrentHashMap<>();
    private static final Set<String> POST_ONLY = Set.of(
            "/students/save", "/students/delete", "/companies/save", "/companies/delete",
            "/applications/apply", "/applications/status", "/applications/delete",
            "/interviews/add", "/interviews/delete");

    private Main() {}

    public static void main(String[] args) {
        int port = args.length > 0 ? Integer.parseInt(args[0]) : 8080;
        try {
            Db.init();
            if (UserDao.ensureAdmin()) {
                System.out.println("Created first admin account -> username: admin  password: admin123");
            }
            start(port);
            System.out.println("Placement Tracker running at http://localhost:" + port);
        } catch (IOException e) {
            System.err.println("Could not start: " + e.getMessage()
                    + "\nMake sure db.properties exists (copy db.properties.example) and the port is free.");
            System.exit(1);
        } catch (SQLException e) {
            System.err.println("Could not connect to MySQL: " + e.getMessage()
                    + "\nCheck db.properties, that MySQL is running, that you ran database/schema.sql,"
                    + "\nand that the MySQL Connector/J jar is inside the lib folder.");
            System.exit(1);
        }
    }

    /** Starts the HTTP server (kept separate from DB setup so it is easy to test). */
    static HttpServer start(int port) throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress("127.0.0.1", port), 0);
        server.createContext("/", Main::handle);
        server.setExecutor(Executors.newFixedThreadPool(8));
        server.start();
        return server;
    }

    // ---------- routing ----------

    private static void handle(HttpExchange ex) throws IOException {
        try {
            String path = ex.getRequestURI().getPath();
            boolean post = "POST".equals(ex.getRequestMethod());
            if (path.equals("/favicon.ico")) {
                ex.sendResponseHeaders(404, -1);
                ex.close();
                return;
            }
            Map<String, String> p = params(ex);
            if (path.equals("/login")) {
                login(ex, post, p);
                return;
            }
            if (!isLoggedIn(ex)) {
                redirect(ex, "/login");
                return;
            }
            if (POST_ONLY.contains(path) && !post) {
                send(ex, 405, "<h1>405 - use the form buttons</h1>");
                return;
            }
            switch (path) {
                case "/" -> dashboard(ex, p);
                case "/logout" -> logout(ex);
                case "/students" -> students(ex, p);
                case "/students/form" -> studentForm(ex, p);
                case "/students/save" -> studentSave(ex, p);
                case "/students/delete" -> { StudentDao.delete(toInt(p.get("id"), 0)); redirect(ex, flash("/students", "msg", "Student deleted")); }
                case "/companies" -> companies(ex, p);
                case "/companies/form" -> companyForm(ex, p);
                case "/companies/save" -> companySave(ex, p);
                case "/companies/delete" -> { CompanyDao.delete(toInt(p.get("id"), 0)); redirect(ex, flash("/companies", "msg", "Company deleted")); }
                case "/applications" -> applications(ex, p);
                case "/applications/apply" -> applicationApply(ex, p);
                case "/applications/status" -> applicationStatus(ex, p);
                case "/applications/delete" -> { ApplicationDao.delete(toInt(p.get("id"), 0)); redirect(ex, flash("/applications", "msg", "Application deleted")); }
                case "/interviews" -> interviews(ex, p);
                case "/interviews/add" -> interviewAdd(ex, p);
                case "/interviews/delete" -> { InterviewDao.delete(toInt(p.get("id"), 0)); redirect(ex, flash("/interviews", "msg", "Interview deleted")); }
                case "/reports" -> reports(ex, p);
                default -> send(ex, 404, "<h1>404 - page not found</h1><a href=\"/\">Home</a>");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            send(ex, 500, "<h1>Database error</h1><p>Check the console window for details.</p><a href=\"/\">Home</a>");
        } catch (RuntimeException e) {
            e.printStackTrace();
            send(ex, 500, "<h1>Something went wrong</h1><p>Check the console window for details.</p><a href=\"/\">Home</a>");
        }
    }

    // ---------- login / session ----------

    private static void login(HttpExchange ex, boolean post, Map<String, String> p) throws IOException, SQLException {
        if (!post) {
            send(ex, 200, Pages.loginPage(""));
            return;
        }
        if (UserDao.check(val(p, "username"), p.getOrDefault("password", ""))) {
            String token = UUID.randomUUID().toString();
            SESSIONS.put(token, val(p, "username"));
            ex.getResponseHeaders().add("Set-Cookie", "sid=" + token + "; Path=/; HttpOnly; SameSite=Lax");
            redirect(ex, "/");
        } else {
            send(ex, 200, Pages.loginPage("Wrong username or password."));
        }
    }

    private static void logout(HttpExchange ex) throws IOException {
        String sid = sessionId(ex);
        if (sid != null) {
            SESSIONS.remove(sid);
        }
        ex.getResponseHeaders().add("Set-Cookie", "sid=; Path=/; Max-Age=0");
        redirect(ex, "/login");
    }

    private static boolean isLoggedIn(HttpExchange ex) {
        String sid = sessionId(ex);
        return sid != null && SESSIONS.containsKey(sid);
    }

    private static String sessionId(HttpExchange ex) {
        List<String> cookies = ex.getRequestHeaders().get("Cookie");
        if (cookies == null) {
            return null;
        }
        for (String line : cookies) {
            for (String part : line.split(";")) {
                String t = part.trim();
                if (t.startsWith("sid=")) {
                    return t.substring(4);
                }
            }
        }
        return null;
    }

    // ---------- pages ----------

    private static void dashboard(HttpExchange ex, Map<String, String> p) throws IOException, SQLException {
        page(ex, p, "Dashboard", "dash", Pages.dashboardBody(ReportDao.summary()));
    }

    private static void students(HttpExchange ex, Map<String, String> p) throws IOException, SQLException {
        String q = val(p, "q");
        String branch = val(p, "branch");
        page(ex, p, "Students", "students",
                Pages.studentsBody(StudentDao.search(q, branch), StudentDao.branches(), q, branch));
    }

    private static void studentForm(HttpExchange ex, Map<String, String> p) throws IOException, SQLException {
        int id = toInt(p.get("id"), 0);
        Student s = id > 0 ? StudentDao.find(id) : null;
        if (id > 0 && s == null) {
            redirect(ex, flash("/students", "err", "Student not found"));
            return;
        }
        page(ex, p, id > 0 ? "Edit student" : "Add student", "students", Pages.studentForm(s));
    }

    private static void studentSave(HttpExchange ex, Map<String, String> p) throws IOException, SQLException {
        int id = toInt(p.get("id"), 0);
        String back = id > 0 ? "/students/form?id=" + id : "/students/form";
        String name = val(p, "name");
        String email = val(p, "email");
        String branch = val(p, "branch").toUpperCase();
        double cgpa;
        int year;
        try {
            cgpa = Double.parseDouble(val(p, "cgpa"));
            year = Integer.parseInt(val(p, "study_year"));
        } catch (NumberFormatException e) {
            redirect(ex, flash(back, "err", "CGPA and year must be numbers"));
            return;
        }
        if (name.isEmpty() || !email.contains("@") || branch.isEmpty()
                || cgpa < 0 || cgpa > 10 || year < 1 || year > 4) {
            redirect(ex, flash(back, "err", "Please fill every field correctly (CGPA 0-10, year 1-4)"));
            return;
        }
        Student s = new Student(id, name, email, branch, cgpa, year);
        try {
            if (id > 0) {
                StudentDao.update(s);
            } else {
                StudentDao.add(s);
            }
        } catch (SQLException e) {
            if (Db.isConstraintViolation(e)) {
                redirect(ex, flash(back, "err", "A student with this email already exists"));
                return;
            }
            throw e;
        }
        redirect(ex, flash("/students", "msg", id > 0 ? "Student updated" : "Student added"));
    }

    private static void companies(HttpExchange ex, Map<String, String> p) throws IOException, SQLException {
        page(ex, p, "Companies", "companies", Pages.companiesBody(CompanyDao.all()));
    }

    private static void companyForm(HttpExchange ex, Map<String, String> p) throws IOException, SQLException {
        int id = toInt(p.get("id"), 0);
        Company c = id > 0 ? CompanyDao.find(id) : null;
        if (id > 0 && c == null) {
            redirect(ex, flash("/companies", "err", "Company not found"));
            return;
        }
        page(ex, p, id > 0 ? "Edit company" : "Add company", "companies", Pages.companyForm(c));
    }

    private static void companySave(HttpExchange ex, Map<String, String> p) throws IOException, SQLException {
        int id = toInt(p.get("id"), 0);
        String back = id > 0 ? "/companies/form?id=" + id : "/companies/form";
        String name = val(p, "name");
        String role = val(p, "role");
        double pkg;
        double minCgpa;
        try {
            pkg = Double.parseDouble(val(p, "package_lpa"));
            minCgpa = Double.parseDouble(val(p, "min_cgpa"));
        } catch (NumberFormatException e) {
            redirect(ex, flash(back, "err", "Package and minimum CGPA must be numbers"));
            return;
        }
        if (name.isEmpty() || role.isEmpty() || pkg < 0 || minCgpa < 0 || minCgpa > 10) {
            redirect(ex, flash(back, "err", "Please fill every field correctly (min CGPA 0-10)"));
            return;
        }
        Company c = new Company(id, name, role, pkg, minCgpa);
        try {
            if (id > 0) {
                CompanyDao.update(c);
            } else {
                CompanyDao.add(c);
            }
        } catch (SQLException e) {
            if (Db.isConstraintViolation(e)) {
                redirect(ex, flash(back, "err", "A company with this name already exists"));
                return;
            }
            throw e;
        }
        redirect(ex, flash("/companies", "msg", id > 0 ? "Company updated" : "Company added"));
    }

    private static void applications(HttpExchange ex, Map<String, String> p) throws IOException, SQLException {
        String status = val(p, "status");
        int companyId = toInt(p.get("company"), 0);
        page(ex, p, "Applications", "applications", Pages.applicationsBody(
                ApplicationDao.list(status, companyId), StudentDao.all(), CompanyDao.all(), status, companyId));
    }

    private static void applicationApply(HttpExchange ex, Map<String, String> p) throws IOException, SQLException {
        ApplyResult r = ApplicationDao.apply(toInt(p.get("student_id"), 0), toInt(p.get("company_id"), 0));
        switch (r) {
            case OK -> redirect(ex, flash("/applications", "msg", "Application recorded"));
            case DUPLICATE -> redirect(ex, flash("/applications", "err", "This student has already applied to that company"));
            default -> redirect(ex, flash("/applications", "err", "Not eligible: student's CGPA is below the company's minimum"));
        }
    }

    private static void applicationStatus(HttpExchange ex, Map<String, String> p) throws IOException, SQLException {
        boolean ok = ApplicationDao.updateStatus(toInt(p.get("id"), 0), val(p, "status"));
        redirect(ex, ok ? flash("/applications", "msg", "Status updated") : flash("/applications", "err", "Invalid status"));
    }

    private static void interviews(HttpExchange ex, Map<String, String> p) throws IOException, SQLException {
        page(ex, p, "Interviews", "interviews",
                Pages.interviewsBody(InterviewDao.list(), ApplicationDao.list("", 0)));
    }

    private static void interviewAdd(HttpExchange ex, Map<String, String> p) throws IOException, SQLException {
        LocalDate date;
        try {
            date = LocalDate.parse(val(p, "interview_date"));
        } catch (DateTimeParseException e) {
            redirect(ex, flash("/interviews", "err", "Please pick a valid date"));
            return;
        }
        int applicationId = toInt(p.get("application_id"), 0);
        String round = val(p, "round");
        if (applicationId == 0 || round.isEmpty()) {
            redirect(ex, flash("/interviews", "err", "Choose an application and a round"));
            return;
        }
        InterviewDao.add(applicationId, round, date, val(p, "remarks"));
        redirect(ex, flash("/interviews", "msg", "Interview scheduled"));
    }

    private static void reports(HttpExchange ex, Map<String, String> p) throws IOException, SQLException {
        page(ex, p, "Reports", "reports", Pages.reportsBody(ReportDao.summary(), ReportDao.companyStats(),
                ReportDao.branchStats(), ReportDao.placements(), ReportDao.notApplied()));
    }

    // ---------- small helpers ----------

    private static void page(HttpExchange ex, Map<String, String> p, String title, String active, String body)
            throws IOException {
        send(ex, 200, Pages.layout(title, active, p.get("msg"), p.get("err"), body));
    }

    private static Map<String, String> params(HttpExchange ex) throws IOException {
        Map<String, String> m = new HashMap<>();
        parse(ex.getRequestURI().getRawQuery(), m);
        if ("POST".equals(ex.getRequestMethod())) {
            parse(new String(ex.getRequestBody().readNBytes(65536), StandardCharsets.UTF_8), m);
        }
        return m;
    }

    private static void parse(String raw, Map<String, String> m) {
        if (raw == null || raw.isEmpty()) {
            return;
        }
        for (String pair : raw.split("&")) {
            int i = pair.indexOf('=');
            String key = URLDecoder.decode(i < 0 ? pair : pair.substring(0, i), StandardCharsets.UTF_8);
            String value = i < 0 ? "" : URLDecoder.decode(pair.substring(i + 1), StandardCharsets.UTF_8);
            m.put(key, value);
        }
    }

    private static String val(Map<String, String> p, String key) {
        String v = p.get(key);
        return v == null ? "" : v.trim();
    }

    private static int toInt(String s, int fallback) {
        try {
            return s == null ? fallback : Integer.parseInt(s.trim());
        } catch (NumberFormatException e) {
            return fallback;
        }
    }

    private static String flash(String path, String key, String text) {
        return path + (path.contains("?") ? "&" : "?") + key + "=" + URLEncoder.encode(text, StandardCharsets.UTF_8);
    }

    private static void send(HttpExchange ex, int code, String html) throws IOException {
        byte[] bytes = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        ex.sendResponseHeaders(code, bytes.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(bytes);
        }
    }

    private static void redirect(HttpExchange ex, String to) throws IOException {
        ex.getResponseHeaders().set("Location", to);
        ex.sendResponseHeaders(302, -1);
        ex.close();
    }
}
