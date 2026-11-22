package co.brangcol.ventas.service;

import co.brangcol.ventas.model.Cotizacion;
import co.brangcol.ventas.model.NuevaCotizacion;

public interface CotizacionService {

	Cotizacion registrar(NuevaCotizacion cotizacion);

	Cotizacion corregir(String codigo, NuevaCotizacion cotizacion);

	Cotizacion anular(String codigo, String motivo);

}
