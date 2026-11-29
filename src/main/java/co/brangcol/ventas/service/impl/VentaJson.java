package co.brangcol.ventas.service.impl;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;

import co.brangcol.shared.error.NegocioException;
import co.brangcol.ventas.model.NuevaCotizacion;
import co.brangcol.ventas.model.MaterialUsado;
import co.brangcol.ventas.model.NuevaLinea;
import co.brangcol.ventas.model.NuevaVenta;
import co.brangcol.ventas.model.NuevoPagoVenta;
import tools.jackson.databind.json.JsonMapper;

// Valida lo que llega del usuario y lo convierte al JSON que esperan las funciones de ventas
@Component
public class VentaJson {

	private static final Pattern CODIGO = Pattern.compile("^[A-Za-z0-9]{12,16}$");

	private static final Pattern UNIDAD = Pattern.compile("^[A-Za-z0-9]{1,4}$");

	private static final BigDecimal CIEN = new BigDecimal("100");

	private static final int MAXIMO_LINEAS = 300;

	private static final int MAXIMO_MATERIALES = 20;

	private final JsonMapper jsonMapper;

	public VentaJson(JsonMapper jsonMapper) {
		this.jsonMapper = jsonMapper;
	}

	public String venta(NuevaVenta v) {
		String clase = v.clase() == null ? "FACTURA" : v.clase();
		if (!"FACTURA".equals(clase) && !"COMPROBANTE_POS".equals(clase)) {
			fallar("El documento es factura o comprobante de mostrador");
		}
		String forma = v.formaPago() == null ? "CONTADO" : v.formaPago();
		if (!"CONTADO".equals(forma) && !"CREDITO".equals(forma)) {
			fallar("La forma de pago es de contado o a crédito");
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("cliente", codigoOpcional(v.cliente(), "El cliente no es válido"));
		json.put("clase", clase);
		json.put("formaPago", forma);
		json.put("vencimiento", "CREDITO".equals(forma) && v.vencimiento() != null ? v.vencimiento().toString() : null);
		json.put("bodega", codigoOpcional(v.bodega(), "La bodega no es válida"));
		json.put("vendedor", codigoOpcional(v.vendedor(), "El vendedor no es válido"));
		json.put("cotizacion", codigoOpcional(v.cotizacion(), "La cotización no es válida"));
		json.put("observaciones", texto(v.observaciones(), 1000, "Las observaciones son muy largas"));
		json.put("lineas", lineas(v.lineas()));
		json.put("pagos", pagos(v.pagos()));
		return escribir(json);
	}

	public String cotizacion(NuevaCotizacion c) {
		if (c.vigencia() != null && (c.vigencia() < 1 || c.vigencia() > 365)) {
			fallar("La vigencia va de 1 a 365 días");
		}
		Map<String, Object> json = new LinkedHashMap<>();
		json.put("cliente", codigoOpcional(c.cliente(), "El cliente no es válido"));
		json.put("vendedor", codigoOpcional(c.vendedor(), "El vendedor no es válido"));
		json.put("vigencia", c.vigencia());
		json.put("mostrarTotal", c.mostrarTotal() == null ? Boolean.TRUE : c.mostrarTotal());
		json.put("condiciones", texto(c.condiciones(), 1000, "Las condiciones son muy largas"));
		json.put("observaciones", texto(c.observaciones(), 1000, "Las observaciones son muy largas"));
		json.put("lineas", lineas(c.lineas()));
		return escribir(json);
	}

	// Solo las lineas: los trabajos que se agregan a una cuenta abierta
	public String lineasJson(List<NuevaLinea> lineas) {
		return escribir(lineas(lineas));
	}

	private List<Map<String, Object>> lineas(List<NuevaLinea> lineas) {
		if (lineas == null || lineas.isEmpty()) {
			fallar("Agregue al menos un producto o servicio");
		}
		if (lineas.size() > MAXIMO_LINEAS) {
			fallar("Un documento admite hasta " + MAXIMO_LINEAS + " líneas");
		}
		List<Map<String, Object>> json = new ArrayList<>();
		for (NuevaLinea l : lineas) {
			if (l.cantidad() == null || l.cantidad().signum() <= 0) {
				fallar("La cantidad de cada línea debe ser mayor que cero");
			}
			if (l.precio() != null && l.precio().signum() < 0) {
				fallar("El precio no puede ser negativo");
			}
			if (l.descuento() != null && (l.descuento().signum() < 0 || l.descuento().compareTo(CIEN) > 0)) {
				fallar("El descuento va de 0 a 100 %");
			}
			Map<String, Object> linea = new LinkedHashMap<>();
			boolean deCotizacion = l.cotizacionLinea() != null;
			boolean deCatalogo = l.item() != null && !l.item().isBlank();
			if (deCotizacion) {
				linea.put("cotizacionLinea", l.cotizacionLinea());
			} else if (deCatalogo) {
				linea.put("item", codigoObligatorio(l.item(), "Uno de los productos no es válido"));
				if (l.presentacion() != null && !l.presentacion().isBlank()) {
					if (!UNIDAD.matcher(l.presentacion()).matches()) {
						fallar("La presentación de un producto no es válida");
					}
					linea.put("presentacion", l.presentacion());
				}
			} else {
				if (l.descripcion() == null || l.descripcion().isBlank() || l.precio() == null) {
					fallar("Un servicio sin catálogo lleva descripción y precio");
				}
				linea.put("impuesto", codigoOpcional(l.impuesto(), "El impuesto de una línea no es válido"));
			}
			linea.put("descripcion", texto(l.descripcion(), 500, "La descripción de una línea es muy larga"));
			linea.put("cantidad", l.cantidad());
			linea.put("precio", l.precio());
			linea.put("descuento", l.descuento());
			medida(l, linea);
			json.add(linea);
		}
		return json;
	}

	// Medidas en centimetros, acabado y material usado (25 cm, 250 ml)
	private void medida(NuevaLinea l, Map<String, Object> linea) {
		if (l.ancho() != null) {
			linea.put("ancho", positivo(l.ancho(), "El ancho debe ser mayor que cero"));
		}
		if (l.alto() != null) {
			linea.put("alto", positivo(l.alto(), "El largo debe ser mayor que cero"));
		}
		linea.put("acabado", codigoOpcional(l.acabado(), "El acabado no es válido"));
		if (l.materiales() == null || l.materiales().isEmpty()) {
			return;
		}
		if (l.materiales().size() > MAXIMO_MATERIALES) {
			fallar("Una línea admite hasta " + MAXIMO_MATERIALES + " materiales");
		}
		List<Map<String, Object>> materiales = new ArrayList<>();
		for (MaterialUsado m : l.materiales()) {
			Map<String, Object> material = new LinkedHashMap<>();
			material.put("item", codigoObligatorio(m.item(), "Elija el material usado"));
			material.put("cantidad", positivo(m.cantidad(), "La cantidad de material usado debe ser mayor que cero"));
			if (m.en() != null && !m.en().isBlank() && !UNIDAD.matcher(m.en()).matches()) {
				fallar("La unidad del material usado no es válida");
			}
			material.put("en", m.en());
			materiales.add(material);
		}
		linea.put("materiales", materiales);
	}

	private BigDecimal positivo(BigDecimal valor, String mensaje) {
		if (valor == null || valor.signum() <= 0) {
			fallar(mensaje);
		}
		return valor;
	}

	private List<Map<String, Object>> pagos(List<NuevoPagoVenta> pagos) {
		List<Map<String, Object>> json = new ArrayList<>();
		if (pagos == null) {
			return json;
		}
		for (NuevoPagoVenta p : pagos) {
			if (p.valor() == null || p.valor().signum() < 0) {
				fallar("El valor de un pago no es válido");
			}
			if (p.valor().signum() == 0) {
				continue;
			}
			Map<String, Object> pago = new LinkedHashMap<>();
			pago.put("medio", codigoObligatorio(p.medio(), "Elija el medio de pago"));
			pago.put("cuenta", codigoOpcional(p.cuenta(), "La caja o el banco no es válido"));
			pago.put("valor", p.valor());
			pago.put("referencia", texto(p.referencia(), 60, "La referencia es muy larga"));
			json.add(pago);
		}
		return json;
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

	private void fallar(String mensaje) {
		throw new NegocioException(HttpStatus.BAD_REQUEST, mensaje);
	}

}
