package pe.apteka.controlador;

import jakarta.validation.Valid;
import org.springframework.dao.DataAccessException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import pe.apteka.modelo.RolUsuario;
import pe.apteka.modelo.UsuarioFormulario;
import pe.apteka.servicio.UsuarioServicio;

@Controller
@RequestMapping("/usuarios")
public class UsuarioControlador {
    private final UsuarioServicio usuarioServicio;

    public UsuarioControlador(UsuarioServicio usuarioServicio) {
        this.usuarioServicio = usuarioServicio;
    }

    @GetMapping
    public String listar(Model modelo) {
        prepararVista(modelo, new UsuarioFormulario());
        return "usuarios";
    }

    @PostMapping("/registrar")
    public String registrar(@Valid @ModelAttribute("usuarioFormulario") UsuarioFormulario formulario,
                            BindingResult errores,
                            Model modelo,
                            RedirectAttributes redireccion) {
        if (errores.hasErrors()) {
            errores.getAllErrors().stream().findFirst()
                    .ifPresent(error -> modelo.addAttribute("error", error.getDefaultMessage()));
            prepararVista(modelo, formulario);
            return "usuarios";
        }
        try {
            usuarioServicio.crear(formulario);
            redireccion.addFlashAttribute("mensaje", "La cuenta se creó correctamente.");
            return "redirect:/usuarios";
        } catch (IllegalArgumentException e) {
            modelo.addAttribute("error", e.getMessage());
            prepararVista(modelo, formulario);
            return "usuarios";
        } catch (DataAccessException e) {
            modelo.addAttribute("error", "No se pudo crear la cuenta. Revisa la conexión con la base de datos.");
            prepararVista(modelo, formulario);
            return "usuarios";
        }
    }

    @PostMapping("/{id}/desactivar")
    public String desactivar(@PathVariable long id,
                             Authentication autenticacion,
                             RedirectAttributes redireccion) {
        try {
            usuarioServicio.desactivar(id, autenticacion.getName());
            redireccion.addFlashAttribute("mensaje", "La cuenta se desactivó correctamente.");
        } catch (IllegalArgumentException e) {
            redireccion.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }

    private void prepararVista(Model modelo, UsuarioFormulario formulario) {
        modelo.addAttribute("usuarioFormulario", formulario);
        modelo.addAttribute("usuarios", usuarioServicio.listar());
        modelo.addAttribute("roles", RolUsuario.values());
    }
}
