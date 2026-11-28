package co.brangcol.cartera.dto;

import java.math.BigDecimal;

public record MedioReciboResponse(String medio, String cuenta, String referencia, BigDecimal valor) {
}
