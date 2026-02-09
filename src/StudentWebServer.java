import com.sun.net.httpserver.HttpServer;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpExchange;
import java.io.*;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.*;
import java.util.List;
import java.util.stream.Collectors;

/**
 * A simple Web Server using Core Java only.
 * No Spring, no external frameworks.
 */
public class StudentWebServer {
    private static StudentDAO studentDAO = new StudentDAO();

    public static void main(String[] args) throws IOException {
        // Initialize Database table manually (integrated into DBConnection logic or here)
        initializeTable();

        // Start server on port 8080
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);
        
        // Route for the Web Page
        server.createContext("/", new StaticFileHandler());
        
        // Route for API operations
        server.createContext("/api/students", new StudentApiHandler());

        server.setExecutor(null); 
        System.out.println("Server started at http://localhost:8080");
        server.start();
    }

    private static void initializeTable() {
        String sql = "CREATE TABLE IF NOT EXISTS students (" +
                     "id INT PRIMARY KEY, " +
                     "name VARCHAR(100), " +
                     "age INT, " +
                     "course VARCHAR(100))";
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement()) {
            if (conn != null) {
                stmt.execute(sql);
                System.out.println("Database table ready.");
            }
        } catch (SQLException e) {
            System.err.println("Initialization Error: " + e.getMessage());
        }
    }

    // Handler to serve the index.html file
    static class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            File file = new File("src/index.html");
            if (!file.exists()) {
                String response = "404 Not Found";
                exchange.sendResponseHeaders(404, response.length());
                OutputStream os = exchange.getResponseBody();
                os.write(response.getBytes());
                os.close();
                return;
            }

            byte[] response = Files.readAllBytes(Paths.get("src/index.html"));
            exchange.getResponseHeaders().set("Content-Type", "text/html");
            exchange.sendResponseHeaders(200, response.length);
            OutputStream os = exchange.getResponseBody();
            os.write(response);
            os.close();
        }
    }

    // Handler for API requests (GET, POST, DELETE)
    static class StudentApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod();
            OutputStream os = exchange.getResponseBody();
            String response = "";

            try {
                if ("GET".equalsIgnoreCase(method)) {
                    List<Student> students = studentDAO.getAllStudents();
                    response = "[" + students.stream()
                            .map(Student::toJson)
                            .collect(Collectors.joining(",")) + "]";
                    exchange.getResponseHeaders().set("Content-Type", "application/json");
                    exchange.sendResponseHeaders(200, response.length());
                } 
                else if ("POST".equalsIgnoreCase(method)) {
                    // Read request body (manual parsing since no JSON library)
                    InputStreamReader isr = new InputStreamReader(exchange.getRequestBody(), "utf-8");
                    BufferedReader br = new BufferedReader(isr);
                    String body = br.readLine();
                    
                    Student s = parseStudentJson(body);
                    studentDAO.addStudent(s);
                    
                    response = "{\"status\":\"success\"}";
                    exchange.sendResponseHeaders(201, response.length());
                }
                else if ("DELETE".equalsIgnoreCase(method)) {
                    // Extract ID from query string: ?id=123
                    String query = exchange.getRequestURI().getQuery();
                    int id = Integer.parseInt(query.split("=")[1]);
                    
                    studentDAO.deleteStudent(id);
                    response = "{\"status\":\"deleted\"}";
                    exchange.sendResponseHeaders(200, response.length());
                }
            } catch (Exception e) {
                e.printStackTrace();
                response = "{\"error\":\"" + e.getMessage() + "\"}";
                exchange.sendResponseHeaders(500, response.length());
            }

            os.write(response.getBytes());
            os.close();
        }

        // Extremely simple JSON parser for demonstration (No libraries)
        private Student parseStudentJson(String json) {
            // Sample: {"id":1, "name":"John", "age":20, "course":"CS"}
            json = json.replace("{", "").replace("}", "").replace("\"", "");
            String[] parts = json.split(",");
            int id = 0, age = 0;
            String name = "", course = "";

            for (String part : parts) {
                String[] kv = part.split(":");
                String key = kv[0].trim();
                String val = kv[1].trim();
                if (key.equals("id")) id = Integer.parseInt(val);
                else if (key.equals("name")) name = val;
                else if (key.equals("age")) age = Integer.parseInt(val);
                else if (key.equals("course")) course = val;
            }
            return new Student(id, name, age, course);
        }
    }
}
