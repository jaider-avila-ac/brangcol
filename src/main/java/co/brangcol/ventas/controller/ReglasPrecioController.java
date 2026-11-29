package co.brangcol.ventas.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import co.brangcol.ventas.dto.ReglasPrecioResponse;
import co.brangcol.ventas.model.ReglasPrecio;
import co.brangcol.ventas.service.ReglasPrecioService;

// Lo que necesita la pantalla de venta para avisar antes de guardar: rebaja maxima y si quien vende ve costos o autoriza
@RestController
public class ReglasPrecioController {

	private final ReglasPrecioService reglasService;

	public ReglasPrecioController(ReglasPrecioService reglasService) {
		this.reglasService = reglasService;
	}

	@GetMapping("/api/v1/ventas/reglas-precio")
	public ReglasPrecioResponse obtener() {
		ReglasPrecio r = reglasService.obtener();
		return new ReglasPrecioResponse(r.rebajaMaxima(), r.veCosto(), r.autoriza());
	}

}
