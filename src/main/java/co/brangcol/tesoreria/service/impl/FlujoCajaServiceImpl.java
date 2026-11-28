package co.brangcol.tesoreria.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;
import co.brangcol.tesoreria.model.FlujoCaja;
import co.brangcol.tesoreria.model.LineaFlujo;
import co.brangcol.tesoreria.repository.FlujoCajaRepository;
import co.brangcol.tesoreria.service.FlujoCajaService;

// Flujo de caja: saldo al empezar, lo que entro y salio por concepto (sin traslados) y saldo al terminar
@Service
public class FlujoCajaServiceImpl implements FlujoCajaService {

	private static final int MAXIMO_DIAS = 366;

	private final FlujoCajaRepository flujoRepository;

	private final VerificadorPermisos permisos;

	public FlujoCajaServiceImpl(FlujoCajaRepository flujoRepository, VerificadorPermisos permisos) {
		this.flujoRepository = flujoRepository;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public FlujoCaja calcular(LocalDate desde, LocalDate hasta) {
		permisos.exigir("tesoreria:movimiento:consultar");
		if (desde.isAfter(hasta)) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "La fecha inicial es posterior a la final");
		}
		if (desde.plusDays(MAXIMO_DIAS).isBefore(hasta)) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Consulte máximo un año a la vez");
		}
		List<LineaFlujo> lineas = flujoRepository.lineas(desde, hasta);
		BigDecimal entradas = BigDecimal.ZERO;
		BigDecimal salidas = BigDecimal.ZERO;
		for (LineaFlujo l : lineas) {
			if ("ENTRADA".equals(l.sentido())) {
				entradas = entradas.add(l.valor());
			} else {
				salidas = salidas.add(l.valor());
			}
		}
		BigDecimal inicial = flujoRepository.saldoAntes(desde);
		BigDecimal fin = flujoRepository.saldoAntes(hasta.plusDays(1));
		return new FlujoCaja(desde, hasta, inicial, entradas, salidas, fin, lineas, flujoRepository.resumen(desde, hasta));
	}

}
