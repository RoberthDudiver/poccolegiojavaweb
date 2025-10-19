package com.colegio.dao;

import com.colegio.model.Estudiante;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EstudianteDao {
    public void crear(Estudiante e) throws SQLException {
        String sql = "INSERT INTO estudiante(nombre, apellido, grado) VALUES(?,?,?)";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, e.getNombre());
            ps.setString(2, e.getApellido());
            ps.setString(3, e.getGrado());
            ps.executeUpdate();
        }
    }

    public List<Estudiante> listar() throws SQLException {
        List<Estudiante> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, apellido, grado FROM estudiante ORDER BY id DESC";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Estudiante e = new Estudiante();
                e.setId(rs.getInt("id"));
                e.setNombre(rs.getString("nombre"));
                e.setApellido(rs.getString("apellido"));
                e.setGrado(rs.getString("grado"));
                lista.add(e);
            }
        }
        return lista;
    }
}
