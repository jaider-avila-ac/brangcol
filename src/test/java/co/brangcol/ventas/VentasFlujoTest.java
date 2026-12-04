package co.brangcol.ventas;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

import co.brangcol.DatosPrueba;
import co.brangcol.PruebaIntegracion;
import jakarta.servlet.http.Cookie;

@AutoConfigureMockMvc
class VentasFlujoTest extends PruebaIntegracion {

	private static int contador = 0;

	@Autowired
	private MockMvc mvc;

	private Cookie admin;

	private String cliente;

	private String papel;

	private String cajaGeneral;

	private String efectivo;

	@BeforeEach
	void iniciar() throws Exception {
		contador++;
		String correo = "ventas" + contador + "@prueba.co";
		DatosPrueba.crearEmpresa(correo);
		MvcResult login = mvc.perform(json(post("/api/v1/auth/login"),
				"{\"correo\":\"" + correo + "\",\"contrasena\":\"" + DatosPrueba.CLAVE + "\"}"))
			.andReturn();
		Cookie cookie = login.getResponse().getCookie("bc_sesion");
		assertNotNull(cookie);
		admin = new Cookie("bc_sesion", cookie.getValue());

		cliente = leer(mvc.perform(json(post("/api/v1/terceros").cookie(admin), """
				{"tipoPersona":"JURIDICA","tipoDocumento":"31","numeroDocumento":"900777111","razonSocial":"Colegio San José",
				 "telefono":"3005551111","municipio":"08001","cliente":{"plazoDias":30}}
				""")).andExpect(status().isCreated()).andReturn(), "$.codigo");
		List<String> iva = JsonPath.read(texto(mvc.perform(get("/api/v1/impuestos").cookie(admin)).andReturn()),
				"$[?(@.tarifa == 19)].codigo");
		List<String> bodegas = JsonPath.read(
				texto(mvc.perform(get("/api/v1/inventario/bodegas").cookie(admin)).andReturn()), "$[*].codigo");
		papel = leer(mvc.perform(json(post("/api/v1/productos").cookie(admin), """
				{"tipo":"SIMPLE","nombre":"Papel carta","unidad":"94","impuesto":"%s","precioVenta":100,
				 "unidades":[{"unidad":"RM","factor":500,"precioVenta":45000,"paraCompra":true,"paraVenta":true}],
				 "inicial":{"bodega":"%s","cantidad":5000,"costo":40}}
				""".formatted(iva.get(0), bodegas.get(0)))).andExpect(status().isCreated()).andReturn(), "$.codigo");
		List<String> cajas = JsonPath.read(texto(mvc.perform(get("/api/v1/tesoreria/cajas").cookie(admin)).andReturn()),
				"$[?(@.nombre == 'Caja general')].codigo");
		cajaGeneral = cajas.get(0);
		List<String> medios = JsonPath.read(
				texto(mvc.perform(get("/api/v1/tesoreria/medios-pago").cookie(admin)).andReturn()),
				"$[?(@.nombre == 'Efectivo')].codigo");
		efectivo = medios.get(0);
	}

	@Test
	void ventaRapidaConTurnoYAnulacion() throws Exception {
		List<String> pos = JsonPath.read(texto(mvc.perform(get("/api/v1/tesoreria/cajas").cookie(admin)).andReturn()),
				"$[?(@.nombre == 'Caja 1')].codigo");
		mvc.perform(json(post("/api/v1/tesoreria/turnos").cookie(admin), "{\"caja\":\"%s\",\"base\":50000}".formatted(pos.get(0))))
			.andExpect(status().isCreated());

		// 1 resma (45.000 + IVA) y 20 hojas (100 + IVA) = 53.550 + 2.380
		String venta = leer(mvc.perform(json(post("/api/v1/ventas").cookie(admin), """
				{"clase":"COMPROBANTE_POS","lineas":[{"item":"%s","presentacion":"RM","cantidad":1},{"item":"%s","cantidad":20}],
				 "pagos":[{"medio":"%s","valor":55930}]}
				""".formatted(papel, papel, efectivo)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.numero").value("POS0001"))
			.andExpect(jsonPath("$.total").value(55930.0))
			.andExpect(jsonPath("$.estadoPago").value("PAGADA"))
			.andExpect(jsonPath("$.consumidorFinal").value(true))
			.andExpect(jsonPath("$.pagos[0].cuenta").value("Caja 1"))
			.andReturn(), "$.codigo");

		// Ventas del dia: la lista de hoy y cuanto suman
		String hoy = java.time.LocalDate.now().toString();
		mvc.perform(get("/api/v1/ventas/del-dia?clase=COMPROBANTE_POS&fecha=" + hoy).cookie(admin))
			.andExpect(jsonPath("$.ventas").value(1))
			.andExpect(jsonPath("$.total").value(55930.0));
		mvc.perform(get("/api/v1/ventas?clase=COMPROBANTE_POS&fecha=" + hoy).cookie(admin))
			.andExpect(jsonPath("$.content", hasSize(1)));
		mvc.perform(get("/api/v1/ventas?clase=COMPROBANTE_POS&fecha=2020-01-01").cookie(admin))
			.andExpect(jsonPath("$.content", hasSize(0)));

		mvc.perform(json(post("/api/v1/ventas").cookie(admin), """
				{"lineas":[{"item":"%s","cantidad":1}],"pagos":[{"medio":"%s","valor":5}]}
				""".formatted(papel, efectivo)))
			.andExpect(status().isUnprocessableEntity());

		mvc.perform(json(post("/api/v1/ventas/" + venta + "/anular").cookie(admin), "{\"motivo\":\"Cliente arrepentido\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.estado").value("ANULADA"))
			.andExpect(jsonPath("$.pagos", hasSize(0)));
		mvc.perform(get("/api/v1/ventas?clase=COMPROBANTE_POS").cookie(admin))
			.andExpect(jsonPath("$.content", hasSize(1)));
		// La anulada sigue en la lista pero no suma en el dia
		mvc.perform(get("/api/v1/ventas/del-dia?clase=COMPROBANTE_POS&fecha=" + hoy).cookie(admin))
			.andExpect(jsonPath("$.ventas").value(0))
			.andExpect(jsonPath("$.total").value(0));
	}

	@Test
	void cotizacionCorregidaYFacturadaACredito() throws Exception {
		String cotizacion = leer(mvc.perform(json(post("/api/v1/cotizaciones").cookie(admin), """
				{"cliente":"%s","vigencia":10,"mostrarTotal":false,"lineas":[{"item":"%s","presentacion":"RM","cantidad":10}]}
				""".formatted(cliente, papel)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.numero").value("COT0001"))
			.andExpect(jsonPath("$.mostrarTotal").value(false))
			.andExpect(jsonPath("$.lineas[0].presentacion").value("RM"))
			.andReturn(), "$.codigo");

		// Una linea escrita a mano con detalle largo (mas de 500 caracteres)
		String detalle = "Pendon 100 x 70\n" + "Impresion full color con ojaletes. ".repeat(20);
		mvc.perform(json(post("/api/v1/cotizaciones").cookie(admin), """
				{"cliente":"%s","lineas":[{"descripcion":"%s","cantidad":1,"precio":50000}]}
				""".formatted(cliente, detalle.replace("\n", "\\n"))))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.lineas[0].descripcion").value(detalle.trim()));

		mvc.perform(json(put("/api/v1/cotizaciones/" + cotizacion).cookie(admin), """
				{"cliente":"%s","vigencia":15,"mostrarTotal":true,"lineas":[{"item":"%s","presentacion":"RM","cantidad":10,"precio":40000},
				 {"descripcion":"Entrega a domicilio","cantidad":1,"precio":8000}]}
				""".formatted(cliente, papel)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.revision").value(2))
			.andExpect(jsonPath("$.total").value(484000.0))
			.andExpect(jsonPath("$.revisiones", hasSize(1)))
			.andExpect(jsonPath("$.revisiones[0].datos.total").value(535500.0));

		mvc.perform(json(post("/api/v1/ventas").cookie(admin), """
				{"cotizacion":"%s","formaPago":"CREDITO","lineas":[{"cotizacionLinea":1,"cantidad":4}],
				 "pagos":[{"medio":"%s","cuenta":"%s","valor":40000}]}
				""".formatted(cotizacion, efectivo, cajaGeneral)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.numero").value("FV0001"))
			.andExpect(jsonPath("$.cliente").value("COLEGIO SAN JOSÉ"))
			.andExpect(jsonPath("$.total").value(190400.0))
			.andExpect(jsonPath("$.saldo").value(150400.0))
			.andExpect(jsonPath("$.cotizacionNumero").value("COT0001"));

		mvc.perform(get("/api/v1/cotizaciones/" + cotizacion).cookie(admin))
			.andExpect(jsonPath("$.estado").value("FACTURADA_PARCIAL"))
			.andExpect(jsonPath("$.lineas[0].facturada").value(4.0))
			.andExpect(jsonPath("$.facturas", hasSize(1)));
		mvc.perform(json(put("/api/v1/cotizaciones/" + cotizacion).cookie(admin), """
				{"cliente":"%s","lineas":[{"item":"%s","cantidad":1}]}
				""".formatted(cliente, papel)))
			.andExpect(status().isConflict());
	}

	@Test
	void documentosYNotificaciones() throws Exception {
		mvc.perform(get("/api/v1/empresa/documentos").cookie(admin))
			.andExpect(jsonPath("$.diseno").value("CLASICO"))
			.andExpect(jsonPath("$.impresionVentaRapida").value("TIRILLA"));
		mvc.perform(json(put("/api/v1/empresa/documentos").cookie(admin), """
				{"diseno":"FRANJA","mensaje":"Nequi 300 123 4567","impresionVentaRapida":"TIRILLA","impresionFactura":"MEDIA_CARTA"}
				"""))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.diseno").value("FRANJA"))
			.andExpect(jsonPath("$.mensaje").value("Nequi 300 123 4567"));
		mvc.perform(json(put("/api/v1/empresa/documentos").cookie(admin), """
				{"diseno":"OTRO","impresionVentaRapida":"TIRILLA","impresionFactura":"CARTA"}
				"""))
			.andExpect(status().isBadRequest());
		mvc.perform(get("/api/v1/ventas/vendedores").cookie(admin))
			.andExpect(jsonPath("$", hasSize(1)));
		mvc.perform(get("/api/v1/notificaciones").cookie(admin))
			.andExpect(jsonPath("$.noLeidas").value(0));
	}

	private String leer(MvcResult resultado, String ruta) throws Exception {
		return JsonPath.read(texto(resultado), ruta);
	}

	private String texto(MvcResult resultado) throws Exception {
		return resultado.getResponse().getContentAsString();
	}

	private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder peticion, String cuerpo) {
		return peticion.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
	}

}
