package co.brangcol.cartera.service;

import java.math.BigDecimal;

import co.brangcol.cartera.model.Edades;
import co.brangcol.cartera.model.EstadoCuenta;

public interface CarteraService {

	Edades edades(String texto);

	EstadoCuenta estadoCuenta(String cliente);

	EstadoCuenta usarSaldoFavor(String cliente, String factura, BigDecimal valor);

	EstadoCuenta devolverSaldoFavor(String cliente, BigDecimal valor, String cuenta, String medio);

}
