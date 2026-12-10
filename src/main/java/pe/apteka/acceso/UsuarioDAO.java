package pe.apteka.acceso;

import pe.apteka.modelo.RolUsuario;
import pe.apteka.modelo.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioDAO {
    Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario);
    List<Usuario> listar();
    boolean existeNombreUsuario(String nombreUsuario);
    Usuario guardar(Usuario usuario);
    boolean desactivar(long id);
    long contarAdministradoresActivos();
}
