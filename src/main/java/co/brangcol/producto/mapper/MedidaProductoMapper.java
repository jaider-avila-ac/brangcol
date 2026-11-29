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
		return new MedidaProducto(r.formaCobro(), r.anchoRollo(), r.valorCm2(),
				r.multiplicadores() == null ? List.of() : r.multiplicadores(), null);
	}

	public MedidaProductoResponse aRespuesta(MedidaProducto m) {
		return new MedidaProductoResponse(m.formaCobro(), m.anchoRollo(), m.valorCm2(), m.multiplicadores(),
				m.costoUnidad());
	}

	public CalculoMedida aCalculo(CalculoMedidaRequest r) {
		return new CalculoMedida(r.item(), r.ancho(), r.alto(), r.valorCm2());
	}

}
