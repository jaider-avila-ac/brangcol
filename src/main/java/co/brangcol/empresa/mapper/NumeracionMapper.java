package co.brangcol.empresa.mapper;

import org.springframework.stereotype.Component;

import co.brangcol.empresa.dto.NumeracionRequest;
import co.brangcol.empresa.dto.NumeracionResponse;
import co.brangcol.empresa.model.CambioNumeracion;
import co.brangcol.empresa.model.Numeracion;

@Component
public class NumeracionMapper {

	public CambioNumeracion aCambio(NumeracionRequest r) {
		return new CambioNumeracion(r.prefijo(), r.siguiente(), r.digitos());
	}

	public NumeracionResponse aRespuesta(Numeracion n) {
		return new NumeracionResponse(n.codigo(), n.tipo(), n.tipoNombre(), n.nombre(), n.prefijo(), n.siguiente(),
				n.digitos(), n.ejemplo(), n.conResolucion(), n.activa());
	}

}
