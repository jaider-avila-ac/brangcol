package co.brangcol.tesoreria.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.shared.texto.Textos;
import co.brangcol.tesoreria.dto.ConceptoRequest;
import co.brangcol.tesoreria.dto.ConceptoResponse;
import co.brangcol.tesoreria.model.Concepto;
import co.brangcol.tesoreria.model.DatosConcepto;

@Component
public class ConceptoMapper {

	public DatosConcepto aDatos(ConceptoRequest r) {
		return new DatosConcepto(r.nombre() == null ? null : r.nombre().trim(), Textos.vacioANulo(r.tipo()),
				Textos.vacioANulo(r.padre()), Boolean.TRUE.equals(r.esAgrupador()), Textos.vacioANulo(r.cuentaContable()),
				r.activo());
	}

	public List<ConceptoResponse> aRespuestas(List<Concepto> conceptos) {
		List<ConceptoResponse> respuestas = new ArrayList<>();
		for (Concepto c : conceptos) {
			respuestas.add(new ConceptoResponse(c.codigo(), c.nombre(), c.tipo(), c.padre(), c.padreNombre(),
					c.esAgrupador(), c.cuentaContable(), c.cuentaContableNombre(), c.sistema(), c.activo()));
		}
		return respuestas;
	}

}
