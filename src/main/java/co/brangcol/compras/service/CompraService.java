package co.brangcol.compras.service;

import java.math.BigDecimal;
import java.util.List;

import co.brangcol.compras.model.Compra;
import co.brangcol.compras.model.LineaDevolucion;
import co.brangcol.compras.model.NuevaCompra;

public interface CompraService {

	Compra registrar(NuevaCompra compra);

	Compra anular(String codigo, String motivo);

	Compra devolver(String codigo, String motivo, List<LineaDevolucion> lineas);

	Compra usarSaldoFavor(String codigo, BigDecimal valor);

}
