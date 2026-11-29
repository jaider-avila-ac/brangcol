package co.brangcol.reporte.service.impl;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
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

	private static final int TAMANO_PAGINA = 50;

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
	public Tabla generar(String nombre, LocalDate desde, LocalDate hasta, Integer pagina) {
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
		List<Map<String, Object>> filas;
		long totalFilas;
		int totalPaginas = 1;
		int actual = 0;
		if (pagina == null) {
			filas = reporteRepository.filas(definicion, inicio, fin, 0, 0);
			totalFilas = filas.size();
		} else {
			totalFilas = reporteRepository.contar(definicion, inicio, fin);
			totalPaginas = (int) Math.max(1, (totalFilas + TAMANO_PAGINA - 1) / TAMANO_PAGINA);
			actual = Math.min(Math.max(pagina, 0), totalPaginas - 1);
			filas = reporteRepository.filas(definicion, inicio, fin, actual, TAMANO_PAGINA);
		}
		String subtitulo = definicion.conFechas() ? "Del " + FORMATO.format(inicio) + " al " + FORMATO.format(fin)
				: "Al " + FORMATO.format(hoy);
		return new Tabla(definicion.nombre(), definicion.titulo(), subtitulo, definicion.conFechas() ? inicio : null,
				definicion.conFechas() ? fin : null, definicion.columnas(), filas,
				definicion.sumar() ? totales(definicion, inicio, fin) : null, totalFilas, actual, totalPaginas);
	}

	@Override
	@Transactional(readOnly = true)
	public byte[] excel(String nombre, LocalDate desde, LocalDate hasta) {
		return excelReporte.escribir(generar(nombre, desde, hasta, null));
	}

	// Suma en la base las columnas de dinero y conteo de todas las filas; la primera columna dice "Total"
	private Map<String, Object> totales(DefinicionReporte definicion, LocalDate desde, LocalDate hasta) {
		List<Columna> sumables = new ArrayList<>();
		for (Columna c : definicion.columnas()) {
			if ("DINERO".equals(c.tipo()) || "ENTERO".equals(c.tipo())) {
				sumables.add(c);
			}
		}
		Map<String, Object> totales = sumables.isEmpty() ? new LinkedHashMap<>() : reporteRepository.totales(definicion, desde, hasta, sumables);
		totales.put(definicion.columnas().get(0).clave(), "Total");
		return totales;
	}

}
