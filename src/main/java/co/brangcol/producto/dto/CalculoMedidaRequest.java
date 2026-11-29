package co.brangcol.producto.dto;

import java.math.BigDecimal;

public record CalculoMedidaRequest(String item, BigDecimal ancho, BigDecimal alto, BigDecimal valorCm2) {
}
