package co.brangcol.producto.mapper;

import org.springframework.stereotype.Component;

import co.brangcol.producto.dto.AcabadoRequest;
import co.brangcol.producto.dto.AcabadoResponse;
import co.brangcol.producto.dto.CalculoMedidaRequest;
import co.brangcol.producto.dto.MedidaProductoRequest;
import co.brangcol.producto.dto.MedidaProductoResponse;
import co.brangcol.producto.model.Acabado;
import co.brangcol.producto.model.CalculoMedida;
import co.brangcol.producto.model.DatosAcabado;
import co.brangcol.producto.model.MedidaProducto;

@Component
public class MedidaProductoMapper {

	public MedidaProducto aMedida(MedidaProductoRequest r) {
		return new MedidaProducto(r.formaCobro(), r.anchoRollo(), r.valorCm2(),
				Boolean.TRUE.equals(r.usaMultiplicadores()), null);
	}

	public MedidaProductoResponse aRespuesta(MedidaProducto m) {
		return new MedidaProductoResponse(m.formaCobro(), m.anchoRollo(), m.valorCm2(), m.usaMultiplicadores(),
				m.costoUnidad());
	}

	public DatosAcabado aAcabado(AcabadoRequest r) {
		return new DatosAcabado(r.nombre(), r.valorCm2(), r.material(), r.activo() == null || r.activo());
	}

	public AcabadoResponse aRespuesta(Acabado a) {
		return new AcabadoResponse(a.codigo(), a.nombre(), a.valorCm2(), a.material(), a.materialNombre(), a.activo());
	}

	public CalculoMedida aCalculo(CalculoMedidaRequest r) {
		return new CalculoMedida(r.item(), r.ancho(), r.alto(), r.acabado(), r.valorCm2());
	}

}
