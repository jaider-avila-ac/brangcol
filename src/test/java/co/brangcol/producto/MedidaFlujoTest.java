package co.brangcol.producto;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
class MedidaFlujoTest extends PruebaIntegracion {

	@Autowired
	private MockMvc mvc;

	@Test
	void anchoFijoCobradoCompletoConMaterialUsado() throws Exception {
		String correo = "medidas@prueba.co";
		DatosPrueba.crearEmpresa(correo);
		MvcResult login = mvc.perform(json(post("/api/v1/auth/login"),
				"{\"correo\":\"" + correo + "\",\"contrasena\":\"" + DatosPrueba.CLAVE + "\"}"))
			.andReturn();
		Cookie cookie = login.getResponse().getCookie("bc_sesion");
		assertNotNull(cookie);
		Cookie admin = new Cookie("bc_sesion", cookie.getValue());
		List<String> bodegas = JsonPath.read(texto(mvc.perform(get("/api/v1/inventario/bodegas").cookie(admin))),
				"$[*].codigo");
		String bodega = bodegas.get(0);

		String vinilo = leer(mvc.perform(json(post("/api/v1/productos").cookie(admin), """
				{"tipo":"SIMPLE","nombre":"Vinilo blanco 120","unidad":"MTR","permiteFraccion":true,"precioVenta":0,
				 "inicial":{"bodega":"%s","cantidad":50,"costo":10000}}
				""".formatted(bodega))).andExpect(status().isCreated()), "$.codigo");
		String transparente = leer(mvc.perform(json(post("/api/v1/productos").cookie(admin), """
				{"tipo":"SIMPLE","nombre":"Vinilo transparente 120","unidad":"MTR","permiteFraccion":true,"precioVenta":0,
				 "inicial":{"bodega":"%s","cantidad":50,"costo":5000}}
				""".formatted(bodega))).andExpect(status().isCreated()), "$.codigo");
		String tinta = leer(mvc.perform(json(post("/api/v1/productos").cookie(admin), """
				{"tipo":"INSUMO","nombre":"Tinta eco solvente","unidad":"LTR","permiteFraccion":true,"precioVenta":0,
				 "inicial":{"bodega":"%s","cantidad":5,"costo":40000}}
				""".formatted(bodega))).andExpect(status().isCreated()), "$.codigo");
		String acrilico = leer(mvc.perform(json(post("/api/v1/productos").cookie(admin), """
				{"tipo":"SERVICIO","nombre":"Acrílico 3 mm","unidad":"94","precioVenta":0}
				""")).andExpect(status().isCreated()), "$.codigo");

		// Ancho fijo de 120 cm a 2 el cm2 con factores de precio; en litros no se permite
		mvc.perform(json(put("/api/v1/productos/" + vinilo + "/medida").cookie(admin), """
				{"formaCobro":"AREA","anchoFijo":120,"valorCm2":2,"factoresPrecio":[2,3,4,5,7,8]}
				""")).andExpect(status().isOk()).andExpect(jsonPath("$.anchoFijo").value(120));
		mvc.perform(json(put("/api/v1/productos/" + tinta + "/medida").cookie(admin), """
				{"formaCobro":"AREA","anchoFijo":100,"valorCm2":1}
				""")).andExpect(status().isBadRequest());
		mvc.perform(json(put("/api/v1/productos/" + acrilico + "/medida").cookie(admin), """
				{"formaCobro":"MEDIDA_FIJA"}
				""")).andExpect(status().isBadRequest());
		mvc.perform(get("/api/v1/productos/" + vinilo).cookie(admin)).andExpect(jsonPath("$.formaCobro").value("AREA"));

		// 115 x 80 se cobra 120 x 80 a 2 el cm2, con los factores de precio del producto
		mvc.perform(json(post("/api/v1/productos/medida/calcular").cookie(admin), """
				{"item":"%s","ancho":115,"alto":80}
				""".formatted(vinilo)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.anchoCobrado").value(120))
			.andExpect(jsonPath("$.base").value(19200))
			.andExpect(jsonPath("$.precios.length()").value(6));
		mvc.perform(json(put("/api/v1/productos/" + transparente + "/medida").cookie(admin), """
				{"formaCobro":"AREA","anchoFijo":120,"valorCm2":1,"factoresPrecio":[5,2,3,2]}
				""")).andExpect(jsonPath("$.factoresPrecio.length()").value(3));
		mvc.perform(json(put("/api/v1/productos/" + transparente + "/medida").cookie(admin), """
				{"formaCobro":"AREA","valorCm2":1,"factoresPrecio":[0]}
				""")).andExpect(status().isBadRequest());

		String cliente = leer(mvc.perform(json(post("/api/v1/terceros").cookie(admin), """
				{"tipoPersona":"JURIDICA","tipoDocumento":"31","numeroDocumento":"900777222","razonSocial":"Publicidad Norte",
				 "telefono":"3005551111","municipio":"08001","cliente":{"plazoDias":30}}
				""")).andExpect(status().isCreated()), "$.codigo");
		String venta = texto(mvc.perform(json(post("/api/v1/ventas").cookie(admin), """
				{"cliente":"%s","formaPago":"CREDITO","lineas":[
				  {"item":"%s","ancho":115,"alto":80,"cantidad":2,"precio":96000,"descripcion":"Aviso laminado","materiales":[{"item":"%s","cantidad":160,"en":"CM"}]},
				  {"descripcion":"Diseño","cantidad":1,"precio":50000,"materiales":[{"item":"%s","cantidad":250,"en":"ML"}]},
				  {"item":"%s","cantidad":1,"precio":100000}],
				 "pagos":[]}
				""".formatted(cliente, vinilo, transparente, tinta, acrilico))).andExpect(status().isCreated()));
		assertEquals(342000.0, ((Number) JsonPath.read(venta, "$.total")).doubleValue());
		assertEquals(1.6, ((Number) JsonPath.read(venta, "$.lineas[0].medida.materiales[0].cantidad")).doubleValue());

		// Eliminar: el vendido no se puede (se desactiva); uno sin uso si. Sin impuesto si no se envia
		mvc.perform(delete("/api/v1/productos/" + vinilo).cookie(admin)).andExpect(status().isConflict());
		String sinUso = leer(mvc.perform(json(post("/api/v1/productos").cookie(admin), """
				{"tipo":"SIMPLE","nombre":"Creado por error","unidad":"94","precioVenta":1300,"precioMinimo":1250,"impuesto":""}
				""")).andExpect(status().isCreated()).andExpect(jsonPath("$.impuesto").isEmpty())
			.andExpect(jsonPath("$.precioMinimo").value(1250)), "$.codigo");
		mvc.perform(json(post("/api/v1/productos").cookie(admin), """
				{"tipo":"SIMPLE","nombre":"Minimo negativo","unidad":"94","precioVenta":10,"precioMinimo":-1}
				""")).andExpect(status().isBadRequest());
		mvc.perform(delete("/api/v1/productos/" + sinUso).cookie(admin)).andExpect(status().isNoContent());
		mvc.perform(get("/api/v1/productos/" + sinUso).cookie(admin)).andExpect(status().isNotFound());
		assertEquals(0.25, ((Number) JsonPath.read(venta, "$.lineas[1].medida.materiales[0].cantidad")).doubleValue());

		mvc.perform(get("/api/v1/ventas/reglas-precio").cookie(admin))
			.andExpect(jsonPath("$.veCosto").value(true))
			.andExpect(jsonPath("$.autoriza").value(true));
		mvc.perform(json(post("/api/v1/productos/medida/calcular").cookie(admin), """
				{"item":"%s","alto":100}
				""".formatted(vinilo))).andExpect(jsonPath("$.costo").value(10000.0));
		mvc.perform(get("/api/v1/inventario/existencias?texto=Vinilo").cookie(admin))
			.andExpect(jsonPath("$.content[?(@.nombre == 'Vinilo blanco 120')].cantidad").value(48.4))
			.andExpect(jsonPath("$.content[?(@.nombre == 'Vinilo transparente 120')].cantidad").value(48.4));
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
