package co.brangcol.ventas.model;

import java.math.BigDecimal;

public record NuevoPagoVenta(String medio, String cuenta, BigDecimal valor, String referencia) {
}
