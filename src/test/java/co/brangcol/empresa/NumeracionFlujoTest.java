package co.brangcol.empresa;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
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
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import com.jayway.jsonpath.JsonPath;

import co.brangcol.DatosPrueba;
import co.brangcol.PruebaIntegracion;
import jakarta.servlet.http.Cookie;

@AutoConfigureMockMvc
class NumeracionFlujoTest extends PruebaIntegracion {

	@Autowired
	private MockMvc mvc;

	@Test
	void laFacturaSaleConElPrefijoYLosDigitosElegidos() throws Exception {
		String correo = "numeraciones@prueba.co";
		DatosPrueba.crearEmpresa(correo);
		MvcResult login = mvc.perform(json(post("/api/v1/auth/login"),
				"{\"correo\":\"" + correo + "\",\"contrasena\":\"" + DatosPrueba.CLAVE + "\"}"))
			.andReturn();
		Cookie cookie = login.getResponse().getCookie("bc_sesion");
		assertNotNull(cookie);
		Cookie admin = new Cookie("bc_sesion", cookie.getValue());

		String lista = mvc.perform(get("/api/v1/empresa/numeraciones").cookie(admin))
			.andExpect(status().isOk())
			.andReturn().getResponse().getContentAsString();
		List<String> factura = JsonPath.read(lista, "$[?(@.tipo == 'FACTURA_INTERNA')].codigo");
		String codigo = factura.get(0);

		mvc.perform(json(put("/api/v1/empresa/numeraciones/" + codigo).cookie(admin),
				"{\"prefijo\":\"fv-\",\"siguiente\":6,\"digitos\":6}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$[?(@.codigo == '" + codigo + "')].ejemplo").value("FV-000006"));

		mvc.perform(json(put("/api/v1/empresa/numeraciones/" + codigo).cookie(admin),
				"{\"prefijo\":\"FV-\",\"siguiente\":2}"))
			.andExpect(status().isBadRequest());

		String cajas = mvc.perform(get("/api/v1/tesoreria/cajas").cookie(admin)).andReturn().getResponse().getContentAsString();
		List<String> caja = JsonPath.read(cajas, "$[?(@.nombre == 'Caja general')].codigo");
		String medios = mvc.perform(get("/api/v1/tesoreria/medios-pago").cookie(admin)).andReturn().getResponse().getContentAsString();
		List<String> efectivo = JsonPath.read(medios, "$[?(@.nombre == 'Efectivo')].codigo");
		String venta = mvc.perform(json(post("/api/v1/ventas").cookie(admin), """
				{"lineas":[{"descripcion":"Aviso","cantidad":1,"precio":10000}],
				 "pagos":[{"medio":"%s","cuenta":"%s","valor":10000}]}
				""".formatted(efectivo.get(0), caja.get(0))))
			.andExpect(status().isCreated())
			.andReturn().getResponse().getContentAsString();
		assertEquals("FV-000006", JsonPath.read(venta, "$.numero"));
	}

	private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder peticion, String cuerpo) {
		return peticion.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
	}

}
