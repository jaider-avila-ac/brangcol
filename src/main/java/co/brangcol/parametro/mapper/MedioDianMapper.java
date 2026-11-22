package co.brangcol.parametro.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.parametro.dto.MedioDianResponse;
import co.brangcol.parametro.model.MedioDian;

@Component
public class MedioDianMapper {

	public List<MedioDianResponse> aRespuestas(List<MedioDian> medios) {
		List<MedioDianResponse> respuestas = new ArrayList<>();
		for (MedioDian m : medios) {
			respuestas.add(new MedioDianResponse(m.codigo(), m.nombre(), m.esEfectivo()));
		}
		return respuestas;
	}

}
