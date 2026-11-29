package co.brangcol.compras.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.compras.dto.CompraRequest;
import co.brangcol.compras.dto.CompraResponse;
import co.brangcol.compras.dto.CompraResumenResponse;
import co.brangcol.compras.dto.CostoCompraResponse;
import co.brangcol.compras.dto.CuentaCompraResponse;
import co.brangcol.compras.dto.DevolucionCompraResponse;
import co.brangcol.compras.dto.DevolucionRequest;
import co.brangcol.compras.dto.LineaCompraRequest;
import co.brangcol.compras.dto.LineaCompraResponse;
import co.brangcol.compras.dto.LineaDevolucionRequest;
import co.brangcol.compras.dto.PagoCompraResponse;
import co.brangcol.compras.dto.PrecioVentaRequest;
import co.brangcol.compras.dto.RecepcionCompraResponse;
import co.brangcol.compras.model.Compra;
import co.brangcol.compras.model.CompraEncabezado;
import co.brangcol.compras.model.CompraResumen;
import co.brangcol.compras.model.CostoCompra;
import co.brangcol.compras.model.CuentaCompra;
import co.brangcol.compras.model.DevolucionCompra;
import co.brangcol.compras.model.LineaCompra;
import co.brangcol.compras.model.LineaDevolucion;
import co.brangcol.compras.model.NuevaCompra;
import co.brangcol.compras.model.NuevaLineaCompra;
import co.brangcol.compras.model.Pagina;
import co.brangcol.compras.model.PagoCompra;
import co.brangcol.compras.model.PrecioVenta;
import co.brangcol.compras.model.RecepcionCompra;
import co.brangcol.shared.web.PageResponse;

@Component
public class CompraMapper {

	public NuevaCompra aNueva(CompraRequest r) {
		List<NuevaLineaCompra> lineas = null;
		if (r.lineas() != null) {
			lineas = new ArrayList<>();
			for (LineaCompraRequest l : r.lineas()) {
				lineas.add(new NuevaLineaCompra(l.item(), l.presentacion(), l.cantidad(), l.costo(), l.concepto(),
						l.descripcion(), l.valor(), l.impuesto(), l.ordenLinea(), l.contenido()));
			}
		}
		List<PrecioVenta> precios = new ArrayList<>();
		if (r.precios() != null) {
			for (PrecioVentaRequest p : r.precios()) {
				precios.add(new PrecioVenta(p.item(), p.precio()));
			}
		}
		return new NuevaCompra(r.proveedor(), r.factura(), r.fecha(), r.bodega(), r.formaPago(), r.vencimiento(),
				r.observaciones(), r.cuenta(), r.medio(), r.referencia(), r.abono(), lineas, precios, r.recibida(), r.orden());
	}

	public List<LineaDevolucion> aLineasDevolucion(DevolucionRequest r) {
		List<LineaDevolucion> lineas = new ArrayList<>();
		if (r.lineas() == null) {
			return lineas;
		}
		for (LineaDevolucionRequest l : r.lineas()) {
			lineas.add(new LineaDevolucion(l.orden() == null ? 0 : l.orden(), l.cantidad()));
		}
		return lineas;
	}

	public CompraResumenResponse aResumen(CompraResumen c) {
		return new CompraResumenResponse(c.codigo(), c.numero(), c.fecha(), c.proveedor(), c.facturaProveedor(),
				c.formaPago(), c.vencimiento(), c.estado(), c.estadoPago(), c.estadoRecepcion(), c.total(), c.saldo());
	}

	public List<CompraResumenResponse> aResumenes(List<CompraResumen> compras) {
		List<CompraResumenResponse> respuestas = new ArrayList<>();
		for (CompraResumen c : compras) {
			respuestas.add(aResumen(c));
		}
		return respuestas;
	}

	public PageResponse<CompraResumenResponse> aPagina(Pagina<CompraResumen> pagina, int numero, int tamano) {
		int paginas = (int) ((pagina.total() + tamano - 1) / tamano);
		return new PageResponse<>(aResumenes(pagina.items()), numero, tamano, pagina.total(), paginas);
	}

	public CompraResponse aRespuesta(Compra compra) {
		CompraEncabezado e = compra.encabezado();
		List<LineaCompraResponse> lineas = new ArrayList<>();
		for (LineaCompra l : compra.lineas()) {
			lineas.add(new LineaCompraResponse(l.orden(), l.item(), l.concepto(), l.descripcion(), l.cantidad(),
					l.unidad(), l.costo(), l.impuestoPorcentaje(), l.subtotal(), l.impuesto(), l.total(), l.devuelta(),
					l.recibida(), l.contenido(), l.unidadBase()));
		}
		List<PagoCompraResponse> pagos = new ArrayList<>();
		for (PagoCompra p : compra.pagos()) {
			pagos.add(new PagoCompraResponse(p.egreso(), p.numero(), p.fecha(), p.origen(), p.cuenta(), p.medio(),
					p.valor()));
		}
		List<DevolucionCompraResponse> devoluciones = new ArrayList<>();
		for (DevolucionCompra d : compra.devoluciones()) {
			devoluciones.add(new DevolucionCompraResponse(d.codigo(), d.fecha(), d.motivo(), d.total()));
		}
		List<CuentaCompraResponse> cuentas = new ArrayList<>();
		for (CuentaCompra c : compra.cuentas()) {
			cuentas.add(new CuentaCompraResponse(c.cuenta(), c.nombre(), c.debito(), c.credito(), c.detalle()));
		}
		return new CompraResponse(e.codigo(), e.numero(), e.fecha(), e.proveedorCodigo(), e.proveedor(),
				e.proveedorGeneral(), e.facturaProveedor(), e.bodega(), e.formaPago(), e.vencimiento(), e.estado(),
				e.estadoPago(), e.subtotal(), e.impuesto(), e.retencion(), e.total(), e.pagado(), e.saldo(),
				e.observaciones(), e.motivoAnulacion(), e.estadoRecepcion(), e.ordenCodigo(), e.ordenNumero(), lineas, pagos,
				devoluciones, cuentas, aRecepciones(compra.recepciones()));
	}

	public List<RecepcionCompraResponse> aRecepciones(List<RecepcionCompra> recepciones) {
		List<RecepcionCompraResponse> respuestas = new ArrayList<>();
		for (RecepcionCompra r : recepciones) {
			respuestas.add(new RecepcionCompraResponse(r.codigo(), r.numero(), r.fecha(), r.bodega(), r.estado(),
					r.motivoAnulacion(), r.recibidoPor(), r.detalle()));
		}
		return respuestas;
	}

	public CostoCompraResponse aCosto(CostoCompra c) {
		return new CostoCompraResponse(c.costoProveedor(), c.fechaProveedor(), c.ultimoCosto(), c.costoPromedio(),
				c.precioVenta());
	}

}
