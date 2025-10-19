package com.colegio.dao;

import com.colegio.model.Usuario;
import java.sql.*;

public class UsuarioDao {
    public boolean usernameExiste(String username) throws SQLException {
        String sql = "SELECT 1 FROM usuario WHERE username=?";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void crear(String username, String passwordHash) throws SQLException {
        String sql = "INSERT INTO usuario(username, password_hash) VALUES(?,?)";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ps.executeUpdate();
        }
    }

    public Usuario login(String username, String passwordHash) throws SQLException {
        String sql = "SELECT id, username, password_hash FROM usuario WHERE username=? AND password_hash=?";
        try (Connection c = Db.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario u = new Usuario();
                    u.setId(rs.getInt("id"));
                    u.setUsername(rs.getString("username"));
                    u.setPasswordHash(rs.getString("password_hash"));
                    return u;
                }
            }
        }
        return null;
    }
}
