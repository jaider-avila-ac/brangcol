package co.brangcol.reporte.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.reporte.model.Tablero;
import co.brangcol.reporte.repository.TableroRepository;
import co.brangcol.reporte.service.TableroService;
import co.brangcol.shared.permiso.VerificadorPermisos;

// Tablero de inicio: hoy, el mes, las ultimas semanas y meses y el estado de hoy
@Service
public class TableroServiceImpl implements TableroService {

	private final TableroRepository tableroRepository;

	private final VerificadorPermisos permisos;

	public TableroServiceImpl(TableroRepository tableroRepository, VerificadorPermisos permisos) {
		this.tableroRepository = tableroRepository;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public Tablero tablero() {
		permisos.exigir("reportes:general:consultar");
		LocalDate hoy = LocalDate.now();
		LocalDate inicioMes = hoy.withDayOfMonth(1);
		BigDecimal[] ventasHoy = tableroRepository.ventasDe(hoy);
		BigDecimal[] mes = tableroRepository.mes(inicioMes, hoy);
		return new Tablero(ventasHoy[0], ventasHoy[1].longValue(), mes[0], mes[1], mes[2], mes[3], tableroRepository.estado(),
				tableroRepository.semanas(), tableroRepository.meses(), tableroRepository.gastos(inicioMes, hoy),
				tableroRepository.productos(inicioMes, hoy));
	}

}
