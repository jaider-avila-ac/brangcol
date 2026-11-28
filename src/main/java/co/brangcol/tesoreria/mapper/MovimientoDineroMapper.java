package co.brangcol.tesoreria.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.shared.web.PageResponse;
import co.brangcol.tesoreria.dto.FlujoCajaResponse;
import co.brangcol.tesoreria.dto.GastoRequest;
import co.brangcol.tesoreria.dto.IngresoRequest;
import co.brangcol.tesoreria.dto.LineaFlujoResponse;
import co.brangcol.tesoreria.dto.MovimientoTesoreriaResponse;
import co.brangcol.tesoreria.dto.ResumenPeriodoResponse;
import co.brangcol.tesoreria.dto.TrasladoRequest;
import co.brangcol.tesoreria.model.FlujoCaja;
import co.brangcol.tesoreria.model.LineaFlujo;
import co.brangcol.tesoreria.model.MovimientoTesoreria;
import co.brangcol.tesoreria.model.NuevoGasto;
import co.brangcol.tesoreria.model.NuevoIngreso;
import co.brangcol.tesoreria.model.NuevoTraslado;
import co.brangcol.tesoreria.model.Pagina;
import co.brangcol.tesoreria.model.ResumenPeriodo;

@Component
public class MovimientoDineroMapper {

	public NuevoIngreso aIngreso(IngresoRequest r) {
		return new NuevoIngreso(r.concepto(), r.valor(), r.cuenta(), r.medio(), r.tercero(), r.descripcion(), r.fecha(),
				r.referencia());
	}

	public NuevoGasto aGasto(GastoRequest r) {
		return new NuevoGasto(r.concepto(), r.valor(), r.cuenta(), r.medio(), r.proveedor(), r.descripcion(), r.fecha(),
				r.referencia());
	}

	public NuevoTraslado aTraslado(TrasladoRequest r) {
		return new NuevoTraslado(r.origen(), r.destino(), r.valor(), r.medio(), r.descripcion(), r.fecha());
	}

	public MovimientoTesoreriaResponse aRespuesta(MovimientoTesoreria m) {
		return new MovimientoTesoreriaResponse(m.tipo(), m.codigo(), m.numero(), m.fecha(), m.concepto(), m.tercero(),
				m.cuenta(), m.medio(), m.valor(), m.descripcion(), m.estado(), m.motivoAnulacion());
	}

	public PageResponse<MovimientoTesoreriaResponse> aPagina(Pagina<MovimientoTesoreria> pagina, int numero, int tamano) {
		List<MovimientoTesoreriaResponse> items = new ArrayList<>();
		for (MovimientoTesoreria m : pagina.items()) {
			items.add(aRespuesta(m));
		}
		int paginas = (int) ((pagina.total() + tamano - 1) / tamano);
		return new PageResponse<>(items, numero, tamano, pagina.total(), paginas);
	}

	public FlujoCajaResponse aFlujo(FlujoCaja f) {
		List<LineaFlujoResponse> lineas = new ArrayList<>();
		for (LineaFlujo l : f.lineas()) {
			lineas.add(new LineaFlujoResponse(l.sentido(), l.categoria(), l.concepto(), l.valor()));
		}
		ResumenPeriodo r = f.resumen();
		return new FlujoCajaResponse(f.desde(), f.hasta(), f.saldoInicial(), f.entradas(), f.salidas(), f.saldoFinal(),
				lineas, new ResumenPeriodoResponse(r.facturado(), r.cobrado(), r.porCobrar(), r.comprado(), r.pagado(),
						r.porPagar()));
	}

}
