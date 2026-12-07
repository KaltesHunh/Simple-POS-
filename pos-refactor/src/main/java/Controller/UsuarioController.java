package Controller;

import Database.Actions;
import Model.Usuario;

import java.sql.SQLException;
import java.util.List;

public class UsuarioController {

    private final Actions actions;

    public UsuarioController() {
        this.actions = new Actions();
    }

    public List<Usuario> obtenerUsuarios() throws SQLException {
        return actions.leerUsuarios();
    }

    public void registrarUsuario(String usuario, String contrasenia, boolean administrador) throws SQLException {
        validarDatos(usuario, contrasenia);
        actions.crearUsuario(usuario.trim(), contrasenia.trim(), administrador);
    }

    public void modificarUsuario(int idUsuario, String usuario, String contrasenia, boolean administrador) throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("Selecciona un usuario válido para actualizar.");
        }
        validarDatos(usuario, contrasenia);
        actions.actualizarUsuario(idUsuario, usuario.trim(), contrasenia.trim(), administrador);
    }

    public void borrarUsuario(int idUsuario, int idUsuarioActual) throws SQLException {
        if (idUsuario <= 0) {
            throw new IllegalArgumentException("Selecciona un usuario válido para eliminar.");
        }
        if (idUsuario == idUsuarioActual) {
            throw new IllegalArgumentException("No puedes eliminar tu propio usuario mientras tienes sesión iniciada.");
        }
        actions.eliminarUsuario(idUsuario);
    }

    private void validarDatos(String usuario, String contrasenia) {
        if (usuario == null || usuario.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre de usuario es obligatorio.");
        }
        if (contrasenia == null || contrasenia.trim().isEmpty()) {
            throw new IllegalArgumentException("La contraseña no puede estar vacía.");
        }
    }
}
