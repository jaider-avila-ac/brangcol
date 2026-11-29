package co.brangcol.ventas.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.shared.web.PageResponse;
import co.brangcol.ventas.dto.CotizacionRequest;
import co.brangcol.ventas.dto.CotizacionResponse;
import co.brangcol.ventas.dto.CotizacionResumenResponse;
import co.brangcol.ventas.dto.LineaCotizacionResponse;
import co.brangcol.ventas.dto.RevisionCotizacionResponse;
import co.brangcol.ventas.model.Cotizacion;
import co.brangcol.ventas.model.CotizacionEncabezado;
import co.brangcol.ventas.model.CotizacionResumen;
import co.brangcol.ventas.model.LineaCotizacion;
import co.brangcol.ventas.model.NuevaCotizacion;
import co.brangcol.ventas.model.Pagina;
import co.brangcol.ventas.model.RevisionCotizacion;
import tools.jackson.databind.json.JsonMapper;

@Component
public class CotizacionMapper {

	private final VentaMapper ventaMapper;

	private final JsonMapper jsonMapper;

	public CotizacionMapper(VentaMapper ventaMapper, JsonMapper jsonMapper) {
		this.ventaMapper = ventaMapper;
		this.jsonMapper = jsonMapper;
	}

	public NuevaCotizacion aNueva(CotizacionRequest r) {
		return new NuevaCotizacion(r.cliente(), r.vendedor(), r.vigencia(), r.mostrarTotal(), r.condiciones(),
				r.observaciones(), ventaMapper.aLineas(r.lineas()), r.autorizacion());
	}

	public PageResponse<CotizacionResumenResponse> aPagina(Pagina<CotizacionResumen> pagina, int numero, int tamano) {
		List<CotizacionResumenResponse> items = new ArrayList<>();
		for (CotizacionResumen c : pagina.items()) {
			items.add(new CotizacionResumenResponse(c.codigo(), c.numero(), c.revision(), c.fecha(), c.venceEn(),
					c.cliente(), c.vendedor(), c.estado(), c.total()));
		}
		int paginas = (int) ((pagina.total() + tamano - 1) / tamano);
		return new PageResponse<>(items, numero, tamano, pagina.total(), paginas);
	}

	public CotizacionResponse aRespuesta(Cotizacion cotizacion) {
		CotizacionEncabezado e = cotizacion.encabezado();
		List<LineaCotizacionResponse> lineas = new ArrayList<>();
		for (LineaCotizacion l : cotizacion.lineas()) {
			lineas.add(new LineaCotizacionResponse(l.orden(), l.item(), l.presentacion(), l.descripcion(), l.cantidad(),
					l.unidad(), l.precio(), l.descuentoPorcentaje(), l.impuesto(), l.impuestoPorcentaje(), l.subtotal(),
					l.descuento(), l.valorImpuesto(), l.total(), l.facturada(), ventaMapper.aMedida(l.medida())));
		}
		List<RevisionCotizacionResponse> revisiones = new ArrayList<>();
		for (RevisionCotizacion r : cotizacion.revisiones()) {
			revisiones.add(new RevisionCotizacionResponse(r.revision(), r.creadaEn(), jsonMapper.readTree(r.datos())));
		}
		return new CotizacionResponse(e.codigo(), e.numero(), e.revision(), e.fecha(), e.vigencia(), e.venceEn(),
				e.clienteCodigo(), e.cliente(), e.clienteDocumento(), e.clienteDireccion(), e.clienteTelefono(),
				e.clienteCorreo(), e.vendedorCodigo(), e.vendedor(), e.estado(), e.mostrarTotal(), e.subtotal(),
				e.descuento(), e.impuesto(), e.total(), e.condiciones(), e.observaciones(), e.motivoAnulacion(), lineas,
				revisiones, ventaMapper.aResumenes(cotizacion.facturas()));
	}

}
