package co.brangcol.ventas.service;

import java.util.List;

import co.brangcol.ventas.model.FiltroVentas;
import co.brangcol.ventas.model.Pagina;
import co.brangcol.ventas.model.Vendedor;
import co.brangcol.ventas.model.Venta;
import co.brangcol.ventas.model.VentaResumen;
import java.time.LocalDate;
import co.brangcol.ventas.model.ResumenDia;

public interface VentaConsultaService {

	Pagina<VentaResumen> listar(FiltroVentas filtro);

	// Cuantas ventas hubo en el dia y cuanto suman
	ResumenDia resumenDelDia(LocalDate fecha, String clase);

	Venta obtener(String codigo);

	List<VentaResumen> deCotizacion(String cotizacion);

	List<Vendedor> vendedores();

}
