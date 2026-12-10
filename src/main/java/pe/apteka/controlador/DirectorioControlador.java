package pe.apteka.controlador;

import jakarta.validation.Valid;
import org.springframework.dao.DataAccessException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.apteka.modelo.EntidadComercial;
import pe.apteka.modelo.TipoDirectorio;
import pe.apteka.servicio.DirectorioServicio;

@Controller
public class DirectorioControlador {
    private final DirectorioServicio directorioServicio;

    public DirectorioControlador(DirectorioServicio directorioServicio) {
        this.directorioServicio = directorioServicio;
    }

    @GetMapping("/{ruta:proveedores|clientes}")
    public String listar(@PathVariable String ruta, Model modelo) {
        prepararVista(ruta, modelo, new EntidadComercial());
        return "directorio";
    }

    @GetMapping("/{ruta:proveedores|clientes}/{id}/editar")
    public String editar(@PathVariable String ruta, @PathVariable long id, Model modelo, RedirectAttributes redireccion) {
        var entidad = directorioServicio.buscarActivo(tipo(ruta), id);
        if (entidad.isEmpty()) {
            redireccion.addFlashAttribute("error", "El registro ya no está disponible.");
            return "redirect:/" + ruta;
        }
        prepararVista(ruta, modelo, entidad.get());
        return "directorio";
    }

    @PostMapping({"/{ruta:proveedores|clientes}/guardar", "/{ruta:proveedores|clientes}/{id}/editar"})
    public String guardar(@PathVariable String ruta,
                          @Valid @ModelAttribute("entidad") EntidadComercial entidad,
                          BindingResult errores, @PathVariable(required = false) Long id, Model modelo, RedirectAttributes redireccion) {
        entidad.setId(id);
        if (errores.hasErrors()) {
            errores.getAllErrors().stream().findFirst().ifPresent(error -> modelo.addAttribute("error", error.getDefaultMessage()));
            prepararVista(ruta, modelo, entidad);
            return "directorio";
        }
        try {
            directorioServicio.guardar(tipo(ruta), entidad);
            redireccion.addFlashAttribute("mensaje", tipo(ruta).getNombre() + (id == null ? " registrado." : " actualizado."));
            return "redirect:/" + ruta;
        } catch (IllegalArgumentException e) {
            modelo.addAttribute("error", e.getMessage());
            prepararVista(ruta, modelo, entidad);
            return "directorio";
        } catch (DataAccessException e) {
            modelo.addAttribute("error", "No se pudo guardar el registro. Revisa los datos y la conexión con la base de datos.");
            prepararVista(ruta, modelo, entidad);
            return "directorio";
        }
    }

    @PostMapping("/{ruta:proveedores|clientes}/{id}/desactivar")
    public String desactivar(@PathVariable String ruta, @PathVariable long id, RedirectAttributes redireccion) {
        try {
            directorioServicio.desactivar(tipo(ruta), id);
            redireccion.addFlashAttribute("mensaje", tipo(ruta).getNombre() + " desactivado correctamente.");
        } catch (IllegalArgumentException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/" + ruta;
    }

    private void prepararVista(String ruta, Model modelo, EntidadComercial entidad) {
        TipoDirectorio tipo = tipo(ruta);
        modelo.addAttribute("tipo", tipo);
        modelo.addAttribute("ruta", ruta);
        modelo.addAttribute("entidad", entidad);
        modelo.addAttribute("entidades", directorioServicio.listar(tipo));
    }

    private TipoDirectorio tipo(String ruta) {
        return "proveedores".equals(ruta) ? TipoDirectorio.PROVEEDORES : TipoDirectorio.CLIENTES;
    }
}
