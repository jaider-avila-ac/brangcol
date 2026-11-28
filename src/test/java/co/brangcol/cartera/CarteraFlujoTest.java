package co.brangcol.cartera;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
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
class CarteraFlujoTest extends PruebaIntegracion {

	private static int contador = 0;

	@Autowired
	private MockMvc mvc;

	private Cookie admin;

	private String cliente;

	private String caja;

	private String efectivo;

	@BeforeEach
	void iniciar() throws Exception {
		contador++;
		String correo = "cartera" + contador + "@prueba.co";
		DatosPrueba.crearEmpresa(correo);
		MvcResult login = mvc.perform(json(post("/api/v1/auth/login"),
				"{\"correo\":\"" + correo + "\",\"contrasena\":\"" + DatosPrueba.CLAVE + "\"}"))
			.andReturn();
		Cookie cookie = login.getResponse().getCookie("bc_sesion");
		assertNotNull(cookie);
		admin = new Cookie("bc_sesion", cookie.getValue());
		cliente = leer(mvc.perform(json(post("/api/v1/terceros").cookie(admin), """
				{"tipoPersona":"NATURAL","tipoDocumento":"13","numeroDocumento":"72000111","nombres":"Juan","apellidos":"Gómez",
				 "telefono":"3005551111","municipio":"08001","cliente":{"plazoDias":30}}
				""")).andExpect(status().isCreated()).andReturn(), "$.codigo");
		List<String> cajas = JsonPath.read(texto(mvc.perform(get("/api/v1/tesoreria/cajas").cookie(admin)).andReturn()),
				"$[?(@.nombre == 'Caja general')].codigo");
		caja = cajas.get(0);
		List<String> medios = JsonPath.read(
				texto(mvc.perform(get("/api/v1/tesoreria/medios-pago").cookie(admin)).andReturn()),
				"$[?(@.nombre == 'Efectivo')].codigo");
		efectivo = medios.get(0);
	}

	@Test
	void ejemploDeSaldosYSaldoAFavor() throws Exception {
		String a = credito("Diseño de marca", 500000);
		credito("Pendones", 300000);

		String recibo = leer(mvc.perform(json(post("/api/v1/cartera/recibos").cookie(admin), """
				{"cliente":"%s","medios":[{"medio":"%s","cuenta":"%s","valor":200000}],"facturas":[{"factura":"%s","valor":200000}]}
				""".formatted(cliente, efectivo, caja, a)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.numero").value("RC0001"))
			.andExpect(jsonPath("$.facturas", hasSize(1)))
			.andReturn(), "$.codigo");

		mvc.perform(json(post("/api/v1/cartera/recibos").cookie(admin), """
				{"cliente":"%s","medios":[{"medio":"%s","cuenta":"%s","valor":700000}]}
				""".formatted(cliente, efectivo, caja)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.facturas", hasSize(2)))
			.andExpect(jsonPath("$.aFavor").value(100000.0));

		String c = credito("Volantes", 150000);
		mvc.perform(json(post("/api/v1/cartera/clientes/" + cliente + "/saldo-favor/usar").cookie(admin),
				"{\"factura\":\"%s\",\"valor\":100000}".formatted(c)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.resumen.debe").value(50000.0))
			.andExpect(jsonPath("$.resumen.saldoFavor").value(0.0))
			.andExpect(jsonPath("$.facturas", hasSize(3)))
			.andExpect(jsonPath("$.recibos", hasSize(2)));

		mvc.perform(json(post("/api/v1/cartera/recibos/" + recibo + "/anular").cookie(admin), "{\"motivo\":\"Cheque devuelto\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.estado").value("ANULADO"));
		mvc.perform(get("/api/v1/cartera/clientes/" + cliente).cookie(admin))
			.andExpect(jsonPath("$.resumen.debe").value(250000.0));
		mvc.perform(get("/api/v1/cartera/edades").cookie(admin))
			.andExpect(jsonPath("$.clientes", hasSize(1)))
			.andExpect(jsonPath("$.totales.total").value(250000.0));
	}

	@Test
	void anticipoDevolucionYNotas() throws Exception {
		mvc.perform(json(post("/api/v1/cartera/recibos").cookie(admin), """
				{"cliente":"%s","anticipo":true,"medios":[{"medio":"%s","cuenta":"%s","valor":30000}]}
				""".formatted(cliente, efectivo, caja)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.tipo").value("ANTICIPO"))
			.andExpect(jsonPath("$.aFavor").value(30000.0));
		mvc.perform(json(post("/api/v1/cartera/clientes/" + cliente + "/saldo-favor/devolver").cookie(admin), """
				{"valor":30000,"cuenta":"%s","medio":"%s"}
				""".formatted(caja, efectivo)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.resumen.saldoFavor").value(0.0));

		String venta = credito("Tarjetas", 80000);
		mvc.perform(json(post("/api/v1/ventas/" + venta + "/notas").cookie(admin), """
				{"tipo":"CREDITO","concepto":3,"motivo":"Rebaja acordada","lineas":[{"descripcion":"Rebaja","valor":10000}]}
				"""))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.saldo").value(70000.0))
			.andExpect(jsonPath("$.notas", hasSize(1)))
			.andExpect(jsonPath("$.notas[0].numero").value("NC0001"));
		mvc.perform(json(post("/api/v1/ventas/" + venta + "/notas").cookie(admin), """
				{"tipo":"DEBITO","concepto":1,"motivo":"Intereses de mora","lineas":[{"descripcion":"Intereses","valor":2000}]}
				"""))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.saldo").value(72000.0));
		mvc.perform(json(post("/api/v1/ventas/" + venta + "/notas").cookie(admin), """
				{"tipo":"CREDITO","motivo":"no","lineas":[{"descripcion":"x","valor":1}]}
				"""))
			.andExpect(status().isBadRequest());
	}

	private String credito(String descripcion, int precio) throws Exception {
		return leer(mvc.perform(json(post("/api/v1/ventas").cookie(admin), """
				{"cliente":"%s","formaPago":"CREDITO","lineas":[{"descripcion":"%s","cantidad":1,"precio":%d}]}
				""".formatted(cliente, descripcion, precio))).andExpect(status().isCreated()).andReturn(), "$.codigo");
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
