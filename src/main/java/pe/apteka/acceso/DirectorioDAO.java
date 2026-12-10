package pe.apteka.acceso;

import pe.apteka.modelo.EntidadComercial;
import pe.apteka.modelo.TipoDirectorio;

import java.util.List;

public interface DirectorioDAO {
    List<EntidadComercial> listar(TipoDirectorio tipo);
    java.util.Optional<EntidadComercial> buscarActivo(TipoDirectorio tipo, long id);
    boolean existeActivo(TipoDirectorio tipo, long id);
    void guardar(TipoDirectorio tipo, EntidadComercial entidad);
    boolean desactivar(TipoDirectorio tipo, long id);
}
