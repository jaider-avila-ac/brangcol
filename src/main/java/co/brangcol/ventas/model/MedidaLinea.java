package co.brangcol.ventas.model;

import java.math.BigDecimal;
import java.util.List;

public record MedidaLinea(BigDecimal ancho, BigDecimal alto, String acabado, String acabadoNombre, List<MaterialLinea> materiales) {
}
