package pe.apteka.servicio;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import pe.apteka.acceso.UsuarioDAO;
import pe.apteka.modelo.RolUsuario;
import pe.apteka.modelo.Usuario;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

/** Crea el administrador inicial solo cuando se configuran variables de entorno. */
@Component
public class AdministradorInicializador implements ApplicationRunner {
    private static final Logger LOG = LoggerFactory.getLogger(AdministradorInicializador.class);
    private final UsuarioDAO usuarioDAO;
    private final UsuarioServicio usuarioServicio;
    private final String nombreUsuario;
    private final String nombreCompleto;
    private final String clave;

    public AdministradorInicializador(UsuarioDAO usuarioDAO,
                                      UsuarioServicio usuarioServicio,
                                      @Value("${apteka.admin.usuario:}") String nombreUsuario,
                                      @Value("${apteka.admin.nombre:Administrador}") String nombreCompleto,
                                      @Value("${apteka.admin.clave:}") String clave) {
        this.usuarioDAO = usuarioDAO;
        this.usuarioServicio = usuarioServicio;
        this.nombreUsuario = nombreUsuario;
        this.nombreCompleto = nombreCompleto;
        this.clave = clave;
    }

    @Override
    public void run(ApplicationArguments args) {
        if (nombreUsuario.isBlank() && clave.isBlank()) {
            LOG.warn("No se creó el administrador inicial. Configura APTEKA_ADMIN_USUARIO y APTEKA_ADMIN_CLAVE para habilitar el primer ingreso.");
            return;
        }
        if (nombreUsuario.isBlank() || clave.isBlank()) {
            throw new IllegalStateException("Configura APTEKA_ADMIN_USUARIO y APTEKA_ADMIN_CLAVE juntas.");
        }
        if (clave.length() < 12 || clave.length() > 64 || clave.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new IllegalStateException("APTEKA_ADMIN_CLAVE debe tener entre 12 y 64 caracteres.");
        }

        Usuario existente = usuarioDAO.buscarPorNombreUsuario(nombreUsuario.trim().toLowerCase(Locale.ROOT)).orElse(null);
        if (existente != null) {
            if (existente.getRol() != RolUsuario.ADMINISTRADOR) {
                throw new IllegalStateException("El usuario configurado para el administrador ya existe con otro rol.");
            }
            return;
        }

        pe.apteka.modelo.UsuarioFormulario formulario = new pe.apteka.modelo.UsuarioFormulario();
        formulario.setNombreUsuario(nombreUsuario);
        formulario.setNombreCompleto(nombreCompleto);
        formulario.setClave(clave);
        formulario.setRol(RolUsuario.ADMINISTRADOR);
        usuarioServicio.crear(formulario);
        LOG.info("Se creó el administrador inicial configurado por variables de entorno.");
    }
}
