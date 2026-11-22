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
import co.brangcol.compras.dto.PagoProveedorResponse;
import co.brangcol.compras.dto.PagoRequest;
import co.brangcol.compras.mapper.PagoProveedorMapper;
import co.brangcol.compras.service.PagoProveedorService;
import co.brangcol.shared.web.PageResponse;

@RestController
@RequestMapping("/api/v1/compras/pagos")
public class PagoProveedorController {

	private final PagoProveedorService pagoService;

	private final PagoProveedorMapper pagoMapper;

	public PagoProveedorController(PagoProveedorService pagoService, PagoProveedorMapper pagoMapper) {
		this.pagoService = pagoService;
		this.pagoMapper = pagoMapper;
	}

	@GetMapping
	public PageResponse<PagoProveedorResponse> listar(@RequestParam(defaultValue = "0") int pagina,
			@RequestParam(defaultValue = "20") int tamano) {
		int numero = Math.max(pagina, 0);
		int tam = Math.min(Math.max(tamano, 1), 100);
		return pagoMapper.aPagina(pagoService.listar(numero, tam), numero, tam);
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public PagoProveedorResponse pagar(@RequestBody PagoRequest request) {
		return pagoMapper.aRespuesta(pagoService.pagar(pagoMapper.aNuevo(request)));
	}

	@PostMapping("/{codigo}/anular")
	public PagoProveedorResponse anular(@PathVariable String codigo, @RequestBody AnularCompraRequest request) {
		return pagoMapper.aRespuesta(pagoService.anular(codigo, request.motivo()));
	}

}
