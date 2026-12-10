package pe.apteka.servicio;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pe.apteka.acceso.DirectorioDAO;
import pe.apteka.modelo.EntidadComercial;
import pe.apteka.modelo.TipoDirectorio;

import java.util.List;
import java.util.Set;

@Service
public class DirectorioServicio {
    private final DirectorioDAO directorioDAO;
    private final Validator validador;

    public DirectorioServicio(DirectorioDAO directorioDAO, Validator validador) {
        this.directorioDAO = directorioDAO;
        this.validador = validador;
    }

    public List<EntidadComercial> listar(TipoDirectorio tipo) { return directorioDAO.listar(tipo); }

    public java.util.Optional<EntidadComercial> buscarActivo(TipoDirectorio tipo, long id) {
        return directorioDAO.buscarActivo(tipo, id);
    }

    @Transactional
    public void guardar(TipoDirectorio tipo, EntidadComercial entidad) {
        if (entidad == null) throw new IllegalArgumentException("No se recibieron los datos del registro.");
        entidad.setRuc(limpiar(entidad.getRuc()));
        entidad.setRazonSocial(limpiar(entidad.getRazonSocial()));
        entidad.setContacto(limpiar(entidad.getContacto()));
        entidad.setTelefono(limpiar(entidad.getTelefono()));
        entidad.setCorreo(limpiar(entidad.getCorreo()));
        entidad.setDireccion(limpiar(entidad.getDireccion()));
        Set<ConstraintViolation<EntidadComercial>> errores = validador.validate(entidad);
        if (!errores.isEmpty()) throw new IllegalArgumentException(errores.iterator().next().getMessage());
        try {
            directorioDAO.guardar(tipo, entidad);
        } catch (DuplicateKeyException e) {
            throw new IllegalArgumentException("Ya existe un registro con ese RUC.");
        }
    }

    @Transactional
    public void desactivar(TipoDirectorio tipo, long id) {
        if (id <= 0 || !directorioDAO.existeActivo(tipo, id)) {
            throw new IllegalArgumentException("No se encontró un registro activo para desactivar.");
        }
        if (!directorioDAO.desactivar(tipo, id)) {
            throw new IllegalArgumentException("El registro ya fue desactivado.");
        }
    }

    private String limpiar(String valor) {
        if (valor == null) return null;
        String limpio = valor.trim().replaceAll("\\s+", " ");
        return limpio.isEmpty() ? null : limpio;
    }
}
