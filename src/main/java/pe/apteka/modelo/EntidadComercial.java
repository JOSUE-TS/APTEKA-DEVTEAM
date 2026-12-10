package pe.apteka.modelo;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class EntidadComercial {
    private Long id;

    @NotBlank(message = "Ingresa el RUC.")
    @Pattern(regexp = "\\d{11}", message = "El RUC debe contener exactamente 11 dígitos.")
    private String ruc;

    @NotBlank(message = "Ingresa la razón social.")
    @Size(max = 150, message = "La razón social admite hasta 150 caracteres.")
    private String razonSocial;

    @Size(max = 120, message = "El contacto admite hasta 120 caracteres.")
    private String contacto;

    @Size(max = 9, message = "El teléfono admite hasta 9 caracteres.")
    @Pattern(regexp = "[0-9+() .-]*", message = "El teléfono contiene caracteres no permitidos.")
    private String telefono;

    @Email(message = "Ingresa un correo válido.")
    @Size(max = 120, message = "El correo admite hasta 120 caracteres.")
    private String correo;

    @Size(max = 220, message = "La dirección admite hasta 220 caracteres.")
    private String direccion;
    private boolean activo;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getRuc() { return ruc; }
    public void setRuc(String ruc) { this.ruc = ruc; }
    public String getRazonSocial() { return razonSocial; }
    public void setRazonSocial(String razonSocial) { this.razonSocial = razonSocial; }
    public String getContacto() { return contacto; }
    public void setContacto(String contacto) { this.contacto = contacto; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getCorreo() { return correo; }
    public void setCorreo(String correo) { this.correo = correo; }
    public String getDireccion() { return direccion; }
    public void setDireccion(String direccion) { this.direccion = direccion; }
    public boolean isActivo() { return activo; }
    public void setActivo(boolean activo) { this.activo = activo; }
}
