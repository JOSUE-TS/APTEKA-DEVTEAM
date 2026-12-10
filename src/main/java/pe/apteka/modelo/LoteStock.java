package pe.apteka.modelo;

public class LoteStock {
    private Long id;
    private int stockActual;

    public LoteStock(Long id, int stockActual) {
        this.id = id;
        this.stockActual = stockActual;
    }

    public Long getId() { return id; }
    public int getStockActual() { return stockActual; }
}
