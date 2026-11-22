package co.brangcol.compras.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.compras.dto.CompraProductoResponse;
import co.brangcol.compras.model.CompraDeProducto;

@Component
public class HistorialCompraMapper {

	public List<CompraProductoResponse> aRespuestas(List<CompraDeProducto> compras) {
		List<CompraProductoResponse> respuestas = new ArrayList<>();
		for (CompraDeProducto c : compras) {
			respuestas.add(new CompraProductoResponse(c.compra(), c.numero(), c.fecha(), c.proveedor(), c.cantidad(),
					c.unidad(), c.costoUnidad(), c.costoBase(), c.estado()));
		}
		return respuestas;
	}

}
