package co.brangcol.tesoreria;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import co.brangcol.DatosPrueba;
import co.brangcol.PruebaIntegracion;
import jakarta.servlet.http.Cookie;

@AutoConfigureMockMvc
class TesoreriaFlujoTest extends PruebaIntegracion {

	private static int contador = 0;

	@Autowired
	private MockMvc mvc;

	private Cookie admin;

	@BeforeEach
	void iniciar() throws Exception {
		contador++;
		String correo = "tesoreria" + contador + "@prueba.co";
		DatosPrueba.crearEmpresa(correo);
		MvcResult login = mvc.perform(json(post("/api/v1/auth/login"),
				"{\"correo\":\"" + correo + "\",\"contrasena\":\"" + DatosPrueba.CLAVE + "\"}"))
			.andReturn();
		Cookie cookie = login.getResponse().getCookie("bc_sesion");
		assertNotNull(cookie);
		admin = new Cookie("bc_sesion", cookie.getValue());
	}

	@Test
	void cajasBancosYMediosDePago() throws Exception {
		mvc.perform(get("/api/v1/tesoreria/cajas").cookie(admin))
			.andExpect(jsonPath("$[*].nombre", hasItem("Caja 1")))
			.andExpect(jsonPath("$[*].nombre", hasItem("Caja general")));

		mvc.perform(json(post("/api/v1/tesoreria/cajas").cookie(admin), """
				{"tipo":"BANCO","nombre":"Bancolombia ahorros","banco":"Bancolombia","numeroCuenta":"123-456789-01","tipoCuenta":"AHORROS"}
				"""))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[?(@.nombre == 'Bancolombia ahorros')].banco").value("Bancolombia"))
			.andExpect(jsonPath("$[?(@.nombre == 'Bancolombia ahorros')].saldo").value(0));
		mvc.perform(json(post("/api/v1/tesoreria/cajas").cookie(admin), """
				{"tipo":"CAJA_MENOR","nombre":"Caja menor oficina"}
				"""))
			.andExpect(status().isBadRequest());
		String banco = mvc.perform(get("/api/v1/tesoreria/cajas").cookie(admin)).andReturn().getResponse()
			.getContentAsString().split("\"codigo\":\"")[3].substring(0, 12);

		mvc.perform(get("/api/v1/parametros/medios-pago").cookie(admin))
			.andExpect(jsonPath("$[0].esEfectivo").value(true));
		mvc.perform(json(post("/api/v1/tesoreria/medios-pago").cookie(admin), """
				{"nombre":"Bold","medioDian":"48","cuenta":"%s","requiereReferencia":true}
				""".formatted(banco)))
			.andExpect(jsonPath("$[?(@.nombre == 'Bold')].requiereReferencia").value(true));
	}

	@Test
	void conceptosConCuentaContable() throws Exception {
		mvc.perform(get("/api/v1/contabilidad/cuentas?texto=papel").cookie(admin))
			.andExpect(jsonPath("$[0].codigo").value("519530"));
		String conceptos = mvc.perform(get("/api/v1/tesoreria/conceptos").cookie(admin)).andReturn().getResponse()
			.getContentAsString();
		String varios = conceptos.split("\"nombre\":\"Gastos varios\"")[0];
		String gastosVarios = varios.substring(varios.lastIndexOf("\"codigo\":\"") + 10, varios.lastIndexOf("\"codigo\":\"") + 22);

		mvc.perform(json(post("/api/v1/tesoreria/conceptos").cookie(admin), """
				{"nombre":"Aseo","tipo":"EGRESO","padre":"%s"}
				""".formatted(gastosVarios)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message").value("Elija la cuenta contable del concepto"));
		mvc.perform(json(post("/api/v1/tesoreria/conceptos").cookie(admin), """
				{"nombre":"Aseo","tipo":"EGRESO","padre":"%s","cuentaContable":"519595"}
				""".formatted(gastosVarios)))
			.andExpect(jsonPath("$[?(@.nombre == 'Aseo')].cuentaContable").value("519595"));
	}

	@Test
	void turnoAbiertoYCerradoConArqueo() throws Exception {
		String cajas = mvc.perform(get("/api/v1/tesoreria/turnos/cajas").cookie(admin))
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].turno").value(nullValue()))
			.andReturn().getResponse().getContentAsString();
		String caja = cajas.split("\"caja\":\"")[1].substring(0, 12);

		String turno = mvc.perform(json(post("/api/v1/tesoreria/turnos").cookie(admin), """
				{"caja":"%s","base":50000}
				""".formatted(caja)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.turno.estado").value("ABIERTO"))
			.andReturn().getResponse().getContentAsString().split("\"codigo\":\"")[1].substring(0, 12);
		mvc.perform(get("/api/v1/tesoreria/turnos/cajas").cookie(admin))
			.andExpect(jsonPath("$[0].turno").value(turno))
			.andExpect(jsonPath("$[0].esMio").value(true));
		mvc.perform(json(post("/api/v1/tesoreria/turnos").cookie(admin), """
				{"caja":"%s","base":0}
				""".formatted(caja)))
			.andExpect(status().isConflict());

		mvc.perform(json(post("/api/v1/tesoreria/turnos/" + turno + "/cerrar").cookie(admin), """
				{"billetes":[{"denominacion":20000,"cantidad":2},{"denominacion":5000,"cantidad":2}],"observacion":"Cierre"}
				"""))
			.andExpect(jsonPath("$.turno.estado").value("CERRADO"))
			.andExpect(jsonPath("$.turno.efectivoEsperado").value(50000.0))
			.andExpect(jsonPath("$.turno.diferencia").value(0.0))
			.andExpect(jsonPath("$.arqueo", hasSize(2)));
		mvc.perform(json(post("/api/v1/tesoreria/turnos/" + turno + "/cerrar").cookie(admin), """
				{"billetes":[{"denominacion":3000,"cantidad":1}]}
				"""))
			.andExpect(status().isBadRequest());
		mvc.perform(get("/api/v1/tesoreria/turnos").cookie(admin))
			.andExpect(jsonPath("$.content[0].estado").value("CERRADO"));
	}

	private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder peticion, String cuerpo) {
		return peticion.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
	}

}
