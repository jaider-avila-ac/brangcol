package co.brangcol.tesoreria.mapper;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.shared.texto.Textos;
import co.brangcol.tesoreria.dto.CajaRequest;
import co.brangcol.tesoreria.dto.CajaResponse;
import co.brangcol.tesoreria.model.Caja;
import co.brangcol.tesoreria.model.DatosCaja;

@Component
public class CajaMapper {

	public DatosCaja aDatos(CajaRequest r) {
		return new DatosCaja(Textos.vacioANulo(r.tipo()), r.nombre() == null ? null : r.nombre().trim(), r.activa(),
				Textos.vacioANulo(r.banco()), Textos.vacioANulo(r.numeroCuenta()), Textos.vacioANulo(r.tipoCuenta()),
				r.montoFondo());
	}

	public List<CajaResponse> aRespuestas(List<Caja> cajas) {
		List<CajaResponse> respuestas = new ArrayList<>();
		for (Caja c : cajas) {
			respuestas.add(new CajaResponse(c.codigo(), c.tipo(), c.nombre(), c.activa(), c.saldo(), c.banco(),
					c.numeroCuenta(), c.tipoCuenta(), c.montoFondo(), c.turnoAbierto()));
		}
		return respuestas;
	}

}
