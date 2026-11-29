package co.brangcol.compras;

import static org.hamcrest.Matchers.hasSize;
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
class OrdenCompraFlujoTest extends PruebaIntegracion {

	@Autowired
	private MockMvc mvc;

	@Test
	void ordenCompraYRecepcionPorPartes() throws Exception {
		String correo = "ordenes@prueba.co";
		DatosPrueba.crearEmpresa(correo);
		MvcResult login = mvc.perform(json(post("/api/v1/auth/login"),
				"{\"correo\":\"" + correo + "\",\"contrasena\":\"" + DatosPrueba.CLAVE + "\"}"))
			.andReturn();
		Cookie cookie = login.getResponse().getCookie("bc_sesion");
		assertNotNull(cookie);
		Cookie admin = new Cookie("bc_sesion", cookie.getValue());

		String proveedor = leer(mvc.perform(json(post("/api/v1/terceros").cookie(admin), """
				{"tipoPersona":"JURIDICA","tipoDocumento":"31","numeroDocumento":"900555999","razonSocial":"Papeles del Sur SAS",
				 "telefono":"3005551111","municipio":"08001","proveedor":{"plazoDias":30}}
				""")).andExpect(status().isCreated()).andReturn(), "$.codigo");
		String papel = leer(mvc.perform(json(post("/api/v1/productos").cookie(admin), """
				{"tipo":"SIMPLE","nombre":"Papel carta","unidad":"94","precioVenta":100,
				 "unidades":[{"unidad":"RM","factor":500,"precioVenta":45000,"paraCompra":true,"paraVenta":true}]}
				""")).andExpect(status().isCreated()).andReturn(), "$.codigo");

		String orden = leer(mvc.perform(json(post("/api/v1/compras/ordenes").cookie(admin), """
				{"proveedor":"%s","lineas":[{"item":"%s","presentacion":"RM","cantidad":8,"costo":20000}]}
				""".formatted(proveedor, papel)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.numero").value("OC0001"))
			.andExpect(jsonPath("$.total").value(160000.0))
			.andReturn(), "$.codigo");
		mvc.perform(json(put("/api/v1/compras/ordenes/" + orden).cookie(admin), """
				{"proveedor":"%s","lineas":[{"item":"%s","presentacion":"RM","cantidad":10,"costo":20000}]}
				""".formatted(proveedor, papel)))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.revision").value(2))
			.andExpect(jsonPath("$.lineas[0].presentacion").value("RM"));

		String compra = leer(mvc.perform(json(post("/api/v1/compras").cookie(admin), """
				{"orden":"%s","formaPago":"CREDITO","recibida":false,"lineas":[{"ordenLinea":1,"cantidad":6}]}
				""".formatted(orden)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.estadoRecepcion").value("PENDIENTE"))
			.andExpect(jsonPath("$.ordenNumero").value("OC0001"))
			.andExpect(jsonPath("$.lineas[0].recibida").value(0.0))
			.andReturn(), "$.codigo");

		mvc.perform(json(post("/api/v1/compras/" + compra + "/recepciones").cookie(admin), """
				{"lineas":[{"orden":1,"cantidad":2}]}
				"""))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.estadoRecepcion").value("PARCIAL"))
			.andExpect(jsonPath("$.lineas[0].recibida").value(2.0))
			.andExpect(jsonPath("$.recepciones", hasSize(1)));
		String recibida = leer(mvc.perform(json(post("/api/v1/compras/" + compra + "/recepciones").cookie(admin), "{}"))
			.andExpect(jsonPath("$.estadoRecepcion").value("RECIBIDA"))
			.andReturn(), "$.recepciones[1].codigo");
		mvc.perform(json(post("/api/v1/compras/recepciones/" + recibida + "/anular").cookie(admin), "{\"motivo\":\"Llego otra referencia\"}"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.estadoRecepcion").value("PARCIAL"));

		mvc.perform(get("/api/v1/compras/ordenes/" + orden).cookie(admin))
			.andExpect(jsonPath("$.estado").value("PARCIAL"))
			.andExpect(jsonPath("$.lineas[0].comprada").value(6.0))
			.andExpect(jsonPath("$.compras", hasSize(1)));
		mvc.perform(get("/api/v1/compras?porRecibir=true").cookie(admin))
			.andExpect(jsonPath("$.content", hasSize(1)));
		mvc.perform(get("/api/v1/compras/ordenes?soloPendientes=true").cookie(admin))
			.andExpect(jsonPath("$.content", hasSize(1)));
		List<Object> existencias = JsonPath.read(mvc.perform(get("/api/v1/productos?texto=Papel").cookie(admin)).andReturn()
			.getResponse().getContentAsString(), "$.content[?(@.codigo == '" + papel + "')].existencia");
		assertNotNull(existencias);
		// Orden sin proveedor y orden de reposicion
		mvc.perform(json(post("/api/v1/compras/ordenes").cookie(admin), """
				{"tipo":"REPOSICION","lineas":[{"item":"%s","cantidad":3}]}
				""".formatted(papel)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.tipo").value("REPOSICION"))
			.andExpect(jsonPath("$.proveedor").doesNotExist());
		mvc.perform(get("/api/v1/compras/reposicion").cookie(admin)).andExpect(status().isOk());

		// Rollo que no trae siempre lo mismo: se compra por rollo y entran los metros que trajo
		String banner = leer(mvc.perform(json(post("/api/v1/productos").cookie(admin), """
				{"tipo":"SIMPLE","nombre":"Banner 13 oz","unidad":"MTR","permiteFraccion":true,"precioVenta":0,
				 "unidades":[{"unidad":"RO","factor":50,"paraCompra":true,"paraVenta":false,"contenidoVariable":true}]}
				""")).andExpect(status().isCreated()).andExpect(jsonPath("$.unidades[0].contenidoVariable").value(true)).andReturn(), "$.codigo");
		mvc.perform(json(post("/api/v1/compras").cookie(admin), """
				{"proveedor":"%s","formaPago":"CREDITO","recibida":true,
				 "lineas":[{"item":"%s","presentacion":"RO","cantidad":1,"costo":450000,"contenido":45.7}]}
				""".formatted(proveedor, banner)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.lineas[0].contenido").value(45.7))
			.andExpect(jsonPath("$.lineas[0].unidadBase").value("m"));
		mvc.perform(get("/api/v1/productos?texto=Banner").cookie(admin))
			.andExpect(jsonPath("$.content[0].existencia").value(45.7));
	}

	private String leer(MvcResult resultado, String ruta) throws Exception {
		return JsonPath.read(resultado.getResponse().getContentAsString(), ruta);
	}

	private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder peticion, String cuerpo) {
		return peticion.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
	}

}
