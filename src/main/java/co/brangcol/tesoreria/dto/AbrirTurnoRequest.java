package co.brangcol.tesoreria.dto;

import java.math.BigDecimal;

public record AbrirTurnoRequest(String caja, BigDecimal base) {
}
