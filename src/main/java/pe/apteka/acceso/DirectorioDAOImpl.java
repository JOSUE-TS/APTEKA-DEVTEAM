package pe.apteka.acceso;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;
import pe.apteka.modelo.EntidadComercial;
import pe.apteka.modelo.TipoDirectorio;

import java.util.List;

@Repository
public class DirectorioDAOImpl implements DirectorioDAO {
    private final JdbcTemplate jdbc;
    private static final RowMapper<EntidadComercial> MAPEO = (fila, numero) -> {
        EntidadComercial entidad = new EntidadComercial();
        entidad.setId(fila.getLong("id"));
        entidad.setRuc(fila.getString("ruc"));
        entidad.setRazonSocial(fila.getString("razon_social"));
        entidad.setContacto(fila.getString("contacto"));
        entidad.setTelefono(fila.getString("telefono"));
        entidad.setCorreo(fila.getString("correo"));
        entidad.setDireccion(fila.getString("direccion"));
        entidad.setActivo(fila.getBoolean("activo"));
        return entidad;
    };

    public DirectorioDAOImpl(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @Override
    public List<EntidadComercial> listar(TipoDirectorio tipo) {
        return jdbc.query("SELECT id, ruc, razon_social, contacto, telefono, correo, direccion, activo FROM "
                + tipo.getTabla() + " ORDER BY razon_social", MAPEO);
    }

    @Override
    public java.util.Optional<EntidadComercial> buscarActivo(TipoDirectorio tipo, long id) {
        return jdbc.query("SELECT * FROM " + tipo.getTabla() + " WHERE id=? AND activo", MAPEO, id)
                .stream().findFirst();
    }

    @Override
    public boolean existeActivo(TipoDirectorio tipo, long id) {
        Integer cantidad = jdbc.queryForObject("SELECT COUNT(*) FROM " + tipo.getTabla() + " WHERE id = ? AND activo = TRUE", Integer.class, id);
        return cantidad != null && cantidad > 0;
    }

    @Override
    public void guardar(TipoDirectorio tipo, EntidadComercial entidad) {
        if (entidad.getId() != null) {
            int cambios = jdbc.update("UPDATE " + tipo.getTabla()
                            + " SET ruc=?, razon_social=?, contacto=?, telefono=?, correo=?, direccion=? WHERE id=? AND activo",
                    entidad.getRuc(), entidad.getRazonSocial(), entidad.getContacto(), entidad.getTelefono(),
                    entidad.getCorreo(), entidad.getDireccion(), entidad.getId());
            if (cambios == 0) throw new IllegalArgumentException("El registro ya no está disponible.");
            return;
        }
        jdbc.update("INSERT INTO " + tipo.getTabla()
                        + " (ruc, razon_social, contacto, telefono, correo, direccion, activo) VALUES (?, ?, ?, ?, ?, ?, TRUE)",
                entidad.getRuc(), entidad.getRazonSocial(), entidad.getContacto(), entidad.getTelefono(),
                entidad.getCorreo(), entidad.getDireccion());
    }

    @Override
    public boolean desactivar(TipoDirectorio tipo, long id) {
        return jdbc.update("UPDATE " + tipo.getTabla() + " SET activo = FALSE WHERE id = ? AND activo = TRUE", id) > 0;
    }
}
