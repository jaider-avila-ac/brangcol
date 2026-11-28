package co.brangcol.cartera.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.cartera.dto.DevolverSaldoRequest;
import co.brangcol.cartera.dto.EdadesResponse;
import co.brangcol.cartera.dto.EstadoCuentaResponse;
import co.brangcol.cartera.dto.UsarSaldoRequest;
import co.brangcol.cartera.mapper.CarteraMapper;
import co.brangcol.cartera.service.CarteraService;
import co.brangcol.shared.texto.Textos;

@RestController
@RequestMapping("/api/v1/cartera")
public class CarteraController {

	private final CarteraService carteraService;

	private final CarteraMapper carteraMapper;

	public CarteraController(CarteraService carteraService, CarteraMapper carteraMapper) {
		this.carteraService = carteraService;
		this.carteraMapper = carteraMapper;
	}

	@GetMapping("/edades")
	public EdadesResponse edades(@RequestParam(required = false) String texto) {
		return carteraMapper.aEdades(carteraService.edades(Textos.vacioANulo(texto)));
	}

	@GetMapping("/clientes/{codigo}")
	public EstadoCuentaResponse estadoCuenta(@PathVariable String codigo) {
		return carteraMapper.aEstadoCuenta(carteraService.estadoCuenta(codigo));
	}

	@PostMapping("/clientes/{codigo}/saldo-favor/usar")
	public EstadoCuentaResponse usarSaldo(@PathVariable String codigo, @RequestBody UsarSaldoRequest request) {
		return carteraMapper.aEstadoCuenta(carteraService.usarSaldoFavor(codigo, request.factura(), request.valor()));
	}

	@PostMapping("/clientes/{codigo}/saldo-favor/devolver")
	public EstadoCuentaResponse devolverSaldo(@PathVariable String codigo, @RequestBody DevolverSaldoRequest request) {
		return carteraMapper.aEstadoCuenta(
				carteraService.devolverSaldoFavor(codigo, request.valor(), request.cuenta(), request.medio()));
	}

}
