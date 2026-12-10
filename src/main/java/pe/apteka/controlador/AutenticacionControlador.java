package pe.apteka.controlador;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import pe.apteka.servicio.OperacionServicio;

@Controller
public class AutenticacionControlador {
    private final OperacionServicio operacionServicio;

    public AutenticacionControlador(OperacionServicio operacionServicio) {
        this.operacionServicio = operacionServicio;
    }
    @GetMapping("/")
    public String inicioRaiz() {
        return "redirect:/inicio";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/inicio")
    public String panel(Authentication autenticacion, Model modelo) {
        modelo.addAttribute("nombreUsuario", autenticacion.getName());
        modelo.addAttribute("autoridades", autenticacion.getAuthorities());
        modelo.addAttribute("resumen", operacionServicio.resumenDashboard());
        modelo.addAttribute("productosBajoStock", operacionServicio.productosBajoMinimo());
        modelo.addAttribute("lotesPorVencer", operacionServicio.lotesPorVencer(30));
        return "inicio";
    }

    @GetMapping("/sin-permiso")
    public String sinPermiso() {
        return "sin-permiso";
    }
}
