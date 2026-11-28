package co.brangcol.producto.dto;

import java.math.BigDecimal;

public record AcabadoRequest(String nombre, BigDecimal valorCm2, String material, Boolean activo) {
}
