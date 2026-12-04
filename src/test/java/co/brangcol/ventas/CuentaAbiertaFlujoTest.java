package co.brangcol.ventas;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

import co.brangcol.DatosPrueba;
import co.brangcol.PruebaIntegracion;
import jakarta.servlet.http.Cookie;

@AutoConfigureMockMvc
class CuentaAbiertaFlujoTest extends PruebaIntegracion {

	@Autowired
	private MockMvc mvc;

	@Test
	void trabajosAbonosFacturaYDesperdicio() throws Exception {
		String correo = "cuentas@prueba.co";
		DatosPrueba.crearEmpresa(correo);
		MvcResult login = mvc.perform(json(post("/api/v1/auth/login"),
				"{\"correo\":\"" + correo + "\",\"contrasena\":\"" + DatosPrueba.CLAVE + "\"}"))
			.andReturn();
		Cookie cookie = login.getResponse().getCookie("bc_sesion");
		assertNotNull(cookie);
		Cookie admin = new Cookie("bc_sesion", cookie.getValue());
		List<String> bodegas = JsonPath.read(texto(mvc.perform(get("/api/v1/inventario/bodegas").cookie(admin))), "$[*].codigo");
		List<String> cajas = JsonPath.read(texto(mvc.perform(get("/api/v1/tesoreria/cajas").cookie(admin))),
				"$[?(@.nombre == 'Caja general')].codigo");
		List<String> efectivo = JsonPath.read(texto(mvc.perform(get("/api/v1/tesoreria/medios-pago").cookie(admin))),
				"$[?(@.nombre == 'Efectivo')].codigo");
		String cliente = leer(mvc.perform(json(post("/api/v1/terceros").cookie(admin), """
				{"tipoPersona":"JURIDICA","tipoDocumento":"31","numeroDocumento":"900777333","razonSocial":"Agencia Creativa",
				 "telefono":"3005551111","municipio":"08001","cliente":{"plazoDias":30}}
				""")).andExpect(status().isCreated()), "$.codigo");
		String vinilo = leer(mvc.perform(json(post("/api/v1/productos").cookie(admin), """
				{"tipo":"SIMPLE","nombre":"Vinilo 120","unidad":"MTR","permiteFraccion":true,"precioVenta":0,
				 "inicial":{"bodega":"%s","cantidad":30,"costo":10000}}
				""".formatted(bodegas.get(0)))).andExpect(status().isCreated()), "$.codigo");
		mvc.perform(json(put("/api/v1/productos/" + vinilo + "/medida").cookie(admin), """
				{"formaCobro":"AREA","anchoFijo":120,"valorCm2":2}
				""")).andExpect(status().isOk());

		String cuenta = leer(mvc.perform(json(post("/api/v1/ventas/cuentas").cookie(admin), """
				{"cliente":"%s"}
				""".formatted(cliente))).andExpect(status().isCreated()).andExpect(jsonPath("$.resumen.numero").value("CB0001")),
				"$.resumen.codigo");
		mvc.perform(json(post("/api/v1/ventas/cuentas/" + cuenta + "/trabajos").cookie(admin), """
				{"lineas":[{"item":"%s","alto":100,"cantidad":1,"precio":100000,"descripcion":"Aviso 120 x 100"}]}
				""".formatted(vinilo))).andExpect(status().isOk());
		mvc.perform(json(post("/api/v1/ventas/cuentas/" + cuenta + "/trabajos").cookie(admin), """
				{"lineas":[{"descripcion":"Diseño","cantidad":1,"precio":60000}]}
				""")).andExpect(jsonPath("$.trabajos.length()").value(2)).andExpect(jsonPath("$.resumen.total").value(160000.0));
		mvc.perform(delete("/api/v1/ventas/cuentas/" + cuenta + "/trabajos/2").cookie(admin))
			.andExpect(jsonPath("$.trabajos.length()").value(1));
		mvc.perform(json(post("/api/v1/ventas/cuentas/" + cuenta + "/abonos").cookie(admin), """
				{"medios":[{"medio":"%s","cuenta":"%s","valor":40000}]}
				""".formatted(efectivo.get(0), cajas.get(0))))
			.andExpect(jsonPath("$.resumen.abonado").value(40000.0))
			.andExpect(jsonPath("$.resumen.falta").value(60000.0))
			.andExpect(jsonPath("$.abonos[0].medios").value("Efectivo"))
			.andExpect(jsonPath("$.abonos[0].saldoAntes").value(100000.0))
			.andExpect(jsonPath("$.abonos[0].saldoDespues").value(60000.0));
		mvc.perform(get("/api/v1/ventas/cuentas?estado=ABIERTA").cookie(admin)).andExpect(jsonPath("$.length()").value(1));
		mvc.perform(get("/api/v1/reportes/trabajos-por-facturar").cookie(admin))
			.andExpect(jsonPath("$.filas[0].pagado").value(40000.0))
			.andExpect(jsonPath("$.filas[0].falta").value(60000.0));
		String facturada = texto(mvc.perform(json(post("/api/v1/ventas/cuentas/" + cuenta + "/facturar").cookie(admin), "{}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.resumen.estado").value("FACTURADA")));
		String factura = JsonPath.read(facturada, "$.resumen.factura");
		mvc.perform(get("/api/v1/ventas/" + factura).cookie(admin))
			.andExpect(jsonPath("$.total").value(100000.0))
			.andExpect(jsonPath("$.saldo").value(60000.0));

		// Desperdicio: se registra cuando se quiera, sin trabajo ni cliente; uno se anula
		mvc.perform(json(post("/api/v1/inventario/desperdicios").cookie(admin), """
				{"item":"%s","cantidad":25,"en":"CM"}
				""".formatted(vinilo)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.cantidad").value(0.25))
			.andExpect(jsonPath("$.costo").value(2500.0));
		String suelto = leer(mvc.perform(json(post("/api/v1/inventario/desperdicios").cookie(admin), """
				{"item":"%s","cantidad":1,"en":"M","motivo":"Se arrugó"}
				""".formatted(vinilo))).andExpect(status().isCreated()), "$.codigo");
		mvc.perform(json(post("/api/v1/inventario/desperdicios/" + suelto + "/anular").cookie(admin), """
				{"motivo":"Error"}
				""")).andExpect(jsonPath("$.estado").value("ANULADO"));
		mvc.perform(get("/api/v1/inventario/desperdicios").cookie(admin)).andExpect(jsonPath("$.length()").value(2));
		mvc.perform(get("/api/v1/reportes/finanzas").cookie(admin))
			.andExpect(jsonPath("$.filas[10].concepto").value("Pérdida por desperdicio en el periodo"))
			.andExpect(jsonPath("$.filas[10].valor").value(2500.0));
		mvc.perform(get("/api/v1/reportes/tablero").cookie(admin)).andExpect(jsonPath("$.desperdicioMes").value(2500.0));

		mvc.perform(get("/api/v1/reportes/desperdicio").cookie(admin))
			.andExpect(jsonPath("$.filas[0].total").value(2500.0));

		// Material usado: se anota a una linea de la venta; no es perdida
		mvc.perform(get("/api/v1/ventas/" + factura + "/material").cookie(admin))
			.andExpect(jsonPath("$[0].estado").value("NO_APLICA"));
		mvc.perform(json(post("/api/v1/inventario/desperdicios").cookie(admin), """
				{"item":"%s","cantidad":50,"en":"CM","causa":"USO","venta":"%s","linea":1}
				""".formatted(vinilo, factura)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.causa").value("USO"))
			.andExpect(jsonPath("$.trabajo").value("Aviso 120 x 100"));
		mvc.perform(get("/api/v1/ventas/" + factura + "/material").cookie(admin))
			.andExpect(jsonPath("$[0].estado").value("DESCONTADO"))
			.andExpect(jsonPath("$[0].materiales[0].origen").value("ANOTADO"))
			.andExpect(jsonPath("$[0].materiales[0].cantidad").value(0.5));
		mvc.perform(get("/api/v1/reportes/tablero").cookie(admin)).andExpect(jsonPath("$.desperdicioMes").value(2500.0));
		mvc.perform(get("/api/v1/ventas/material-pendiente").cookie(admin)).andExpect(jsonPath("$.length()").value(0));
		mvc.perform(json(post("/api/v1/ventas/" + factura + "/lineas/1/sin-material").cookie(admin), """
				{"siempre":false}
				""")).andExpect(status().isNoContent());
	}

	private String texto(ResultActions resultado) throws Exception {
		return resultado.andReturn().getResponse().getContentAsString();
	}

	private String leer(ResultActions resultado, String ruta) throws Exception {
		return JsonPath.read(texto(resultado), ruta);
	}

	private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder peticion, String cuerpo) {
		return peticion.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
	}

}
