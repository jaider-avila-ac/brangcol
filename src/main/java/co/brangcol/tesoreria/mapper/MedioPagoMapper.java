package co.brangcol.tesoreria.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.shared.texto.Textos;
import co.brangcol.tesoreria.dto.MedioPagoRequest;
import co.brangcol.tesoreria.dto.MedioPagoResponse;
import co.brangcol.tesoreria.model.DatosMedioPago;
import co.brangcol.tesoreria.model.MedioPago;

@Component
public class MedioPagoMapper {

	public DatosMedioPago aDatos(MedioPagoRequest r) {
		return new DatosMedioPago(r.nombre() == null ? null : r.nombre().trim(), Textos.vacioANulo(r.medioDian()),
				Textos.vacioANulo(r.cuenta()), Boolean.TRUE.equals(r.requiereReferencia()), r.activo());
	}

	public List<MedioPagoResponse> aRespuestas(List<MedioPago> medios) {
		List<MedioPagoResponse> respuestas = new ArrayList<>();
		for (MedioPago m : medios) {
			respuestas.add(new MedioPagoResponse(m.codigo(), m.nombre(), m.medioDian(), m.medioDianNombre(),
					m.esEfectivo(), m.cuenta(), m.cuentaNombre(), m.requiereReferencia(), m.activo()));
		}
		return respuestas;
	}

}
