package co.brangcol.ventas.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.shared.web.ClienteWeb;
import co.brangcol.ventas.dto.AutorizacionRequest;
import co.brangcol.ventas.dto.AutorizacionResponse;
import co.brangcol.ventas.model.Autorizacion;
import co.brangcol.ventas.service.AutorizacionService;
import jakarta.servlet.http.HttpServletRequest;

// Quien puede autorizar escribe su correo y clave en la pantalla de quien vende
@RestController
public class AutorizacionController {

	private final AutorizacionService autorizacionService;

	public AutorizacionController(AutorizacionService autorizacionService) {
		this.autorizacionService = autorizacionService;
	}

	@PostMapping("/api/v1/ventas/autorizaciones")
	public AutorizacionResponse autorizar(@RequestBody AutorizacionRequest request, HttpServletRequest http) {
		Autorizacion a = autorizacionService.autorizar(request.correo(), request.contrasena(), ClienteWeb.de(http).ip());
		return new AutorizacionResponse(a.codigo(), a.autorizado());
	}

}
