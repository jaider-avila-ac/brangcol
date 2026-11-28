package co.brangcol.cartera.dto;

import java.math.BigDecimal;

public record MedioRequest(String medio, String cuenta, BigDecimal valor, String referencia) {
}
