package co.brangcol.ventas.service;

import co.brangcol.ventas.model.Cotizacion;
import co.brangcol.ventas.model.CotizacionResumen;
import co.brangcol.ventas.model.FiltroCotizaciones;
import co.brangcol.ventas.model.Pagina;

public interface CotizacionConsultaService {

	Pagina<CotizacionResumen> listar(FiltroCotizaciones filtro);

	Cotizacion obtener(String codigo);

}
