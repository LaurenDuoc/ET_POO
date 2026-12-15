package dao;

import config.ConexionDB;
import model.Carga;
import model.Envio;
import model.Paquete;
import model.Remitente;
import model.Sobre;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class EnvioDAO {

    private static final String SQL_BASE_SELECT = """
            SELECT e.cod_seguimiento, e.envio_tipo, e.envio_desc, e.envio_destinatario,
                   e.envio_c_destino, e.envio_zona, e.envio_estado,
                   r.rut, r.rem_nom_completo, r.rem_telefono,
                   s.sobre_cant_hojas, s.sobre_servicio,
                   p.paquete_peso, p.paquete_tamano,
                   c.carga_peso, c.carga_cant_bultos
            FROM ENVIO e
            INNER JOIN REMITENTE r ON e.REMITENTE_rut = r.rut
            LEFT JOIN SOBRE s ON e.cod_seguimiento = s.cod_seguimiento
            LEFT JOIN PAQUETE p ON e.cod_seguimiento = p.cod_seguimiento
            LEFT JOIN CARGA c ON e.cod_seguimiento = c.cod_seguimiento
            """;

    public List<Envio> listarTodos() throws SQLException {
        List<Envio> lista = new ArrayList<>();
        String sql = SQL_BASE_SELECT + " ORDER BY e.cod_seguimiento";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                lista.add(mapearEnvio(rs));
            }
        }
        return lista;
    }

    public Envio buscarPorCodigo(String codigoSeguimiento) throws SQLException {
        String sql = SQL_BASE_SELECT + " WHERE e.cod_seguimiento = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoSeguimiento);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapearEnvio(rs);
                }
            }
        }
        return null;
    }

    public boolean insertar(Envio envio) throws SQLException {
        String sqlEnvio = """
                INSERT INTO ENVIO (cod_seguimiento, REMITENTE_rut, envio_tipo, envio_desc,
                                   envio_destinatario, envio_c_destino, envio_zona, envio_estado)
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psEnvio = conn.prepareStatement(sqlEnvio)) {
                psEnvio.setString(1, envio.getCodigoSeguimiento());
                psEnvio.setString(2, envio.getRemitente().getRut());
                psEnvio.setString(3, envio.getTipoEnvio());
                psEnvio.setString(4, envio.getDescripcionContenido());
                psEnvio.setString(5, envio.getDestinatario());
                psEnvio.setString(6, envio.getCiudadDestino());
                psEnvio.setString(7, envio.getZonaDestino());
                psEnvio.setString(8, envio.getEstado());

                if (psEnvio.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            if (!insertarSubtabla(conn, envio)) {
                conn.rollback();
                return false;
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                ConexionDB.cerrarConexion(conn);
            }
        }
    }

    private boolean insertarSubtabla(Connection conn, Envio envio) throws SQLException {
        if (envio instanceof Sobre sobre) {
            String sql = "INSERT INTO SOBRE (cod_seguimiento, sobre_cant_hojas, sobre_servicio) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, sobre.getCodigoSeguimiento());
                ps.setInt(2, sobre.getCantidadHojas());
                ps.setString(3, sobre.getServicio());
                return ps.executeUpdate() > 0;
            }
        } else if (envio instanceof Paquete paquete) {
            String sql = "INSERT INTO PAQUETE (cod_seguimiento, paquete_peso, paquete_tamano) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, paquete.getCodigoSeguimiento());
                ps.setInt(2, paquete.getPesoKg());
                ps.setString(3, paquete.getTamano());
                return ps.executeUpdate() > 0;
            }
        } else if (envio instanceof Carga carga) {
            String sql = "INSERT INTO CARGA (cod_seguimiento, carga_peso, carga_cant_bultos) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, carga.getCodigoSeguimiento());
                ps.setInt(2, carga.getPesoKg());
                ps.setInt(3, carga.getCantidadBultos());
                return ps.executeUpdate() > 0;
            }
        }
        return false;
    }

    public boolean actualizar(Envio envio) throws SQLException {
        String sqlEnvio = """
                UPDATE ENVIO
                SET envio_desc = ?, envio_destinatario = ?, envio_c_destino = ?,
                    envio_zona = ?, envio_estado = ?
                WHERE cod_seguimiento = ?
                """;

        Connection conn = null;
        try {
            conn = ConexionDB.getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement psEnvio = conn.prepareStatement(sqlEnvio)) {
                psEnvio.setString(1, envio.getDescripcionContenido());
                psEnvio.setString(2, envio.getDestinatario());
                psEnvio.setString(3, envio.getCiudadDestino());
                psEnvio.setString(4, envio.getZonaDestino());
                psEnvio.setString(5, envio.getEstado());
                psEnvio.setString(6, envio.getCodigoSeguimiento());

                if (psEnvio.executeUpdate() == 0) {
                    conn.rollback();
                    return false;
                }
            }

            if (!actualizarSubtabla(conn, envio)) {
                conn.rollback();
                return false;
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.setAutoCommit(true);
                ConexionDB.cerrarConexion(conn);
            }
        }
    }

    private boolean actualizarSubtabla(Connection conn, Envio envio) throws SQLException {
        if (envio instanceof Sobre sobre) {
            String sql = "UPDATE SOBRE SET sobre_cant_hojas = ?, sobre_servicio = ? WHERE cod_seguimiento = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, sobre.getCantidadHojas());
                ps.setString(2, sobre.getServicio());
                ps.setString(3, sobre.getCodigoSeguimiento());
                return ps.executeUpdate() > 0;
            }
        } else if (envio instanceof Paquete paquete) {
            String sql = "UPDATE PAQUETE SET paquete_peso = ?, paquete_tamano = ? WHERE cod_seguimiento = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, paquete.getPesoKg());
                ps.setString(2, paquete.getTamano());
                ps.setString(3, paquete.getCodigoSeguimiento());
                return ps.executeUpdate() > 0;
            }
        } else if (envio instanceof Carga carga) {
            String sql = "UPDATE CARGA SET carga_peso = ?, carga_cant_bultos = ? WHERE cod_seguimiento = ?";
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, carga.getPesoKg());
                ps.setInt(2, carga.getCantidadBultos());
                ps.setString(3, carga.getCodigoSeguimiento());
                return ps.executeUpdate() > 0;
            }
        }
        return false;
    }

    public boolean eliminar(String codigoSeguimiento) throws SQLException {
        String sql = "DELETE FROM ENVIO WHERE cod_seguimiento = ?";

        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, codigoSeguimiento);
            return ps.executeUpdate() > 0;
        }
    }

    private Envio mapearEnvio(ResultSet rs) throws SQLException {
        Remitente remitente = new Remitente(
                rs.getString("rut"),
                rs.getString("rem_nom_completo"),
                rs.getString("rem_telefono")
        );

        String codigo = rs.getString("cod_seguimiento");
        String tipo = rs.getString("envio_tipo");
        String desc = rs.getString("envio_desc");
        String destinatario = rs.getString("envio_destinatario");
        String ciudad = rs.getString("envio_c_destino");
        String zona = rs.getString("envio_zona");
        String estado = rs.getString("envio_estado");

        return switch (tipo) {
            case "Sobre" -> new Sobre(
                    codigo, desc, destinatario, ciudad, zona, estado, remitente,
                    rs.getInt("sobre_cant_hojas"),
                    rs.getString("sobre_servicio")
            );
            case "Paquete" -> new Paquete(
                    codigo, desc, destinatario, ciudad, zona, estado, remitente,
                    rs.getInt("paquete_peso"),
                    rs.getString("paquete_tamano")
            );
            case "Carga" -> new Carga(
                    codigo, desc, destinatario, ciudad, zona, estado, remitente,
                    rs.getInt("carga_peso"),
                    rs.getInt("carga_cant_bultos")
            );
            default -> throw new SQLException("Tipo de envío desconocido en base de datos: " + tipo);
        };
    }
}