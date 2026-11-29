package co.brangcol.producto.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.producto.dto.CalculoMedidaRequest;
import co.brangcol.producto.dto.MedidaProductoRequest;
import co.brangcol.producto.dto.MedidaProductoResponse;
import co.brangcol.producto.model.CalculoMedida;
import co.brangcol.producto.model.MedidaProducto;

@Component
public class MedidaProductoMapper {

	public MedidaProducto aMedida(MedidaProductoRequest r) {
		return new MedidaProducto(r.formaCobro(), r.anchoFijo(), r.valorCm2(), r.valorCm2Minimo(),
				r.factoresPrecio() == null ? List.of() : r.factoresPrecio(), null);
	}

	public MedidaProductoResponse aRespuesta(MedidaProducto m) {
		return new MedidaProductoResponse(m.formaCobro(), m.anchoFijo(), m.valorCm2(), m.valorCm2Minimo(), m.factoresPrecio(),
				m.costoUnidad());
	}

	public CalculoMedida aCalculo(CalculoMedidaRequest r) {
		return new CalculoMedida(r.item(), r.ancho(), r.alto(), r.valorCm2());
	}

}
