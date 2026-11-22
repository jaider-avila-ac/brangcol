package co.brangcol.ventas.dto;

import java.math.BigDecimal;

public record PagoVentaRequest(String medio, String cuenta, BigDecimal valor, String referencia) {
}
