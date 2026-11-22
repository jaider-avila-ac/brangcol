package co.brangcol.compras.dto;

import java.math.BigDecimal;

public record PrecioVentaRequest(String item, BigDecimal precio) {
}
