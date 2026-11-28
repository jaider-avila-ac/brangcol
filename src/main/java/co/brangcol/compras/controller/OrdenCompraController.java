package co.brangcol.compras.controller;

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

import co.brangcol.compras.dto.AnularCompraRequest;
import co.brangcol.compras.dto.OrdenRequest;
import co.brangcol.compras.dto.OrdenResponse;
import co.brangcol.compras.dto.OrdenResumenResponse;
import co.brangcol.compras.mapper.OrdenCompraMapper;
import co.brangcol.compras.model.FiltroOrdenes;
import co.brangcol.compras.service.OrdenCompraConsultaService;
import co.brangcol.compras.service.OrdenCompraService;
import co.brangcol.shared.texto.Textos;
import co.brangcol.shared.web.PageResponse;

@RestController
@RequestMapping("/api/v1/compras/ordenes")
public class OrdenCompraController {

	private final OrdenCompraService ordenService;

	private final OrdenCompraConsultaService consultaService;

	private final OrdenCompraMapper ordenMapper;

	public OrdenCompraController(OrdenCompraService ordenService, OrdenCompraConsultaService consultaService,
			OrdenCompraMapper ordenMapper) {
		this.ordenService = ordenService;
		this.consultaService = consultaService;
		this.ordenMapper = ordenMapper;
	}

	@GetMapping
	public PageResponse<OrdenResumenResponse> listar(@RequestParam(required = false) String texto,
			@RequestParam(defaultValue = "false") boolean soloPendientes, @RequestParam(defaultValue = "0") int pagina,
			@RequestParam(defaultValue = "20") int tamano) {
		int numero = Math.max(pagina, 0);
		int tam = Math.min(Math.max(tamano, 1), 100);
		return ordenMapper.aPagina(consultaService.listar(new FiltroOrdenes(Textos.vacioANulo(texto), soloPendientes, numero, tam)),
				numero, tam);
	}

	@GetMapping("/{codigo}")
	public OrdenResponse obtener(@PathVariable String codigo) {
		return ordenMapper.aRespuesta(consultaService.obtener(codigo));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public OrdenResponse registrar(@RequestBody OrdenRequest request) {
		return ordenMapper.aRespuesta(ordenService.registrar(ordenMapper.aNueva(request)));
	}

	@PutMapping("/{codigo}")
	public OrdenResponse corregir(@PathVariable String codigo, @RequestBody OrdenRequest request) {
		return ordenMapper.aRespuesta(ordenService.corregir(codigo, ordenMapper.aNueva(request)));
	}

	@PostMapping("/{codigo}/anular")
	public OrdenResponse anular(@PathVariable String codigo, @RequestBody AnularCompraRequest request) {
		return ordenMapper.aRespuesta(ordenService.anular(codigo, request.motivo()));
	}

}
