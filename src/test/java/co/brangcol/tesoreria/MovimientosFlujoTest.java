package co.brangcol.tesoreria;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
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
class MovimientosFlujoTest extends PruebaIntegracion {

	private static int contador = 0;

	@Autowired
	private MockMvc mvc;

	private Cookie admin;

	private String caja;

	private String efectivo;

	@BeforeEach
	void iniciar() throws Exception {
		contador++;
		String correo = "movimientos" + contador + "@prueba.co";
		DatosPrueba.crearEmpresa(correo);
		MvcResult login = mvc.perform(json(post("/api/v1/auth/login"),
				"{\"correo\":\"" + correo + "\",\"contrasena\":\"" + DatosPrueba.CLAVE + "\"}"))
			.andReturn();
		Cookie cookie = login.getResponse().getCookie("bc_sesion");
		assertNotNull(cookie);
		admin = new Cookie("bc_sesion", cookie.getValue());
		List<String> cajas = JsonPath.read(texto(mvc.perform(get("/api/v1/tesoreria/cajas").cookie(admin)).andReturn()),
				"$[?(@.nombre == 'Caja general')].codigo");
		caja = cajas.get(0);
		List<String> medios = JsonPath.read(
				texto(mvc.perform(get("/api/v1/tesoreria/medios-pago").cookie(admin)).andReturn()),
				"$[?(@.nombre == 'Efectivo')].codigo");
		efectivo = medios.get(0);
	}

	@Test
	void ingresoGastoTrasladoYFlujo() throws Exception {
		String conceptos = texto(mvc.perform(get("/api/v1/tesoreria/conceptos").cookie(admin)).andReturn());
		List<String> intereses = JsonPath.read(conceptos, "$..[?(@.nombre == 'Intereses recibidos')].codigo");
		List<String> arriendo = JsonPath.read(conceptos, "$..[?(@.nombre == 'Arriendo del local')].codigo");
		List<String> fuertes = JsonPath.read(texto(mvc.perform(json(post("/api/v1/tesoreria/cajas").cookie(admin), """
				{"tipo":"CAJA_GENERAL","nombre":"Caja fuerte"}
				""")).andExpect(status().is2xxSuccessful()).andReturn()), "$[?(@.nombre == 'Caja fuerte')].codigo");
		String fuerte = fuertes.get(0);

		mvc.perform(json(post("/api/v1/tesoreria/ingresos").cookie(admin), """
				{"concepto":"%s","valor":30000,"cuenta":"%s","medio":"%s","descripcion":"Intereses del CDT"}
				""".formatted(intereses.get(0), caja, efectivo)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.tipo").value("INGRESO"))
			.andExpect(jsonPath("$.numero").value("CI0001"));
		String gasto = leer(mvc.perform(json(post("/api/v1/tesoreria/gastos").cookie(admin), """
				{"concepto":"%s","valor":40000,"cuenta":"%s","medio":"%s","descripcion":"Arriendo de noviembre"}
				""".formatted(arriendo.get(0), caja, efectivo)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.concepto").value("Arriendo del local"))
			.andReturn(), "$.codigo");
		mvc.perform(json(post("/api/v1/tesoreria/traslados").cookie(admin), """
				{"origen":"%s","destino":"%s","valor":10000,"medio":"%s"}
				""".formatted(caja, fuerte, efectivo)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.cuenta").value("Caja general → Caja fuerte"));
		mvc.perform(json(post("/api/v1/tesoreria/traslados").cookie(admin), """
				{"origen":"%s","destino":"%s","valor":10000,"medio":"%s"}
				""".formatted(caja, caja, efectivo)))
			.andExpect(status().isBadRequest());

		mvc.perform(get("/api/v1/tesoreria/movimientos").cookie(admin))
			.andExpect(jsonPath("$.content", hasSize(3)));
		String hoy = LocalDate.now().toString();
		mvc.perform(get("/api/v1/tesoreria/flujo?desde=" + hoy + "&hasta=" + hoy).cookie(admin))
			.andExpect(jsonPath("$.entradas").value(30000.0))
			.andExpect(jsonPath("$.salidas").value(40000.0))
			.andExpect(jsonPath("$.saldoFinal").value(-10000.0))
			.andExpect(jsonPath("$.lineas", hasSize(2)));

		mvc.perform(json(post("/api/v1/tesoreria/movimientos/GASTO/" + gasto + "/anular").cookie(admin),
				"{\"motivo\":\"Registrado dos veces\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.estado").value("ANULADO"));
		mvc.perform(get("/api/v1/tesoreria/flujo?desde=" + hoy + "&hasta=" + hoy).cookie(admin))
			.andExpect(jsonPath("$.salidas").value(0.0));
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
