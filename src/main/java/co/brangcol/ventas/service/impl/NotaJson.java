package co.brangcol.ventas.service.impl;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import co.brangcol.shared.error.NegocioException;
import co.brangcol.ventas.model.NuevaLineaNota;
import co.brangcol.ventas.model.NuevaNota;
import tools.jackson.databind.json.JsonMapper;

// Valida la nota credito o debito y la convierte al JSON de ventas.registrar_nota
@Component
public class NotaJson {

	private static final Pattern CODIGO = Pattern.compile("^[A-Za-z0-9]{12,16}$");

	private static final int MAXIMO_LINEAS = 300;

	private final JsonMapper jsonMapper;

	public NotaJson(JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	public String nota(String factura, NuevaNota n) {
		String tipo = n.tipo() == null ? "CREDITO" : n.tipo();
		if (!"CREDITO".equals(tipo) && !"DEBITO".equals(tipo)) {
			fallar("La nota es crédito o débito");
		}
		if (n.motivo() == null || n.motivo().trim().length() < 5) {
			fallar("Explique el motivo de la nota (al menos 5 letras)");
		}
		if (n.motivo().trim().length() > 300) {
			fallar("El motivo es muy largo");
		}
		if (n.lineas() == null || n.lineas().isEmpty()) {
			fallar("Agregue al menos una línea a la nota");
		}
		if (n.lineas().size() > MAXIMO_LINEAS) {
			fallar("Una nota admite hasta " + MAXIMO_LINEAS + " líneas");
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("factura", factura);
		json.put("tipo", tipo);
		json.put("concepto", n.concepto());
		json.put("motivo", n.motivo().trim());
		json.put("devuelveInventario", n.devuelveInventario());
		List<Map<String, Object>> lineas = new ArrayList<>();
		for (NuevaLineaNota l : n.lineas()) {
			Map<String, Object> linea = new LinkedHashMap<>();
			if (l.facturaLinea() != null) {
				if (l.cantidad() == null || l.cantidad().signum() <= 0) {
					fallar("La cantidad de cada línea debe ser mayor que cero");
				}
				if (l.precio() != null && l.precio().signum() < 0) {
					fallar("El valor no puede ser negativo");
				}
				linea.put("facturaLinea", l.facturaLinea());
				linea.put("cantidad", l.cantidad());
				linea.put("precio", l.precio());
			} else {
				if (l.descripcion() == null || l.descripcion().isBlank() || l.valor() == null || l.valor().signum() <= 0) {
					fallar("Cada línea libre lleva descripción y valor");
				}
				if (l.descripcion().trim().length() > 500) {
					fallar("La descripción de una línea es muy larga");
				}
				linea.put("descripcion", l.descripcion().trim());
				linea.put("valor", l.valor());
				if (l.impuesto() != null && !l.impuesto().isBlank()) {
					if (!CODIGO.matcher(l.impuesto()).matches()) {
						fallar("El impuesto de una línea no es válido");
					}
					linea.put("impuesto", l.impuesto());
				}
			}
			lineas.add(linea);
		}
		json.put("lineas", lineas);
		return jsonMapper.writeValueAsString(json);
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
