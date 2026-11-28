package co.brangcol.cartera.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.cartera.dto.AnularReciboRequest;
import co.brangcol.cartera.dto.ReciboRequest;
import co.brangcol.cartera.dto.ReciboResponse;
import co.brangcol.cartera.dto.ReciboResumenResponse;
import co.brangcol.cartera.mapper.ReciboMapper;
import co.brangcol.cartera.model.FiltroRecibos;
import co.brangcol.cartera.service.ReciboService;
import co.brangcol.shared.texto.Textos;
import co.brangcol.shared.web.PageResponse;

@RestController
@RequestMapping("/api/v1/cartera/recibos")
public class ReciboController {

	private final ReciboService reciboService;

	private final ReciboMapper reciboMapper;

	public ReciboController(ReciboService reciboService, ReciboMapper reciboMapper) {
		this.reciboService = reciboService;
		this.reciboMapper = reciboMapper;
	}

	@GetMapping
	public PageResponse<ReciboResumenResponse> listar(@RequestParam(required = false) String cliente,
			@RequestParam(required = false) String texto, @RequestParam(defaultValue = "0") int pagina,
			@RequestParam(defaultValue = "20") int tamano) {
		int numero = Math.max(pagina, 0);
		int tam = Math.min(Math.max(tamano, 1), 100);
		FiltroRecibos filtro = new FiltroRecibos(Textos.vacioANulo(cliente), Textos.vacioANulo(texto), numero, tam);
		return reciboMapper.aPagina(reciboService.listar(filtro), numero, tam);
	}

	@GetMapping("/{codigo}")
	public ReciboResponse obtener(@PathVariable String codigo) {
		return reciboMapper.aRespuesta(reciboService.obtener(codigo));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	public ReciboResponse registrar(@RequestBody ReciboRequest request) {
		return reciboMapper.aRespuesta(reciboService.registrar(reciboMapper.aNuevo(request)));
	}

	@PostMapping("/{codigo}/anular")
	public ReciboResponse anular(@PathVariable String codigo, @RequestBody AnularReciboRequest request) {
		return reciboMapper.aRespuesta(reciboService.anular(codigo, request.motivo()));
	}

}
