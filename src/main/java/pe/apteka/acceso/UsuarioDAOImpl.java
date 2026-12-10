package pe.apteka.acceso;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import pe.apteka.modelo.RolUsuario;
import pe.apteka.modelo.Usuario;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@Repository
public class UsuarioDAOImpl implements UsuarioDAO {
    private static final RowMapper<Usuario> MAPEO = UsuarioDAOImpl::mapear;
    private final JdbcTemplate jdbcTemplate;

    public UsuarioDAOImpl(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public Optional<Usuario> buscarPorNombreUsuario(String nombreUsuario) {
        List<Usuario> encontrados = jdbcTemplate.query(
                "SELECT id, nombre_usuario, nombre_completo, clave_hash, rol, activo FROM usuario WHERE nombre_usuario = ?",
                MAPEO, nombreUsuario);
        return encontrados.stream().findFirst();
    }

    @Override
    public List<Usuario> listar() {
        return jdbcTemplate.query(
                "SELECT id, nombre_usuario, nombre_completo, clave_hash, rol, activo FROM usuario ORDER BY nombre_completo",
                MAPEO);
    }

    @Override
    public boolean existeNombreUsuario(String nombreUsuario) {
        Integer cantidad = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM usuario WHERE nombre_usuario = ?", Integer.class, nombreUsuario);
        return cantidad != null && cantidad > 0;
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        jdbcTemplate.update(
                "INSERT INTO usuario (nombre_usuario, nombre_completo, clave_hash, rol, activo) VALUES (?, ?, ?, ?, TRUE)",
                usuario.getNombreUsuario(), usuario.getNombreCompleto(), usuario.getClaveHash(), usuario.getRol().name());
        return usuario;
    }

    @Override
    public boolean desactivar(long id) {
        return jdbcTemplate.update("UPDATE usuario SET activo = FALSE WHERE id = ? AND activo = TRUE", id) > 0;
    }

    @Override
    public long contarAdministradoresActivos() {
        Long cantidad = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM usuario WHERE rol = ? AND activo = TRUE", Long.class,
                RolUsuario.ADMINISTRADOR.name());
        return cantidad == null ? 0 : cantidad;
    }

    private static Usuario mapear(ResultSet fila, int numero) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setId(fila.getLong("id"));
        usuario.setNombreUsuario(fila.getString("nombre_usuario"));
        usuario.setNombreCompleto(fila.getString("nombre_completo"));
        usuario.setClaveHash(fila.getString("clave_hash"));
        usuario.setRol(RolUsuario.valueOf(fila.getString("rol")));
        usuario.setActivo(fila.getBoolean("activo"));
        return usuario;
    }
}
