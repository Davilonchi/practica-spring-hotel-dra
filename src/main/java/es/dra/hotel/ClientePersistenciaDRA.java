package es.dra.hotel;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public final class ClientePersistenciaDRA {
    private ClientePersistenciaDRA() {
    }

    private static Connection conectar() throws SQLException {
        var env = System.getenv();
        String usuario = env.get("DB_USER");
        String contrasena = env.get("DB_PASSWORD");
        if (usuario == null || contrasena == null) {
            throw new IllegalStateException("Define DB_USER y DB_PASSWORD antes de ejecutar.");
        }
        String url = env.getOrDefault("DB_URL", "jdbc:mysql://127.0.0.1:3306/hotelDRA");
        return DriverManager.getConnection(url, usuario, contrasena);
    }

    private static String columna(String campo) {
        if (campo == null) {
            throw new IllegalArgumentException("El campo no puede ser nulo.");
        }
        // Los parámetros JDBC representan valores, no nombres de columnas.
        return switch (campo) {
            case "idCliente", "nombre", "apellidos", "email", "dni", "clave" -> campo;
            default -> throw new IllegalArgumentException("Campo desconocido: " + campo);
        };
    }

    public static int crearCliente(String nombre, String apellidos, String email,
                                   String dni, String clave) {
        String sql = "INSERT INTO clienteDRA (nombre, apellidos, email, dni, clave)"
                   + " VALUES (?, ?, ?, ?, ?)";
        try (Connection con = conectar();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre);
            ps.setString(2, apellidos);
            ps.setString(3, email);
            ps.setString(4, dni);
            ps.setString(5, clave);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new IllegalStateException("MySQL no devolvió el ID generado.");
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo crear el cliente.", e);
        }
    }

    public static String leerCliente(int idCliente, String campo) {
        String sql = "SELECT " + columna(campo) + " FROM clienteDRA WHERE idCliente = ?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString(1) : null;
            }
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo leer el cliente.", e);
        }
    }

    public static boolean actualizarCliente(int idCliente, String campo, String nuevoValor) {
        String nombreColumna = columna(campo);
        int nuevoId = 0;
        if (nombreColumna.equals("idCliente")) {
            nuevoId = Integer.parseInt(nuevoValor);
            if (nuevoId <= 0) {
                throw new IllegalArgumentException("El nuevo ID debe ser positivo.");
            }
        }
        String sql = "UPDATE clienteDRA SET " + nombreColumna + " = ? WHERE idCliente = ?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            if (nombreColumna.equals("idCliente")) {
                ps.setInt(1, nuevoId);
            } else {
                ps.setString(1, nuevoValor);
            }
            ps.setInt(2, idCliente);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo actualizar el cliente.", e);
        }
    }

    public static boolean eliminarCliente(int idCliente) {
        String sql = "DELETE FROM clienteDRA WHERE idCliente = ?";
        try (Connection con = conectar(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("No se pudo eliminar el cliente.", e);
        }
    }
}
