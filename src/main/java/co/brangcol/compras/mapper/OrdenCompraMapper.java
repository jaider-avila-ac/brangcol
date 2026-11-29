package co.brangcol.compras.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.compras.dto.LineaOrdenRequest;
import co.brangcol.compras.dto.LineaOrdenResponse;
import co.brangcol.compras.dto.LineaRecepcionRequest;
import co.brangcol.compras.dto.OrdenRequest;
import co.brangcol.compras.dto.OrdenResponse;
import co.brangcol.compras.dto.OrdenResumenResponse;
import co.brangcol.compras.dto.RecepcionRequest;
import co.brangcol.compras.model.LineaOrden;
import co.brangcol.compras.model.LineaRecepcion;
import co.brangcol.compras.model.NuevaLineaOrden;
import co.brangcol.compras.model.NuevaOrden;
import co.brangcol.compras.model.NuevaRecepcion;
import co.brangcol.compras.model.Orden;
import co.brangcol.compras.model.OrdenEncabezado;
import co.brangcol.compras.model.OrdenResumen;
import co.brangcol.compras.model.Pagina;
import co.brangcol.shared.web.PageResponse;

@Component
public class OrdenCompraMapper {

	private final CompraMapper compraMapper;

	public OrdenCompraMapper(CompraMapper compraMapper) {
		this.compraMapper = compraMapper;
	}

	public NuevaOrden aNueva(OrdenRequest r) {
		List<NuevaLineaOrden> lineas = null;
		if (r.lineas() != null) {
			lineas = new ArrayList<>();
			for (LineaOrdenRequest l : r.lineas()) {
				lineas.add(new NuevaLineaOrden(l.item(), l.presentacion(), l.cantidad(), l.costo()));
			}
		}
		return new NuevaOrden(r.tipo(), r.proveedor(), r.entrega(), r.bodega(), r.condiciones(), r.observaciones(), lineas);
	}

	public NuevaRecepcion aRecepcion(RecepcionRequest r) {
		List<LineaRecepcion> lineas = null;
		if (r.lineas() != null) {
			lineas = new ArrayList<>();
			for (LineaRecepcionRequest l : r.lineas()) {
				lineas.add(new LineaRecepcion(l.orden() == null ? 0 : l.orden(), l.cantidad()));
			}
		}
		return new NuevaRecepcion(r.bodega(), r.fecha(), r.observacion(), lineas);
	}

	public PageResponse<OrdenResumenResponse> aPagina(Pagina<OrdenResumen> pagina, int numero, int tamano) {
		List<OrdenResumenResponse> items = new ArrayList<>();
		for (OrdenResumen o : pagina.items()) {
			items.add(new OrdenResumenResponse(o.codigo(), o.numero(), o.tipo(), o.fecha(), o.entrega(), o.proveedor(), o.estado(),
					o.total()));
		}
		int paginas = (int) ((pagina.total() + tamano - 1) / tamano);
		return new PageResponse<>(items, numero, tamano, pagina.total(), paginas);
	}

	public OrdenResponse aRespuesta(Orden orden) {
		OrdenEncabezado e = orden.encabezado();
		List<LineaOrdenResponse> lineas = new ArrayList<>();
		for (LineaOrden l : orden.lineas()) {
			lineas.add(new LineaOrdenResponse(l.orden(), l.item(), l.presentacion(), l.descripcion(), l.cantidad(), l.unidad(),
					l.costo(), l.impuestoPorcentaje(), l.subtotal(), l.impuesto(), l.total(), l.comprada()));
		}
		return new OrdenResponse(e.codigo(), e.numero(), e.tipo(), e.revision(), e.fecha(), e.entrega(), e.proveedorCodigo(),
				e.proveedor(), e.proveedorDocumento(), e.proveedorDireccion(), e.proveedorTelefono(), e.proveedorCorreo(),
				e.bodegaCodigo(), e.bodega(), e.estado(), e.subtotal(), e.impuesto(), e.total(), e.condiciones(),
				e.observaciones(), e.motivoAnulacion(), lineas, compraMapper.aResumenes(orden.compras()));
	}

}
