package co.brangcol.reporte.service.impl;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import co.brangcol.reporte.model.Columna;
import co.brangcol.reporte.model.DefinicionReporte;
import co.brangcol.reporte.model.Tabla;
import co.brangcol.reporte.repository.ReporteRepository;
import co.brangcol.reporte.service.ReporteService;
import co.brangcol.shared.error.NegocioException;
import co.brangcol.shared.permiso.VerificadorPermisos;

@Service
public class ReporteServiceImpl implements ReporteService {

	private static final int MAXIMO_DIAS = 366;

	private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("d 'de' MMMM 'de' yyyy", Locale.of("es", "CO"));

	private final CatalogoReportes catalogo;

	private final ReporteRepository reporteRepository;

	private final ExcelReporte excelReporte;

	private final VerificadorPermisos permisos;

	public ReporteServiceImpl(CatalogoReportes catalogo, ReporteRepository reporteRepository, ExcelReporte excelReporte,
			VerificadorPermisos permisos) {
		this.catalogo = catalogo;
		this.reporteRepository = reporteRepository;
		this.excelReporte = excelReporte;
		this.permisos = permisos;
	}

	@Override
	@Transactional(readOnly = true)
	public List<DefinicionReporte> disponibles() {
		permisos.exigir("reportes:general:consultar");
		return catalogo.todos();
	}

	@Override
	@Transactional(readOnly = true)
	public Tabla generar(String nombre, LocalDate desde, LocalDate hasta) {
		permisos.exigir("reportes:general:consultar");
		DefinicionReporte definicion = catalogo.buscar(nombre);
		if (definicion == null) {
			throw new NegocioException(HttpStatus.NOT_FOUND, "Ese informe no existe");
		}
		LocalDate hoy = LocalDate.now();
		LocalDate inicio = desde == null ? hoy.withDayOfMonth(1) : desde;
		LocalDate fin = hasta == null ? hoy : hasta;
		if (inicio.isAfter(fin)) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "La fecha inicial es posterior a la final");
		}
		if (inicio.plusDays(MAXIMO_DIAS).isBefore(fin)) {
			throw new NegocioException(HttpStatus.BAD_REQUEST, "Consulte máximo un año a la vez");
		}
		List<Map<String, Object>> filas = reporteRepository.filas(definicion, inicio, fin);
		String subtitulo = definicion.conFechas() ? "Del " + FORMATO.format(inicio) + " al " + FORMATO.format(fin)
				: "Al " + FORMATO.format(hoy);
		return new Tabla(definicion.nombre(), definicion.titulo(), subtitulo, definicion.conFechas() ? inicio : null,
				definicion.conFechas() ? fin : null, definicion.columnas(), filas,
				definicion.sumar() ? totales(definicion.columnas(), filas) : null);
	}

	@Override
	@Transactional(readOnly = true)
	public byte[] excel(String nombre, LocalDate desde, LocalDate hasta) {
		return excelReporte.escribir(generar(nombre, desde, hasta));
	}

	// Suma las columnas de dinero y conteo; la primera columna dice "Total"
	private Map<String, Object> totales(List<Columna> columnas, List<Map<String, Object>> filas) {
		Map<String, Object> totales = new LinkedHashMap<>();
		for (Columna c : columnas) {
			if ("DINERO".equals(c.tipo()) || "ENTERO".equals(c.tipo())) {
				BigDecimal suma = BigDecimal.ZERO;
				for (Map<String, Object> fila : filas) {
					Object valor = fila.get(c.clave());
					if (valor instanceof BigDecimal numero) {
						suma = suma.add(numero);
					} else if (valor instanceof Long entero) {
						suma = suma.add(BigDecimal.valueOf(entero));
					}
				}
				totales.put(c.clave(), suma);
			}
		}
		totales.put(columnas.get(0).clave(), "Total");
		return totales;
	}

}
