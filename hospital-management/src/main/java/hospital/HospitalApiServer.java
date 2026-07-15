package hospital;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class HospitalApiServer {
    private static final int PORT = 8080;
    private HospitalManagementSystem system = new HospitalManagementSystem();

    public static void main(String[] args) throws IOException {
        new HospitalApiServer().start();
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/", new StaticFileHandler());
        server.createContext("/api/patients", new PatientsHandler());
        server.createContext("/api/doctors", new DoctorsHandler());
        server.createContext("/api/appointments", new AppointmentsHandler());
        server.createContext("/api/bills", new BillsHandler());
        server.createContext("/api/register", new RegisterHandler());
        server.createContext("/api/createAppointment", new CreateAppointmentHandler());
        server.createContext("/api/createBill", new CreateBillHandler());
        server.setExecutor(null);
        server.start();
        System.out.println("服务器已启动: http://localhost:" + PORT + "/static/hospital.html");
    }

    private class StaticFileHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/static/hospital.html";
            }
            Path filePath = java.nio.file.Paths.get("src/main/resources" + path);
            if (Files.exists(filePath)) {
                byte[] bytes = Files.readAllBytes(filePath);
                exchange.getResponseHeaders().add("Content-Type", getContentType(path));
                exchange.sendResponseHeaders(200, bytes.length);
                try (OutputStream os = exchange.getResponseBody()) {
                    os.write(bytes);
                }
                return;
            }
            exchange.sendResponseHeaders(404, -1);
        }

        private String getContentType(String path) {
            if (path.endsWith(".html")) return "text/html; charset=UTF-8";
            if (path.endsWith(".js")) return "application/javascript";
            if (path.endsWith(".css")) return "text/css";
            return "application/octet-stream";
        }
    }

    private String toJson(Object value) {
        if (value instanceof String) {
            return "\"" + value.toString().replace("\"", "\\\"") + "\"";
        }
        if (value instanceof List) {
            List<?> list = (List<?>) value;
            return "[" + list.stream().map(this::toJson).collect(Collectors.joining(",")) + "]";
        }
        if (value instanceof Patient) {
            Patient p = (Patient) value;
            return String.format("{\"id\":%d,\"name\":\"%s\",\"age\":%d,\"gender\":\"%s\",\"contact\":\"%s\",\"diagnosis\":\"%s\"}",
                    p.getId(), p.getName(), p.getAge(), p.getGender(), p.getContact(), p.getDiagnosis());
        }
        if (value instanceof Doctor) {
            Doctor d = (Doctor) value;
            return String.format("{\"id\":%d,\"name\":\"%s\",\"department\":\"%s\",\"phone\":\"%s\"}",
                    d.getId(), d.getName(), d.getDepartment(), d.getPhone());
        }
        if (value instanceof Appointment) {
            Appointment a = (Appointment) value;
            return String.format("{\"id\":%d,\"patientId\":%d,\"patientName\":\"%s\",\"doctorId\":%d,\"doctorName\":\"%s\",\"department\":\"%s\",\"date\":\"%s\",\"time\":\"%s\",\"status\":\"%s\"}",
                    a.getId(), a.getPatient().getId(), a.getPatient().getName(), a.getDoctor().getId(), a.getDoctor().getName(), a.getDoctor().getDepartment(), a.getDate(), a.getTime(), a.getStatus());
        }
        if (value instanceof Bill) {
            Bill b = (Bill) value;
            return String.format("{\"id\":%d,\"patientId\":%d,\"patientName\":\"%s\",\"amount\":%.2f,\"paid\":%s}",
                    b.getId(), b.getPatient().getId(), b.getPatient().getName(), b.getAmount(), b.isPaid());
        }
        return "null";
    }

    private void writeJson(HttpExchange exchange, String json) throws IOException {
        byte[] bytes = json.getBytes("UTF-8");
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private Map<String, String> parseQuery(String query) {
        Map<String, String> params = new java.util.HashMap<String, String>();
        if (query == null || query.isEmpty()) {
            return params;
        }
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] parts = pair.split("=", 2);
            try {
                String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
                String value = parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
                params.put(key, value);
            } catch (Exception e) {
                params.put(parts[0], parts.length > 1 ? parts[1] : "");
            }
        }
        return params;
    }

    class PatientsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            writeJson(exchange, toJson(system.getPatients()));
        }
    }

    class DoctorsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            writeJson(exchange, toJson(system.getDoctors()));
        }
    }

    class AppointmentsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            writeJson(exchange, toJson(system.getAppointments()));
        }
    }

    class BillsHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            writeJson(exchange, toJson(system.getBills()));
        }
    }

    class RegisterHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Map<String, String> params = parseQuery(exchange.getRequestURI().getRawQuery());
            String name = params.getOrDefault("name", "");
            int age = Integer.parseInt(params.getOrDefault("age", "0"));
            String gender = params.getOrDefault("gender", "");
            String contact = params.getOrDefault("contact", "");
            Patient patient = system.registerPatient(name, age, gender, contact);
            writeJson(exchange, toJson(patient));
        }
    }

    class CreateAppointmentHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Map<String, String> params = parseQuery(exchange.getRequestURI().getRawQuery());
            int patientId = Integer.parseInt(params.getOrDefault("patientId", "0"));
            int doctorId = Integer.parseInt(params.getOrDefault("doctorId", "0"));
            String date = params.getOrDefault("date", "");
            String time = params.getOrDefault("time", "");
            Appointment appointment = system.createAppointment(patientId, doctorId, date, time);
            writeJson(exchange, toJson(appointment));
        }
    }

    class CreateBillHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            Map<String, String> params = parseQuery(exchange.getRequestURI().getRawQuery());
            int patientId = Integer.parseInt(params.getOrDefault("patientId", "0"));
            double amount = Double.parseDouble(params.getOrDefault("amount", "0"));
            Bill bill = system.createBill(patientId, amount);
            writeJson(exchange, toJson(bill));
        }
    }
}
