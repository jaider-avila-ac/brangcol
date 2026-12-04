package co.brangcol.ventas.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.shared.texto.Textos;
import co.brangcol.shared.web.PageResponse;
import co.brangcol.ventas.dto.AnularRequest;
import co.brangcol.ventas.dto.VendedorResponse;
import co.brangcol.ventas.dto.VentaRequest;
import co.brangcol.ventas.dto.VentaResponse;
import co.brangcol.ventas.dto.VentaResumenResponse;
import co.brangcol.ventas.mapper.VentaMapper;
import co.brangcol.ventas.model.FiltroVentas;
import co.brangcol.ventas.service.VentaConsultaService;
import co.brangcol.ventas.service.VentaService;
import java.time.LocalDate;
import org.springframework.format.annotation.DateTimeFormat;
import co.brangcol.ventas.dto.ResumenDiaResponse;
import co.brangcol.ventas.model.ResumenDia;

@RestController
@RequestMapping("/api/v1/ventas")
public class VentaController {

	private final VentaService ventaService;

	private final VentaConsultaService consultaService;

	private final VentaMapper ventaMapper;

	public VentaController(VentaService ventaService, VentaConsultaService consultaService, VentaMapper ventaMapper) {
		this.ventaService = ventaService;
		this.consultaService = consultaService;
		this.ventaMapper = ventaMapper;
	}

	@GetMapping
	public PageResponse<VentaResumenResponse> listar(@RequestParam(required = false) String texto,
			@RequestParam(required = false) String clase, @RequestParam(required = false) String cliente,
			@RequestParam(defaultValue = "false") boolean soloPendientes,
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
			@RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "20") int tamano) {
		int numero = Math.max(pagina, 0);
		int tam = Math.min(Math.max(tamano, 1), 100);
		FiltroVentas filtro = new FiltroVentas(Textos.vacioANulo(texto), Textos.vacioANulo(clase),
				Textos.vacioANulo(cliente), soloPendientes, fecha, numero, tam);
		return ventaMapper.aPagina(consultaService.listar(filtro), numero, tam);
	}

	@GetMapping("/del-dia")
	public ResumenDiaResponse delDia(@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
			@RequestParam(required = false) String clase) {
		ResumenDia r = consultaService.resumenDelDia(fecha, Textos.vacioANulo(clase));
		return new ResumenDiaResponse(r.ventas(), r.total());
	}

	@GetMapping("/vendedores")
	public List<VendedorResponse> vendedores() {
		return ventaMapper.aVendedores(consultaService.vendedores());
	}

	@GetMapping("/{codigo}")
	public VentaResponse obtener(@PathVariable String codigo) {
		return ventaMapper.aRespuesta(consultaService.obtener(codigo));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public VentaResponse registrar(@RequestBody VentaRequest request) {
		return ventaMapper.aRespuesta(ventaService.registrar(ventaMapper.aNueva(request)));
	}

	@PostMapping("/{codigo}/anular")
	public VentaResponse anular(@PathVariable String codigo, @RequestBody AnularRequest request) {
		return ventaMapper.aRespuesta(ventaService.anular(codigo, request.motivo()));
	}

}
