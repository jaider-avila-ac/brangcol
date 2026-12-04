package co.brangcol.ventas.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.ventas.dto.MaterialPendienteResponse;
import co.brangcol.ventas.dto.MaterialSalidaResponse;
import co.brangcol.ventas.dto.MaterialVentaResponse;
import co.brangcol.ventas.model.MaterialPendiente;
import co.brangcol.ventas.model.MaterialSalida;
import co.brangcol.ventas.model.MaterialVenta;

@Component
public class MaterialVentaMapper {

	public MaterialVentaResponse aRespuesta(MaterialVenta m) {
		List<MaterialSalidaResponse> materiales = new ArrayList<>();
		for (MaterialSalida s : m.materiales()) {
			materiales.add(new MaterialSalidaResponse(s.material(), s.cantidad(), s.unidad(), s.origen()));
		}
		return new MaterialVentaResponse(m.orden(), m.estado(), materiales);
	}

	public MaterialPendienteResponse aRespuesta(MaterialPendiente p) {
		return new MaterialPendienteResponse(p.venta(), p.numero(), p.fecha(), p.cliente(), p.orden(), p.descripcion(), p.item());
	}

}
