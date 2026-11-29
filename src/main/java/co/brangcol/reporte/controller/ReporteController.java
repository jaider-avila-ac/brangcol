package co.brangcol.reporte.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.reporte.dto.ReporteDisponibleResponse;
import co.brangcol.reporte.dto.TablaResponse;
import co.brangcol.reporte.dto.TableroResponse;
import co.brangcol.reporte.mapper.ReporteMapper;
import co.brangcol.reporte.service.ReporteService;
import co.brangcol.reporte.service.TableroService;

@RestController
@RequestMapping("/api/v1/reportes")
public class ReporteController {

	private static final MediaType EXCEL = MediaType
		.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");

	private final ReporteService reporteService;

	private final TableroService tableroService;

	private final ReporteMapper reporteMapper;

	public ReporteController(ReporteService reporteService, TableroService tableroService, ReporteMapper reporteMapper) {
		this.reporteService = reporteService;
		this.tableroService = tableroService;
		this.reporteMapper = reporteMapper;
	}

	@GetMapping
	public List<ReporteDisponibleResponse> disponibles() {
		return reporteMapper.aDisponibles(reporteService.disponibles());
	}

	@GetMapping("/tablero")
	public TableroResponse tablero() {
		return reporteMapper.aTablero(tableroService.tablero());
	}

	@GetMapping("/{nombre}")
	public TablaResponse generar(@PathVariable String nombre,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
			@RequestParam(required = false) Integer pagina) {
		return reporteMapper.aTabla(reporteService.generar(nombre, desde, hasta, pagina));
	}

	@GetMapping("/{nombre}/excel")
	public ResponseEntity<byte[]> excel(@PathVariable String nombre,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta) {
		byte[] archivo = reporteService.excel(nombre, desde, hasta);
		String nombreArchivo = nombre + "-" + (desde == null ? LocalDate.now() : desde) + ".xlsx";
		return ResponseEntity.ok()
			.contentType(EXCEL)
			.header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment().filename(nombreArchivo).build().toString())
			.body(archivo);
	}

}
