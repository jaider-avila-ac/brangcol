package co.brangcol.tesoreria.service;

import co.brangcol.tesoreria.model.FiltroMovimientos;
import co.brangcol.tesoreria.model.MovimientoTesoreria;
import co.brangcol.tesoreria.model.NuevoGasto;
import co.brangcol.tesoreria.model.NuevoIngreso;
import co.brangcol.tesoreria.model.NuevoTraslado;
import co.brangcol.tesoreria.model.Pagina;

public interface MovimientoDineroService {

	Pagina<MovimientoTesoreria> listar(FiltroMovimientos filtro);

	MovimientoTesoreria registrarIngreso(NuevoIngreso ingreso);

	MovimientoTesoreria registrarGasto(NuevoGasto gasto);

	MovimientoTesoreria registrarTraslado(NuevoTraslado traslado);

	MovimientoTesoreria anular(String tipo, String codigo, String motivo);

}
