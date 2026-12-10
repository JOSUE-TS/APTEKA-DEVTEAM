package pe.apteka.servicio;

import org.springframework.dao.DuplicateKeyException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.apteka.acceso.UsuarioDAO;
import pe.apteka.modelo.RolUsuario;
import pe.apteka.modelo.Usuario;
import pe.apteka.modelo.UsuarioFormulario;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;

@Service
public class UsuarioServicio implements UserDetailsService {
    private final UsuarioDAO usuarioDAO;
    private final PasswordEncoder codificador;

    public UsuarioServicio(UsuarioDAO usuarioDAO, PasswordEncoder codificador) {
        this.usuarioDAO = usuarioDAO;
        this.codificador = codificador;
    }

    @Override
    public UserDetails loadUserByUsername(String nombreUsuario) throws UsernameNotFoundException {
        String usuarioNormalizado = normalizarUsuario(nombreUsuario);
        Usuario usuario = usuarioDAO.buscarPorNombreUsuario(usuarioNormalizado)
                .orElseThrow(() -> new UsernameNotFoundException("Credenciales inválidas."));
        return User.withUsername(usuario.getNombreUsuario())
                .password(usuario.getClaveHash())
                .authorities(new SimpleGrantedAuthority("ROLE_" + usuario.getRol().name()))
                .disabled(!usuario.isActivo())
                .build();
    }

    public List<Usuario> listar() {
        return usuarioDAO.listar();
    }

    @Transactional
    public void crear(UsuarioFormulario formulario) {
        String nombreUsuario = normalizarUsuario(formulario.getNombreUsuario());
        String nombreCompleto = limpiar(formulario.getNombreCompleto());
        String clave = formulario.getClave();
        RolUsuario rol = formulario.getRol();

        if (nombreUsuario.isBlank() || !nombreUsuario.matches("[a-z0-9._-]{1,50}")) {
            throw new IllegalArgumentException("El usuario contiene caracteres no permitidos.");
        }
        if (nombreCompleto.isBlank() || nombreCompleto.length() > 120) {
            throw new IllegalArgumentException("Ingresa un nombre válido de hasta 120 caracteres.");
        }
        if (clave == null || clave.length() < 12 || clave.length() > 64
                || clave.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalArgumentException("La contraseña debe tener entre 12 y 64 caracteres.");
        }
        if (rol == null) {
            throw new IllegalArgumentException("Selecciona un rol para el usuario.");
        }
        if (usuarioDAO.existeNombreUsuario(nombreUsuario)) {
            throw new IllegalArgumentException("Ese nombre de usuario ya está registrado.");
        }

        Usuario usuario = new Usuario();
        usuario.setNombreUsuario(nombreUsuario);
        usuario.setNombreCompleto(nombreCompleto);
        usuario.setClaveHash(codificador.encode(clave));
        usuario.setRol(rol);
        usuario.setActivo(true);
        try {
            usuarioDAO.guardar(usuario);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("Ese nombre de usuario ya está registrado.");
        }
    }

    @Transactional
    public void desactivar(long id, String usuarioActual) {
        if (id <= 0) throw new IllegalArgumentException("Selecciona un usuario válido.");
        Usuario usuario = usuarioDAO.listar().stream()
                .filter(item -> item.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No se encontró el usuario seleccionado."));
        if (!usuario.isActivo()) throw new IllegalArgumentException("El usuario ya está inactivo.");
        if (usuario.getNombreUsuario().equals(normalizarUsuario(usuarioActual))) {
            throw new IllegalArgumentException("No puedes desactivar tu propia cuenta.");
        }
        if (usuario.getRol() == RolUsuario.ADMINISTRADOR && usuarioDAO.contarAdministradoresActivos() <= 1) {
            throw new IllegalArgumentException("Debe quedar al menos un administrador activo.");
        }
        if (!usuarioDAO.desactivar(id)) {
            throw new IllegalArgumentException("No se pudo desactivar el usuario seleccionado.");
        }
    }

    public boolean existeNombreUsuario(String nombreUsuario) {
        return usuarioDAO.existeNombreUsuario(normalizarUsuario(nombreUsuario));
    }

    private String normalizarUsuario(String valor) {
        return valor == null ? "" : valor.trim().toLowerCase(Locale.ROOT);
    }

    private String limpiar(String valor) {
        return valor == null ? "" : valor.trim().replaceAll("\\s+", " ");
    }
}
