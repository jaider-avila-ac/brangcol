package co.brangcol.producto.dto;

import java.math.BigDecimal;

public record CalculoMedidaRequest(String item, BigDecimal ancho, BigDecimal alto, String acabado, BigDecimal valorCm2) {
}
