package co.brangcol.compras.dto;

import java.math.BigDecimal;

public record LineaOrdenRequest(String item, String presentacion, BigDecimal cantidad, BigDecimal costo) {
}
