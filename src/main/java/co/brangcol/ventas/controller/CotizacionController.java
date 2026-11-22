package co.brangcol.ventas.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.shared.texto.Textos;
import co.brangcol.shared.web.PageResponse;
import co.brangcol.ventas.dto.AnularRequest;
import co.brangcol.ventas.dto.CotizacionRequest;
import co.brangcol.ventas.dto.CotizacionResponse;
import co.brangcol.ventas.dto.CotizacionResumenResponse;
import co.brangcol.ventas.mapper.CotizacionMapper;
import co.brangcol.ventas.model.FiltroCotizaciones;
import co.brangcol.ventas.service.CotizacionConsultaService;
import co.brangcol.ventas.service.CotizacionService;

@RestController
@RequestMapping("/api/v1/cotizaciones")
public class CotizacionController {

	private final CotizacionService cotizacionService;

	private final CotizacionConsultaService consultaService;

	private final CotizacionMapper cotizacionMapper;

	public CotizacionController(CotizacionService cotizacionService, CotizacionConsultaService consultaService,
			CotizacionMapper cotizacionMapper) {
		this.cotizacionService = cotizacionService;
		this.consultaService = consultaService;
		this.cotizacionMapper = cotizacionMapper;
	}

	@GetMapping
	public PageResponse<CotizacionResumenResponse> listar(@RequestParam(required = false) String texto,
			@RequestParam(required = false) String estado, @RequestParam(defaultValue = "0") int pagina,
			@RequestParam(defaultValue = "20") int tamano) {
		int numero = Math.max(pagina, 0);
		int tam = Math.min(Math.max(tamano, 1), 100);
		FiltroCotizaciones filtro = new FiltroCotizaciones(Textos.vacioANulo(texto), Textos.vacioANulo(estado), numero,
				tam);
		return cotizacionMapper.aPagina(consultaService.listar(filtro), numero, tam);
	}

	@GetMapping("/{codigo}")
	public CotizacionResponse obtener(@PathVariable String codigo) {
		return cotizacionMapper.aRespuesta(consultaService.obtener(codigo));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CotizacionResponse registrar(@RequestBody CotizacionRequest request) {
		return cotizacionMapper.aRespuesta(cotizacionService.registrar(cotizacionMapper.aNueva(request)));
	}

	@PutMapping("/{codigo}")
	public CotizacionResponse corregir(@PathVariable String codigo, @RequestBody CotizacionRequest request) {
		return cotizacionMapper.aRespuesta(cotizacionService.corregir(codigo, cotizacionMapper.aNueva(request)));
	}

	@PostMapping("/{codigo}/anular")
	public CotizacionResponse anular(@PathVariable String codigo, @RequestBody AnularRequest request) {
		return cotizacionMapper.aRespuesta(cotizacionService.anular(codigo, request.motivo()));
	}

}
