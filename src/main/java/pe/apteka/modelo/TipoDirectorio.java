package pe.apteka.modelo;

public enum TipoDirectorio {
    PROVEEDORES("proveedor", "Proveedor", "Proveedores"),
    CLIENTES("cliente", "Cliente", "Clientes");

    private final String tabla;
    private final String nombre;
    private final String plural;

    TipoDirectorio(String tabla, String nombre, String plural) {
        this.tabla = tabla;
        this.nombre = nombre;
        this.plural = plural;
    }

    public String getTabla() { return tabla; }
    public String getNombre() { return nombre; }
    public String getPlural() { return plural; }
}
