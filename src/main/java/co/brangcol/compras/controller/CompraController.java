package co.brangcol.compras.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.compras.dto.AnularCompraRequest;
import co.brangcol.compras.dto.CompraRequest;
import co.brangcol.compras.dto.CompraResponse;
import co.brangcol.compras.dto.CompraResumenResponse;
import co.brangcol.compras.dto.CostoCompraResponse;
import co.brangcol.compras.dto.DevolucionRequest;
import co.brangcol.compras.dto.SaldoFavorRequest;
import co.brangcol.compras.mapper.CompraMapper;
import co.brangcol.compras.model.FiltroCompras;
import co.brangcol.compras.service.CompraConsultaService;
import co.brangcol.compras.service.CompraService;
import co.brangcol.shared.texto.Textos;
import co.brangcol.shared.web.PageResponse;

@RestController
@RequestMapping("/api/v1/compras")
public class CompraController {

	private final CompraService compraService;

	private final CompraConsultaService consultaService;

	private final CompraMapper compraMapper;

	public CompraController(CompraService compraService, CompraConsultaService consultaService,
			CompraMapper compraMapper) {
		this.compraService = compraService;
		this.consultaService = consultaService;
		this.compraMapper = compraMapper;
	}

	@GetMapping
	public PageResponse<CompraResumenResponse> listar(@RequestParam(required = false) String texto,
			@RequestParam(required = false) String proveedor, @RequestParam(defaultValue = "false") boolean soloPendientes,
			@RequestParam(defaultValue = "false") boolean porRecibir,
			@RequestParam(defaultValue = "0") int pagina, @RequestParam(defaultValue = "20") int tamano) {
		int numero = Math.max(pagina, 0);
		int tam = Math.min(Math.max(tamano, 1), 100);
		FiltroCompras filtro = new FiltroCompras(Textos.vacioANulo(texto), Textos.vacioANulo(proveedor), soloPendientes, porRecibir,
				numero, tam);
		return compraMapper.aPagina(consultaService.listar(filtro), numero, tam);
	}

	@GetMapping("/costo")
	public CostoCompraResponse costo(@RequestParam String item, @RequestParam(required = false) String proveedor) {
		return compraMapper.aCosto(consultaService.costo(item, proveedor));
	}

	@GetMapping("/{codigo}")
	public CompraResponse obtener(@PathVariable String codigo) {
		return compraMapper.aRespuesta(consultaService.obtener(codigo));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public CompraResponse registrar(@RequestBody CompraRequest request) {
		return compraMapper.aRespuesta(compraService.registrar(compraMapper.aNueva(request)));
	}

	@PostMapping("/{codigo}/anular")
	public CompraResponse anular(@PathVariable String codigo, @RequestBody AnularCompraRequest request) {
		return compraMapper.aRespuesta(compraService.anular(codigo, request.motivo()));
	}

	@PostMapping("/{codigo}/devoluciones")
	public CompraResponse devolver(@PathVariable String codigo, @RequestBody DevolucionRequest request) {
		return compraMapper.aRespuesta(
				compraService.devolver(codigo, request.motivo(), compraMapper.aLineasDevolucion(request)));
	}

	@PostMapping("/{codigo}/saldo-favor")
	public CompraResponse usarSaldoFavor(@PathVariable String codigo, @RequestBody SaldoFavorRequest request) {
		return compraMapper.aRespuesta(compraService.usarSaldoFavor(codigo, request.valor()));
	}

}
