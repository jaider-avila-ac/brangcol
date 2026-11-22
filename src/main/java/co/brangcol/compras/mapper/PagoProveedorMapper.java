package co.brangcol.compras.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.compras.dto.AbonoRequest;
import co.brangcol.compras.dto.PagoProveedorResponse;
import co.brangcol.compras.dto.PagoRequest;
import co.brangcol.compras.model.AbonoCompra;
import co.brangcol.compras.model.NuevoPago;
import co.brangcol.compras.model.Pagina;
import co.brangcol.compras.model.PagoProveedor;
import co.brangcol.shared.web.PageResponse;

@Component
public class PagoProveedorMapper {

	public NuevoPago aNuevo(PagoRequest r) {
		List<AbonoCompra> abonos = new ArrayList<>();
		if (r.compras() != null) {
			for (AbonoRequest a : r.compras()) {
				abonos.add(new AbonoCompra(a.compra(), a.valor()));
			}
		}
		return new NuevoPago(r.proveedor(), r.valor(), r.cuenta(), r.medio(), r.referencia(),
				Boolean.TRUE.equals(r.anticipo()), abonos);
	}

	public PagoProveedorResponse aRespuesta(PagoProveedor p) {
		return new PagoProveedorResponse(p.codigo(), p.numero(), p.fecha(), p.tipo(), p.proveedor(), p.cuenta(),
				p.medio(), p.valor(), p.estado());
	}

	public PageResponse<PagoProveedorResponse> aPagina(Pagina<PagoProveedor> pagina, int numero, int tamano) {
		List<PagoProveedorResponse> contenido = new ArrayList<>();
		for (PagoProveedor p : pagina.items()) {
			contenido.add(aRespuesta(p));
		}
		int paginas = (int) ((pagina.total() + tamano - 1) / tamano);
		return new PageResponse<>(contenido, numero, tamano, pagina.total(), paginas);
	}

}
