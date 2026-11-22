package co.brangcol.tesoreria.model;

import java.math.BigDecimal;

// Caja o cuenta donde esta el dinero; los datos de banco o de caja menor solo aplican a su tipo
public record Caja(String codigo, String tipo, String nombre, boolean activa, BigDecimal saldo, String banco,
		String numeroCuenta, String tipoCuenta, BigDecimal montoFondo, String turnoAbierto) {
}
