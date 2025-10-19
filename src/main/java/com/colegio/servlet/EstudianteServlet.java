package com.colegio.servlet;

import com.colegio.dao.EstudianteDao;
import com.colegio.model.Estudiante;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.util.List;

@WebServlet(name="EstudianteServlet", urlPatterns={"/app/estudiantes","/app/estudiantes/crear"})
public class EstudianteServlet extends HttpServlet {
    private final EstudianteDao estudianteDao = new EstudianteDao();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        if ("/app/estudiantes/crear".equals(path)) {
            req.getRequestDispatcher("/WEB-INF/views/estudiante_form.jsp").forward(req, resp);
            return;
        }
        try {
            List<Estudiante> lista = estudianteDao.listar();
            req.setAttribute("lista", lista);
            req.getRequestDispatcher("/WEB-INF/views/estudiantes.jsp").forward(req, resp);
        } catch (Exception e) {
            throw new ServletException(e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String nombre = req.getParameter("nombre");
        String apellido = req.getParameter("apellido");
        String grado = req.getParameter("grado");
        if (nombre == null || nombre.isBlank() || apellido == null || apellido.isBlank() || grado == null || grado.isBlank()) {
            resp.sendRedirect(req.getContextPath() + "/app/estudiantes/crear?err=datos");
            return;
        }
        Estudiante e = new Estudiante();
        e.setNombre(nombre);
        e.setApellido(apellido);
        e.setGrado(grado);
        try {
            estudianteDao.crear(e);
            resp.sendRedirect(req.getContextPath() + "/app/estudiantes?ok=creado");
        } catch (Exception ex) {
            resp.sendRedirect(req.getContextPath() + "/app/estudiantes/crear?err=server");
        }
    }
}
