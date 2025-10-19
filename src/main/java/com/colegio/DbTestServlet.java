package com.colegio;

import com.colegio.dao.Config;  // <-- importante
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

@WebServlet(name = "DbTestServlet", urlPatterns = {"/db-test"})
public class DbTestServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/html;charset=UTF-8");

        String url = Config.get("APP_DB_URL", "jdbc:mysql://127.0.0.1:3306/aplicacion_web_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
        String user = Config.get("APP_DB_USER", "ricardo");
        String pass = Config.get("APP_DB_PASS", "SoBriN01");

        try (PrintWriter out = resp.getWriter()) {
            out.println("<!doctype html><html><head><title>DB Test</title></head><body>");
            try (Connection con = DriverManager.getConnection(url, user, pass);
                 Statement st = con.createStatement();
                 ResultSet rs = st.executeQuery("SELECT NOW() as now")) {
                rs.next();
                out.println("<h2>Conexión a MySQL OK ✅</h2>");
                out.println("<p>NOW(): " + rs.getString("now") + "</p>");
            } catch (Exception e) {
                out.println("<h2>Fallo conexión a MySQL ❌</h2>");
                out.println("<pre>" + e.getMessage() + "</pre>");
            }
            out.println("</body></html>");
        }
    }
}
