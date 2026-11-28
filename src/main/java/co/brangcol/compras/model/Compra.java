package co.brangcol.compras.model;

import java.util.List;

public record Compra(CompraEncabezado encabezado, List<LineaCompra> lineas, List<PagoCompra> pagos, List<DevolucionCompra> devoluciones, List<CuentaCompra> cuentas, List<RecepcionCompra> recepciones) {
}
