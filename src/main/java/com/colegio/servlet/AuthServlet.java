package com.colegio.servlet;

import com.colegio.dao.HashUtil;
import com.colegio.dao.UsuarioDao;
import com.colegio.model.Usuario;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;

@WebServlet(name="AuthServlet", urlPatterns={"/login","/logout","/register"})
public class AuthServlet extends HttpServlet {
    private final UsuarioDao usuarioDao = new UsuarioDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/logout".equals(path)) {
            req.getSession().invalidate();
            resp.sendRedirect(req.getContextPath() + "/login.jsp?ok=saliste");
            return;
        }
        // /login o /register: solo mostrar JSP
        req.getRequestDispatcher(path.substring(1) + ".jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/login".equals(path)) {
            String u = req.getParameter("username");
            String p = req.getParameter("password");
            String hash = HashUtil.sha256(p == null ? "" : p);
            try {
                Usuario user = usuarioDao.login(u, hash);
                if (user != null) {
                    req.getSession().setAttribute("user", user);
                    resp.sendRedirect(req.getContextPath() + "/app/estudiantes");
                } else {
                    resp.sendRedirect(req.getContextPath() + "/login.jsp?err=credenciales");
                }
            } catch (Exception e) {
                resp.sendRedirect(req.getContextPath() + "/login.jsp?err=server");
            }
        } else if ("/register".equals(path)) {
            String u = req.getParameter("username");
            String p = req.getParameter("password");
            try {
                if (u == null || u.isBlank() || p == null || p.length() < 4) {
                    resp.sendRedirect(req.getContextPath() + "/register.jsp?err=datos");
                    return;
                }
                if (usuarioDao.usernameExiste(u)) {
                    resp.sendRedirect(req.getContextPath() + "/register.jsp?err=existe");
                    return;
                }
                usuarioDao.crear(u, HashUtil.sha256(p));
                resp.sendRedirect(req.getContextPath() + "/login.jsp?ok=registrado");
            } catch (Exception e) {
                resp.sendRedirect(req.getContextPath() + "/register.jsp?err=server");
            }
        }
    }
}
