package co.brangcol.tesoreria.dto;

import java.math.BigDecimal;

public record CajaResponse(String codigo, String tipo, String nombre, boolean activa, BigDecimal saldo, String banco,
		String numeroCuenta, String tipoCuenta, BigDecimal montoFondo, String turnoAbierto) {
}
