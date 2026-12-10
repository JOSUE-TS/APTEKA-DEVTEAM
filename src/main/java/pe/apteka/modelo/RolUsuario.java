package pe.apteka.modelo;

/** Perfiles que pueden ingresar al sistema APTEKA. */
public enum RolUsuario {
    ADMINISTRADOR("Administrador"),
    ALMACEN("Almacén"),
    VENTAS("Ventas"),
    GERENTE("Gerente");

    private final String nombreVisible;

    RolUsuario(String nombreVisible) {
        this.nombreVisible = nombreVisible;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }
}
