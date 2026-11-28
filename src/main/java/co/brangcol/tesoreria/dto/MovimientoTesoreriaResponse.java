package co.brangcol.tesoreria.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MovimientoTesoreriaResponse(String tipo, String codigo, String numero, LocalDate fecha, String concepto, String tercero, String cuenta, String medio, BigDecimal valor, String descripcion, String estado, String motivoAnulacion) {
}
