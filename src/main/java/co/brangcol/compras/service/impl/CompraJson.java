package co.brangcol.compras.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import co.brangcol.compras.model.AbonoCompra;
import co.brangcol.compras.model.LineaDevolucion;
import co.brangcol.compras.model.NuevaCompra;
import co.brangcol.compras.model.NuevaLineaCompra;
import co.brangcol.compras.model.PrecioVenta;
import co.brangcol.shared.error.NegocioException;
import tools.jackson.databind.json.JsonMapper;

// Valida lo que llega del usuario y lo convierte al JSON que esperan las funciones de compras
@Component
public class CompraJson {

	private static final Pattern CODIGO = Pattern.compile("^[A-Za-z0-9]{12,16}$");

	private static final Pattern UNIDAD = Pattern.compile("^[A-Za-z0-9]{1,4}$");

	private static final Pattern FACTURA = Pattern.compile("^[A-Za-z0-9-]{1,30}$");

	private static final int MAXIMO_LINEAS = 200;

	private final JsonMapper jsonMapper;

	public CompraJson(JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	public String compra(NuevaCompra c) {
		String forma = c.formaPago() == null ? "CONTADO" : c.formaPago();
		if (!"CONTADO".equals(forma) && !"CREDITO".equals(forma)) {
			fallar("La forma de pago es de contado o a crédito");
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("proveedor", codigoOpcional(c.proveedor(), "El proveedor no es válido"));
		json.put("factura", factura(c.factura()));
		json.put("fecha", c.fecha() == null ? null : c.fecha().toString());
		json.put("bodega", codigoOpcional(c.bodega(), "La bodega no es válida"));
		json.put("formaPago", forma);
		if (c.vencimiento() != null && c.fecha() != null && c.vencimiento().isBefore(c.fecha())) {
			fallar("El vencimiento no puede ser antes de la fecha de la compra");
		}
		json.put("vencimiento", "CREDITO".equals(forma) && c.vencimiento() != null ? c.vencimiento().toString() : null);
		json.put("observaciones", texto(c.observaciones(), 1000, "Las observaciones son muy largas"));
		BigDecimal abono = c.abono() == null ? BigDecimal.ZERO : c.abono();
		if (abono.signum() < 0) {
			fallar("El abono no puede ser negativo");
		}
		boolean saleDinero = "CONTADO".equals(forma) || abono.signum() > 0;
		if (saleDinero) {
			json.put("cuenta", codigoObligatorio(c.cuenta(), "Elija la caja o el banco de donde sale el dinero"));
			json.put("medio", codigoObligatorio(c.medio(), "Elija el medio de pago"));
			json.put("referencia", texto(c.referencia(), 60, "La referencia es muy larga"));
		}
		json.put("abono", "CREDITO".equals(forma) ? abono : BigDecimal.ZERO);
		json.put("lineas", lineas(c.lineas()));
		json.put("precios", precios(c.precios()));
		json.put("recibida", c.recibida() == null ? Boolean.TRUE : c.recibida());
		json.put("orden", codigoOpcional(c.orden(), "La orden de compra no es válida"));
		return escribir(json);
	}

	public String devolucion(List<LineaDevolucion> lineas) {
		if (lineas == null || lineas.isEmpty()) {
			fallar("Elija al menos un producto para devolver");
		}
		List<Map<String, Object>> json = new ArrayList<>();
		for (LineaDevolucion l : lineas) {
			if (l.cantidad() == null || l.cantidad().signum() < 0) {
				fallar("La cantidad a devolver no es válida");
			}
			if (l.cantidad().signum() == 0) {
				continue;
			}
			Map<String, Object> linea = new LinkedHashMap<>();
			linea.put("orden", l.orden());
			linea.put("cantidad", l.cantidad());
			json.add(linea);
		}
		if (json.isEmpty()) {
			fallar("Elija al menos un producto para devolver");
		}
		return escribir(json);
	}

	public String abonos(List<AbonoCompra> abonos) {
		if (abonos == null || abonos.isEmpty()) {
			return null;
		}
		List<Map<String, Object>> json = new ArrayList<>();
		for (AbonoCompra a : abonos) {
			if (a.valor() == null || a.valor().signum() < 0) {
				fallar("El valor abonado a una compra no es válido");
			}
			if (a.valor().signum() == 0) {
				continue;
			}
			Map<String, Object> abono = new LinkedHashMap<>();
			abono.put("compra", codigoObligatorio(a.compra(), "Una de las compras no es válida"));
			abono.put("valor", a.valor());
			json.add(abono);
		}
		return json.isEmpty() ? null : escribir(json);
	}

	private List<Map<String, Object>> lineas(List<NuevaLineaCompra> lineas) {
		if (lineas == null || lineas.isEmpty()) {
			fallar("Agregue al menos un producto o gasto");
		}
		if (lineas.size() > MAXIMO_LINEAS) {
			fallar("Una compra admite hasta " + MAXIMO_LINEAS + " líneas");
		}
		List<Map<String, Object>> json = new ArrayList<>();
		for (NuevaLineaCompra l : lineas) {
			Map<String, Object> linea = new LinkedHashMap<>();
			if (l.ordenLinea() != null) {
				if (l.cantidad() == null || l.cantidad().signum() <= 0) {
					fallar("La cantidad de cada producto debe ser mayor que cero");
				}
				if (l.costo() != null && l.costo().signum() < 0) {
					fallar("El costo no puede ser negativo");
				}
				linea.put("ordenLinea", l.ordenLinea());
				linea.put("cantidad", l.cantidad());
				linea.put("costo", l.costo());
				linea.put("contenido", contenido(l));
				json.add(linea);
				continue;
			}
			boolean esProducto = l.item() != null && !l.item().isBlank();
			boolean esGasto = l.concepto() != null && !l.concepto().isBlank();
			if (esProducto == esGasto) {
				fallar("Cada línea lleva un producto o un concepto de gasto");
			}
			if (esProducto) {
				linea.put("item", codigoObligatorio(l.item(), "Uno de los productos no es válido"));
				if (l.cantidad() == null || l.cantidad().signum() <= 0) {
					fallar("La cantidad de cada producto debe ser mayor que cero");
				}
				if (l.costo() != null && l.costo().signum() < 0) {
					fallar("El costo no puede ser negativo");
				}
				if (l.presentacion() != null && !l.presentacion().isBlank()) {
					if (!UNIDAD.matcher(l.presentacion()).matches()) {
						fallar("La presentación de un producto no es válida");
					}
					linea.put("presentacion", l.presentacion());
				}
				linea.put("cantidad", l.cantidad());
				linea.put("costo", l.costo());
				linea.put("contenido", contenido(l));
			} else {
				linea.put("concepto", codigoObligatorio(l.concepto(), "Uno de los gastos no es válido"));
				if (l.valor() == null || l.valor().signum() <= 0) {
					fallar("Escriba el valor de cada gasto");
				}
				linea.put("valor", l.valor());
				linea.put("descripcion", texto(l.descripcion(), 500, "La descripción de un gasto es muy larga"));
				linea.put("impuesto", codigoOpcional(l.impuesto(), "El impuesto de un gasto no es válido"));
			}
			json.add(linea);
		}
		return json;
	}

	private List<Map<String, Object>> precios(List<PrecioVenta> precios) {
		List<Map<String, Object>> json = new ArrayList<>();
		if (precios == null) {
			return json;
		}
		for (PrecioVenta p : precios) {
			if (p.precio() == null || p.precio().signum() < 0) {
				fallar("El precio de venta no puede ser negativo");
			}
			Map<String, Object> precio = new LinkedHashMap<>();
			precio.put("item", codigoObligatorio(p.item(), "Uno de los productos no es válido"));
			precio.put("precio", p.precio());
			json.add(precio);
		}
		return json;
	}

	private String factura(String factura) {
		if (factura == null || factura.isBlank()) {
			return null;
		}
		String limpia = factura.trim();
		if (!FACTURA.matcher(limpia).matches()) {
			fallar("El número de factura solo lleva letras, números y guiones");
		}
		return limpia.toUpperCase();
	}

	private String codigoObligatorio(String codigo, String mensaje) {
		if (codigo == null || !CODIGO.matcher(codigo).matches()) {
			fallar(mensaje);
		}
		return codigo;
	}

	private String codigoOpcional(String codigo, String mensaje) {
		if (codigo == null || codigo.isBlank()) {
			return null;
		}
		return codigoObligatorio(codigo, mensaje);
	}

	private String texto(String valor, int maximo, String mensaje) {
		if (valor == null || valor.isBlank()) {
			return null;
		}
		String limpio = valor.trim();
		if (limpio.length() > maximo) {
			fallar(mensaje);
		}
		return limpio;
	}

	private String escribir(Object valor) {
		return jsonMapper.writeValueAsString(valor);
	}

	// Lo que trajo cada rollo o empaque cuando su presentacion no trae siempre lo mismo
	private BigDecimal contenido(NuevaLineaCompra l) {
		if (l.contenido() != null && l.contenido().signum() <= 0) {
			fallar("Lo que trae cada uno debe ser mayor que cero");
		}
		return l.contenido();
	}

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
