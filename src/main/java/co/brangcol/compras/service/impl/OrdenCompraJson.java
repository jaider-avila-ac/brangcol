package co.brangcol.compras.service.impl;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import co.brangcol.compras.model.LineaRecepcion;
import co.brangcol.compras.model.NuevaLineaOrden;
import co.brangcol.compras.model.NuevaOrden;
import co.brangcol.compras.model.NuevaRecepcion;
import co.brangcol.shared.error.NegocioException;
import tools.jackson.databind.json.JsonMapper;

// Valida ordenes de compra y recepciones y las convierte al JSON de las funciones de compras
@Component
public class OrdenCompraJson {

	private static final Pattern CODIGO = Pattern.compile("^[A-Za-z0-9]{12,16}$");

	private static final Pattern UNIDAD = Pattern.compile("^[A-Za-z0-9]{1,4}$");

	private static final int MAXIMO_LINEAS = 200;

	private final JsonMapper jsonMapper;

	public OrdenCompraJson(JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	public String orden(NuevaOrden o) {
		Map<String, Object> json = new LinkedHashMap<>();
		String tipo = o.tipo() == null || o.tipo().isBlank() ? "COMPRA" : o.tipo();
		if (!"COMPRA".equals(tipo) && !"REPOSICION".equals(tipo)) {
			fallar("El tipo de orden no es válido");
		}
		json.put("tipo", tipo);
		json.put("proveedor", o.proveedor() == null || o.proveedor().isBlank() ? null : codigo(o.proveedor(), "El proveedor no es válido"));
		if (o.entrega() != null && o.entrega().isBefore(LocalDate.now())) {
			fallar("La fecha de entrega no puede ser anterior a hoy");
		}
		json.put("entrega", o.entrega() == null ? null : o.entrega().toString());
		json.put("bodega", o.bodega() == null || o.bodega().isBlank() ? null : codigo(o.bodega(), "La bodega no es válida"));
		json.put("condiciones", texto(o.condiciones()));
		json.put("observaciones", texto(o.observaciones()));
		if (o.lineas() == null || o.lineas().isEmpty()) {
			fallar("Agregue al menos un producto");
		}
		if (o.lineas().size() > MAXIMO_LINEAS) {
			fallar("Una orden admite hasta " + MAXIMO_LINEAS + " líneas");
		}
		List<Map<String, Object>> lineas = new ArrayList<>();
		for (NuevaLineaOrden l : o.lineas()) {
			if (l.cantidad() == null || l.cantidad().signum() <= 0) {
				fallar("La cantidad de cada producto debe ser mayor que cero");
			}
			if (l.costo() != null && l.costo().signum() < 0) {
				fallar("El costo no puede ser negativo");
			}
			Map<String, Object> linea = new LinkedHashMap<>();
			linea.put("item", codigo(l.item(), "Uno de los productos no es válido"));
			if (l.presentacion() != null && !l.presentacion().isBlank()) {
				if (!UNIDAD.matcher(l.presentacion()).matches()) {
					fallar("La presentación de un producto no es válida");
				}
				linea.put("presentacion", l.presentacion());
			}
			linea.put("cantidad", l.cantidad());
			linea.put("costo", l.costo());
			lineas.add(linea);
		}
		json.put("lineas", lineas);
		return jsonMapper.writeValueAsString(json);
	}

	public String recepcion(NuevaRecepcion r) {
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("bodega", r.bodega() == null || r.bodega().isBlank() ? null : codigo(r.bodega(), "La bodega no es válida"));
		if (r.fecha() != null && r.fecha().isAfter(LocalDate.now())) {
			fallar("La fecha no puede ser futura");
		}
		json.put("fecha", r.fecha() == null ? null : r.fecha().toString());
		if (r.observacion() != null && r.observacion().trim().length() > 300) {
			fallar("La observación es muy larga");
		}
		json.put("observacion", r.observacion() == null || r.observacion().isBlank() ? null : r.observacion().trim());
		if (r.lineas() != null) {
			List<Map<String, Object>> lineas = new ArrayList<>();
			for (LineaRecepcion l : r.lineas()) {
				if (l.cantidad() == null || l.cantidad().signum() < 0) {
					fallar("La cantidad recibida no es válida");
				}
				Map<String, Object> linea = new LinkedHashMap<>();
				linea.put("orden", l.orden());
				linea.put("cantidad", l.cantidad());
				lineas.add(linea);
			}
			json.put("lineas", lineas);
		}
		return jsonMapper.writeValueAsString(json);
	}

	private String texto(String valor) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		if (valor.trim().length() > 1000) {
			fallar("El texto es muy largo");
		}
		return valor.trim();
	}

	private String codigo(String valor, String mensaje) {
		if (valor == null || !CODIGO.matcher(valor).matches()) {
			fallar(mensaje);
		}
		return valor;
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
