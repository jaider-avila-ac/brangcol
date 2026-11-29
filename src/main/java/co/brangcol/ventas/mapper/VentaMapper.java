package co.brangcol.ventas.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.shared.web.PageResponse;
import co.brangcol.ventas.dto.LineaRequest;
import co.brangcol.ventas.dto.LineaVentaResponse;
import co.brangcol.ventas.dto.MaterialLineaResponse;
import co.brangcol.ventas.dto.MaterialUsadoRequest;
import co.brangcol.ventas.dto.MedidaLineaResponse;
import co.brangcol.ventas.dto.NotaVentaResponse;
import co.brangcol.ventas.dto.PagoVentaRequest;
import co.brangcol.ventas.dto.PagoVentaResponse;
import co.brangcol.ventas.dto.VendedorResponse;
import co.brangcol.ventas.dto.VentaRequest;
import co.brangcol.ventas.dto.VentaResponse;
import co.brangcol.ventas.dto.VentaResumenResponse;
import co.brangcol.ventas.model.LineaVenta;
import co.brangcol.ventas.model.MaterialLinea;
import co.brangcol.ventas.model.MaterialUsado;
import co.brangcol.ventas.model.MedidaLinea;
import co.brangcol.ventas.model.NotaVenta;
import co.brangcol.ventas.model.NuevaLinea;
import co.brangcol.ventas.model.NuevaVenta;
import co.brangcol.ventas.model.NuevoPagoVenta;
import co.brangcol.ventas.model.Pagina;
import co.brangcol.ventas.model.PagoVenta;
import co.brangcol.ventas.model.Vendedor;
import co.brangcol.ventas.model.Venta;
import co.brangcol.ventas.model.VentaEncabezado;
import co.brangcol.ventas.model.VentaResumen;

@Component
public class VentaMapper {

	public NuevaVenta aNueva(VentaRequest r) {
		List<NuevoPagoVenta> pagos = new ArrayList<>();
		if (r.pagos() != null) {
			for (PagoVentaRequest p : r.pagos()) {
				pagos.add(new NuevoPagoVenta(p.medio(), p.cuenta(), p.valor(), p.referencia()));
			}
		}
		return new NuevaVenta(r.cliente(), r.clase(), r.formaPago(), r.vencimiento(), r.bodega(), r.vendedor(),
				r.cotizacion(), r.observaciones(), aLineas(r.lineas()), pagos, r.autorizacion());
	}

	public List<NuevaLinea> aLineas(List<LineaRequest> lineas) {
		if (lineas == null) {
			return null;
		}
		List<NuevaLinea> nuevas = new ArrayList<>();
		for (LineaRequest l : lineas) {
			List<MaterialUsado> materiales = new ArrayList<>();
			if (l.materiales() != null) {
				for (MaterialUsadoRequest m : l.materiales()) {
					materiales.add(new MaterialUsado(m.item(), m.cantidad(), m.en()));
				}
			}
			nuevas.add(new NuevaLinea(l.item(), l.presentacion(), l.cantidad(), l.precio(), l.descuento(),
					l.descripcion(), l.impuesto(), l.cotizacionLinea(), l.ancho(), l.alto(), l.acabado(), materiales));
		}
		return nuevas;
	}

	public MedidaLineaResponse aMedida(MedidaLinea m) {
		if (m == null) {
			return null;
		}
		List<MaterialLineaResponse> materiales = new ArrayList<>();
		for (MaterialLinea x : m.materiales()) {
			materiales.add(new MaterialLineaResponse(x.item(), x.nombre(), x.cantidad(), x.unidad(), x.origen()));
		}
		return new MedidaLineaResponse(m.ancho(), m.alto(), m.acabado(), m.acabadoNombre(), materiales);
	}

	public VentaResumenResponse aResumen(VentaResumen v) {
		return new VentaResumenResponse(v.codigo(), v.numero(), v.clase(), v.fecha(), v.cliente(), v.vendedor(),
				v.formaPago(), v.vencimiento(), v.estado(), v.estadoPago(), v.total(), v.saldo());
	}

	public List<VentaResumenResponse> aResumenes(List<VentaResumen> ventas) {
		List<VentaResumenResponse> respuestas = new ArrayList<>();
		for (VentaResumen v : ventas) {
			respuestas.add(aResumen(v));
		}
		return respuestas;
	}

	public PageResponse<VentaResumenResponse> aPagina(Pagina<VentaResumen> pagina, int numero, int tamano) {
		int paginas = (int) ((pagina.total() + tamano - 1) / tamano);
		return new PageResponse<>(aResumenes(pagina.items()), numero, tamano, pagina.total(), paginas);
	}

	public VentaResponse aRespuesta(Venta venta) {
		VentaEncabezado e = venta.encabezado();
		List<LineaVentaResponse> lineas = new ArrayList<>();
		for (LineaVenta l : venta.lineas()) {
			lineas.add(new LineaVentaResponse(l.orden(), l.item(), l.descripcion(), l.cantidad(), l.unidad(), l.precio(),
					l.descuentoPorcentaje(), l.impuestoPorcentaje(), l.subtotal(), l.descuento(), l.impuesto(),
					l.total(), aMedida(l.medida())));
		}
		List<PagoVentaResponse> pagos = new ArrayList<>();
		for (PagoVenta p : venta.pagos()) {
			pagos.add(new PagoVentaResponse(p.origen(), p.numero(), p.fecha(), p.medio(), p.cuenta(), p.referencia(),
					p.valor()));
		}
		List<NotaVentaResponse> notas = new ArrayList<>();
		for (NotaVenta n : venta.notas()) {
			notas.add(new NotaVentaResponse(n.codigo(), n.numero(), n.tipo(), n.fecha(), n.motivo(), n.total()));
		}
		return new VentaResponse(e.codigo(), e.numero(), e.clase(), e.fecha(), e.emitidaEn(), e.clienteCodigo(),
				e.cliente(), e.clienteDocumento(), e.clienteDireccion(), e.clienteMunicipio(), e.clienteTelefono(),
				e.clienteCorreo(), e.consumidorFinal(), e.vendedor(), e.bodega(), e.cotizacion(), e.cotizacionNumero(),
				e.formaPago(), e.vencimiento(), e.estado(), e.estadoPago(), e.subtotal(), e.descuento(), e.impuesto(),
				e.total(), e.pagado(), e.saldo(), e.observaciones(), e.motivoAnulacion(), lineas, pagos, notas);
	}

	public List<VendedorResponse> aVendedores(List<Vendedor> vendedores) {
		List<VendedorResponse> respuestas = new ArrayList<>();
		for (Vendedor v : vendedores) {
			respuestas.add(new VendedorResponse(v.codigo(), v.nombre()));
		}
		return respuestas;
	}

}
