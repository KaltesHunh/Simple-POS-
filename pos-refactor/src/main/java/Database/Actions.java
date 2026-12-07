package Database;

import Model.DetallesFactura;
import Model.Factura;
import Model.Producto;
import Model.Usuario;

import java.sql.*;
import java.sql.Date;
import java.util.*;

public class Actions {
    Connection connection;

    public Actions() {
        this.connection = Connection.getInstance();
    }

    // ==================== TRANSACCIONES ====================

    public void iniciarTransaccion() throws SQLException {
        connection.getConnection().setAutoCommit(false);
    }

    public void confirmarTransaccion() throws SQLException {
        java.sql.Connection conn = connection.getConnection();
        conn.commit();
        conn.setAutoCommit(true);
    }

    public void revertirTransaccion() {
        try {
            java.sql.Connection conn = connection.getConnection();
            if (conn != null && !conn.isClosed()) {
                conn.rollback();
                conn.setAutoCommit(true);
            }
        } catch (SQLException ignored) {
        }
    }

    // ==================== CREATE ====================

    public void crearUsuario(String usuario, String contrasenia, boolean administrador) throws SQLException {
        try (PreparedStatement stmt = connection.Query(
                "INSERT INTO usuario (usuario, contrasenia, administrador) VALUES (?, ?, ?)",
                usuario, contrasenia, administrador)) {
            stmt.executeUpdate();
        }
    }

    public void crearProducto(String producto, String plataforma, String desarrollador, int stock, double precio) throws SQLException {
        try (PreparedStatement stmt = connection.Query(
                "INSERT INTO producto (producto, plataforma, desarrollador, stock, precio, activo) VALUES (?, ?, ?, ?, ?, TRUE)",
                producto, plataforma, desarrollador, stock, precio)) {
            stmt.executeUpdate();
        }
    }

    public int crearFactura(Date fecha, int idUsuario, double montoTotal) throws SQLException {
        String sql = "INSERT INTO factura (fecha, id_usuario, monto_total) VALUES (?, ?, ?)";
        try (PreparedStatement stmt = connection.getConnection().prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setDate(1, fecha);
            stmt.setInt(2, idUsuario);
            stmt.setDouble(3, montoTotal);
            stmt.executeUpdate();
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                return rs.next() ? rs.getInt(1) : -1;
            }
        }
    }

    public void crearDetalleFactura(int idProducto, int cantidad, double precioUnitario, int idFactura) throws SQLException {
        try (PreparedStatement stmt = connection.Query(
                "INSERT INTO detalles_factura (id_producto, cantidad, precio_unitario, id_factura) VALUES (?, ?, ?, ?)",
                idProducto, cantidad, precioUnitario, idFactura)) {
            stmt.executeUpdate();
        }
    }

    // ==================== READ ====================

    public Usuario buscarUsuarioLogin(String nombreUsuario, String contrasenia) throws SQLException {
        try (PreparedStatement stmt = connection.Query(
                "SELECT id_usuario, usuario, contrasenia, administrador FROM usuario WHERE usuario = ? AND contrasenia = ?",
                nombreUsuario, contrasenia);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return new Usuario(
                        rs.getInt("id_usuario"),
                        rs.getNString("usuario"),
                        rs.getString("contrasenia"),
                        rs.getBoolean("administrador")
                );
            }
            return null;
        }
    }

    public List<Usuario> leerUsuarios() throws SQLException {
        List<Usuario> lista = new ArrayList<>();
        try (PreparedStatement stmt = connection.Query("SELECT id_usuario, usuario, contrasenia, administrador FROM usuario");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Usuario(
                        rs.getInt("id_usuario"),
                        rs.getString("usuario"),
                        rs.getString("contrasenia"),
                        rs.getBoolean("administrador")
                ));
            }
        }
        return lista;
    }

    public List<Producto> leerProductos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        try (PreparedStatement stmt = connection.Query("SELECT * FROM producto WHERE activo = TRUE");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
        }
        return lista;
    }

    public List<Producto> leerTodosLosProductos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        try (PreparedStatement stmt = connection.Query("SELECT * FROM producto");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(mapearProducto(rs));
            }
        }
        return lista;
    }

    public int obtenerStockBloqueado(int idProducto) throws SQLException {
        try (PreparedStatement stmt = connection.Query(
                "SELECT stock FROM producto WHERE id_producto = ? AND activo = TRUE FOR UPDATE",
                idProducto);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("stock");
            }
            return -1;
        }
    }

    private Producto mapearProducto(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getInt("id_producto"),
                rs.getString("producto"),
                rs.getString("plataforma"),
                rs.getString("desarrollador"),
                rs.getInt("stock"),
                rs.getDouble("precio")
        );
    }

    public List<Factura> leerFacturas() throws SQLException {
        List<Factura> lista = new ArrayList<>();
        try (PreparedStatement stmt = connection.Query("SELECT * FROM factura");
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new Factura(
                        rs.getInt("id_factura"),
                        String.valueOf(rs.getDate("fecha")),
                        rs.getInt("id_usuario"),
                        rs.getDouble("monto_total")
                ));
            }
        }
        return lista;
    }

    public List<DetallesFactura> leerDetallesFactura(int idFactura) throws SQLException {
        List<DetallesFactura> lista = new ArrayList<>();
        try (PreparedStatement stmt = connection.Query(
                "SELECT * FROM detalles_factura WHERE id_factura = ?", idFactura);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                lista.add(new DetallesFactura(
                        rs.getInt("id_detalles_factura"),
                        rs.getInt("id_producto"),
                        rs.getInt("cantidad"),
                        rs.getDouble("precio_unitario"),
                        rs.getInt("id_factura")
                ));
            }
        }
        return lista;
    }

    // ==================== UPDATE ====================

    public void actualizarUsuario(int idUsuario, String usuario, String contrasenia, boolean administrador) throws SQLException {
        try (PreparedStatement stmt = connection.Query(
                "UPDATE usuario SET usuario = ?, contrasenia = ?, administrador = ? WHERE id_usuario = ?",
                usuario, contrasenia, administrador, idUsuario)) {
            stmt.executeUpdate();
        }
    }

    public void actualizarProducto(int idProducto, String producto, String plataforma, String desarrollador, int stock, double precio) throws SQLException {
        try (PreparedStatement stmt = connection.Query(
                "UPDATE producto SET producto = ?, plataforma = ?, desarrollador = ?, stock = ?, precio = ? WHERE id_producto = ?",
                producto, plataforma, desarrollador, stock, precio, idProducto)) {
            stmt.executeUpdate();
        }
    }

    public void actualizarFactura(int idFactura, Date fecha, int idUsuario, double montoTotal) throws SQLException {
        try (PreparedStatement stmt = connection.Query(
                "UPDATE factura SET fecha = ?, id_usuario = ?, monto_total = ? WHERE id_factura = ?",
                fecha, idUsuario, montoTotal, idFactura)) {
            stmt.executeUpdate();
        }
    }

    public void actualizarDetalleFactura(int idDetalle, int idProducto, int cantidad, double precioUnitario, int idFactura) throws SQLException {
        try (PreparedStatement stmt = connection.Query(
                "UPDATE detalles_factura SET id_producto = ?, cantidad = ?, precio_unitario = ?, id_factura = ? WHERE id_detalles_factura = ?",
                idProducto, cantidad, precioUnitario, idFactura, idDetalle)) {
            stmt.executeUpdate();
        }
    }

    // ==================== DELETE ====================

    public void eliminarUsuario(int idUsuario) throws SQLException {
        try (PreparedStatement stmt = connection.Query(
                "DELETE FROM usuario WHERE id_usuario = ?", idUsuario)) {
            stmt.executeUpdate();
        }
    }

    public void eliminarProducto(int idProducto) throws SQLException {
        try (PreparedStatement stmt = connection.Query(
                "UPDATE producto SET activo = FALSE WHERE id_producto = ?", idProducto)) {
            stmt.executeUpdate();
        }
    }

    public void eliminarFactura(int idFactura) throws SQLException {
        try (PreparedStatement stmt = connection.Query(
                "DELETE FROM factura WHERE id_factura = ?", idFactura)) {
            stmt.executeUpdate();
        }
    }

    public void eliminarDetalleFactura(int idDetalle) throws SQLException {
        try (PreparedStatement stmt = connection.Query(
                "DELETE FROM detalles_factura WHERE id_detalles_factura = ?", idDetalle)) {
            stmt.executeUpdate();
        }
    }
}
