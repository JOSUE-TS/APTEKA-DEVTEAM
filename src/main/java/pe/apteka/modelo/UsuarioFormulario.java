package pe.apteka.modelo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UsuarioFormulario {
    @NotBlank(message = "Ingresa un nombre de usuario.")
    @Size(max = 50, message = "El usuario admite hasta 50 caracteres.")
    @Pattern(regexp = "[A-Za-z0-9._-]+", message = "Usa solo letras sin tilde, números, punto, guion o guion bajo.")
    private String nombreUsuario;

    @NotBlank(message = "Ingresa el nombre de la persona.")
    @Size(max = 120, message = "El nombre admite hasta 120 caracteres.")
    private String nombreCompleto;

    @NotBlank(message = "Ingresa una contraseña inicial.")
    @Size(min = 12, max = 64, message = "La contraseña debe tener entre 12 y 64 caracteres.")
    private String clave;

    @NotNull(message = "Selecciona un rol.")
    private RolUsuario rol;

    public String getNombreUsuario() { return nombreUsuario; }
    public void setNombreUsuario(String nombreUsuario) { this.nombreUsuario = nombreUsuario; }
    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String nombreCompleto) { this.nombreCompleto = nombreCompleto; }
    public String getClave() { return clave; }
    public void setClave(String clave) { this.clave = clave; }
    public RolUsuario getRol() { return rol; }
    public void setRol(RolUsuario rol) { this.rol = rol; }
}
