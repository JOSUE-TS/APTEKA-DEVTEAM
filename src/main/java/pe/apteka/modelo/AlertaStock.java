package pe.apteka.modelo;

public class AlertaStock {
    private String codigo;
    private String producto;
    private long stockDisponible;
    private int stockMinimo;

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getProducto() { return producto; }
    public void setProducto(String producto) { this.producto = producto; }
    public long getStockDisponible() { return stockDisponible; }
    public void setStockDisponible(long stockDisponible) { this.stockDisponible = stockDisponible; }
    public int getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(int stockMinimo) { this.stockMinimo = stockMinimo; }
}
