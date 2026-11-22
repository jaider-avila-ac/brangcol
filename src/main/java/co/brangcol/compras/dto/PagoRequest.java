package co.brangcol.compras.dto;

import java.math.BigDecimal;
import java.util.List;

public record PagoRequest(String proveedor, BigDecimal valor, String cuenta, String medio, String referencia, Boolean anticipo, List<AbonoRequest> compras) {
}
