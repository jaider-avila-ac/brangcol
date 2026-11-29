package co.brangcol.ventas.model;

import java.math.BigDecimal;
import java.util.List;

public record MedidaLinea(BigDecimal ancho, BigDecimal alto, List<MaterialLinea> materiales) {
}
