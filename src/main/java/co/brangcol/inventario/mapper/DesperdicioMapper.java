package co.brangcol.inventario.mapper;

import org.springframework.stereotype.Component;

import co.brangcol.inventario.dto.DesperdicioRequest;
import co.brangcol.inventario.dto.DesperdicioResponse;
import co.brangcol.inventario.model.Desperdicio;
import co.brangcol.inventario.model.NuevoDesperdicio;

@Component
public class DesperdicioMapper {

	public NuevoDesperdicio aNuevo(DesperdicioRequest r) {
		return new NuevoDesperdicio(r.item(), r.cantidad(), r.en(), r.bodega(), r.motivo(), r.fecha(), r.causa(), r.venta(), r.linea());
	}

	public DesperdicioResponse aRespuesta(Desperdicio d) {
		return new DesperdicioResponse(d.codigo(), d.fecha(), d.material(), d.unidad(), d.cantidad(), d.cantidadEscrita(),
				d.unidadEscrita(), d.costo(), d.motivo(), d.estado(), d.bodega(), d.causa(), d.porcentaje(), d.venta(), d.trabajo());
	}

}
