package co.brangcol.contabilidad.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.contabilidad.dto.CuentaContableResponse;
import co.brangcol.contabilidad.model.CuentaContable;

@Component
public class CuentaContableMapper {

	public List<CuentaContableResponse> aRespuestas(List<CuentaContable> cuentas) {
		List<CuentaContableResponse> respuestas = new ArrayList<>();
		for (CuentaContable c : cuentas) {
			respuestas.add(new CuentaContableResponse(c.codigo(), c.nombre()));
		}
		return respuestas;
	}

}
