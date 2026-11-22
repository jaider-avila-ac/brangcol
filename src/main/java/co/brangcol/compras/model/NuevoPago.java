package co.brangcol.compras.model;

import java.math.BigDecimal;
import java.util.List;

public record NuevoPago(String proveedor, BigDecimal valor, String cuenta, String medio, String referencia, boolean anticipo, List<AbonoCompra> compras) {
}
