package dao;

import config.ConexionDB;
import model.Remitente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class RemitenteDAO {

    public List<Remitente> listarTodos() throws SQLException {
        List<Remitente> lista = new ArrayList<>();
        String sql = "SELECT rut, rem_nom_completo, rem_telefono FROM REMITENTE ORDER BY rem_nom_completo";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearRemitente(rs));
            }
        }
        return lista;
    }

    public Remitente buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, rem_nom_completo, rem_telefono FROM REMITENTE WHERE rut = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearRemitente(rs);
                }
            }
        }
        return null;
    }

    public boolean insertar(Remitente remitente) throws SQLException {
        String sql = "INSERT INTO REMITENTE (rut, rem_nom_completo, rem_telefono) VALUES (?, ?, ?)";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, remitente.getRut());
            ps.setString(2, remitente.getNombreCompleto());
            ps.setString(3, remitente.getTelefono());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizar(Remitente remitente) throws SQLException {
        String sql = "UPDATE REMITENTE SET rem_nom_completo = ?, rem_telefono = ? WHERE rut = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, remitente.getNombreCompleto());
            ps.setString(2, remitente.getTelefono());
            ps.setString(3, remitente.getRut());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean eliminar(String rut) throws SQLException {
        String sql = "DELETE FROM REMITENTE WHERE rut = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, rut);
            return ps.executeUpdate() > 0;
        }
    }

    private Remitente mapearRemitente(ResultSet rs) throws SQLException {
        return new Remitente(
                rs.getString("rut"),
                rs.getString("rem_nom_completo"),
                rs.getString("rem_telefono")
        );
    }
}