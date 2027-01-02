package in.javahome;

import java.io.IOException;
import java.security.SecureRandom;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet("/auth")
public class AuthServlet extends HttpServlet {
    private static final int ITERATIONS = 120000;
    private static final int KEY_LENGTH = 256;
    private static final SecureRandom RANDOM = new SecureRandom();

    private Connection connection() throws SQLException {
        String url = System.getenv("DB_URL");
        String user = System.getenv("DB_USER");
        String password = System.getenv("DB_PASSWORD");
        if (url == null || user == null || password == null) {
            throw new SQLException("Database configuration is missing. Set DB_URL, DB_USER and DB_PASSWORD.");
        }
        return DriverManager.getConnection(url, user, password);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String action = request.getParameter("action");
        if ("logout".equals(action)) {
            HttpSession session = request.getSession(false);
            if (session != null) session.invalidate();
            response.sendRedirect(request.getContextPath() + "/auth.jsp?message=loggedout");
            return;
        }
        try {
            if ("register".equals(action)) register(request, response);
            else if ("login".equals(action)) login(request, response);
            else response.sendError(HttpServletResponse.SC_BAD_REQUEST);
        } catch (SQLException ex) {
            getServletContext().log("Authentication database operation failed", ex);
            request.setAttribute("error", "Account service is temporarily unavailable. Please try again.");
            request.getRequestDispatcher("/auth.jsp").forward(request, response);
        }
    }

    private void register(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String name = trim(request.getParameter("name"));
        String email = trim(request.getParameter("email")).toLowerCase();
        String password = request.getParameter("password");
        if (name.isEmpty() || name.length() > 100 || !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
                || password == null || password.length() < 8 || password.length() > 128) {
            request.setAttribute("error", "Enter a valid name and email. Password must be 8–128 characters.");
            request.getRequestDispatcher("/auth.jsp").forward(request, response);
            return;
        }
        try (Connection c = connection();
             PreparedStatement ps = c.prepareStatement(
                     "INSERT INTO customers (name, email, password_hash) VALUES (?, ?, ?)")) {
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, hashPassword(password));
            ps.executeUpdate();
            HttpSession previous = request.getSession(false);
            if (previous != null) previous.invalidate();
            HttpSession session = request.getSession(true);
            session.setAttribute("customerName", name);
            session.setAttribute("customerEmail", email);
            session.setMaxInactiveInterval(30 * 60);
            response.sendRedirect(request.getContextPath() + "/index.jsp?welcome=1");
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                request.setAttribute("error", "An account with this email already exists. Please log in.");
                request.getRequestDispatcher("/auth.jsp").forward(request, response);
            } else throw ex;
        }
    }

    private void login(HttpServletRequest request, HttpServletResponse response)
            throws SQLException, ServletException, IOException {
        String email = trim(request.getParameter("email")).toLowerCase();
        String password = request.getParameter("password");
        if (email.isEmpty() || password == null || password.length() > 128) {
            request.setAttribute("error", "Enter your email and password.");
            request.getRequestDispatcher("/auth.jsp").forward(request, response);
            return;
        }
        try (Connection c = connection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT name, password_hash FROM customers WHERE email = ?")) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && verifyPassword(password, rs.getString("password_hash"))) {
                    HttpSession old = request.getSession(false);
                    if (old != null) old.invalidate();
                    HttpSession session = request.getSession(true);
                    session.setAttribute("customerName", rs.getString("name"));
                    session.setAttribute("customerEmail", email);
                    session.setMaxInactiveInterval(30 * 60);
                    response.sendRedirect(request.getContextPath() + "/index.jsp?welcome=1");
                    return;
                }
            }
        }
        request.setAttribute("error", "Email or password is incorrect.");
        request.getRequestDispatcher("/auth.jsp").forward(request, response);
    }

    private String trim(String value) { return value == null ? "" : value.trim(); }

    private String hashPassword(String password) {
        byte[] salt = new byte[16];
        RANDOM.nextBytes(salt);
        byte[] derived = derive(password.toCharArray(), salt, ITERATIONS);
        return ITERATIONS + ":" + Base64.getEncoder().encodeToString(salt) + ":"
                + Base64.getEncoder().encodeToString(derived);
    }

    private boolean verifyPassword(String password, String stored) {
        try {
            String[] parts = stored.split(":");
            int iterations = Integer.parseInt(parts[0]);
            byte[] salt = Base64.getDecoder().decode(parts[1]);
            byte[] expected = Base64.getDecoder().decode(parts[2]);
            byte[] actual = derive(password.toCharArray(), salt, iterations);
            if (actual.length != expected.length) return false;
            int diff = 0;
            for (int i = 0; i < actual.length; i++) diff |= actual[i] ^ expected[i];
            return diff == 0;
        } catch (RuntimeException ex) { return false; }
    }

    private byte[] derive(char[] password, byte[] salt, int iterations) {
        PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, KEY_LENGTH);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (Exception ex) {
            throw new IllegalStateException("Password hashing is unavailable", ex);
        } finally { spec.clearPassword(); }
    }
}