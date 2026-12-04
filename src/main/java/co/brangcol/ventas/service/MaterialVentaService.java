package co.brangcol.ventas.service;

import java.util.List;

import co.brangcol.ventas.model.MaterialPendiente;
import co.brangcol.ventas.model.MaterialVenta;

public interface MaterialVentaService {

	List<MaterialVenta> deVenta(String codigo);

	// Ventas de los ultimos dias con material sin anotar
	List<MaterialPendiente> pendientes();

	void marcarSinMaterial(String venta, int orden, boolean siempre);

}
