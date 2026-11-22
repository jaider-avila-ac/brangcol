package co.brangcol.producto;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.nullValue;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
class CatalogoCoherenteFlujoTest extends PruebaIntegracion {

	private static int contador = 0;

	@Autowired
	private MockMvc mvc;

	private Cookie admin;

	private String principal;

	@BeforeEach
	void iniciar() throws Exception {
		contador++;
		String correo = "catalogo" + contador + "@prueba.co";
		DatosPrueba.crearEmpresa(correo);
		MvcResult login = mvc.perform(json(post("/api/v1/auth/login"),
				"{\"correo\":\"" + correo + "\",\"contrasena\":\"" + DatosPrueba.CLAVE + "\"}"))
			.andReturn();
		Cookie cookie = login.getResponse().getCookie("bc_sesion");
		assertNotNull(cookie);
		admin = new Cookie("bc_sesion", cookie.getValue());
		principal = codigo(mvc.perform(get("/api/v1/inventario/bodegas").cookie(admin)).andReturn());
	}

	@Test
	void productoCreadoConDosResmasIniciales() throws Exception {
		String papel = codigo(mvc.perform(json(post("/api/v1/productos").cookie(admin), """
				{"tipo":"SIMPLE","nombre":"Papel bond carta","unidad":"ST","precioVenta":200,
				 "unidades":[{"unidad":"RM","factor":500,"precioVenta":18000,"paraCompra":true,"paraVenta":true}],
				 "inicial":{"bodega":"%s","cantidad":2,"presentacion":"RM","costo":20000}}
				""".formatted(principal)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.costoPromedio").value(40.0))
			.andReturn());

		mvc.perform(get("/api/v1/productos?texto=papel").cookie(admin))
			.andExpect(jsonPath("$.content[0].existencia").value(1000.0));
		mvc.perform(get("/api/v1/inventario/existencias/" + papel + "/bodegas").cookie(admin))
			.andExpect(jsonPath("$[0].cantidad").value(1000.0));
		mvc.perform(get("/api/v1/inventario/kardex/" + papel).cookie(admin))
			.andExpect(jsonPath("$.content[0].tipoNombre").value("Inventario inicial"))
			.andExpect(jsonPath("$.content[0].entrada").value(1000.0));

		mvc.perform(json(post("/api/v1/inventario/ajustes").cookie(admin), """
				{"clase":"AJUSTE","bodega":"%s","motivo":"Resma dañada","lineas":[{"item":"%s","sentido":"SALIDA","cantidad":1,"presentacion":"RM"}]}
				""".formatted(principal, papel)))
			.andExpect(status().isCreated());
		mvc.perform(get("/api/v1/productos?texto=papel&bodega=" + principal).cookie(admin))
			.andExpect(jsonPath("$.content[0].existencia").value(500.0));

		mvc.perform(json(put("/api/v1/productos/" + papel).cookie(admin), """
				{"tipo":"SIMPLE","nombre":"Papel bond carta","unidad":"ST","precioVenta":200,"manejaInventario":false}
				"""))
			.andExpect(status().isConflict());
	}

	@Test
	void productoSinControlDeInventario() throws Exception {
		mvc.perform(json(post("/api/v1/productos").cookie(admin), """
				{"tipo":"SIMPLE","nombre":"Artículo por encargo","unidad":"94","precioVenta":5000,"manejaInventario":false}
				"""))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.manejaInventario").value(false));
		mvc.perform(get("/api/v1/productos?texto=encargo").cookie(admin))
			.andExpect(jsonPath("$.content[0].existencia").value(nullValue()));
		mvc.perform(json(post("/api/v1/productos").cookie(admin), """
				{"tipo":"SIMPLE","nombre":"Otro encargo","unidad":"94","precioVenta":5000,"manejaInventario":false,
				 "inicial":{"bodega":"%s","cantidad":3}}
				""".formatted(principal)))
			.andExpect(status().isBadRequest());
		mvc.perform(get("/api/v1/productos?texto=otro").cookie(admin))
			.andExpect(jsonPath("$.content", hasSize(0)));
	}

	@Test
	void unProductoConDosProveedores() throws Exception {
		String papel = codigo(mvc.perform(json(post("/api/v1/productos").cookie(admin), """
				{"tipo":"INSUMO","nombre":"Papel bond carta","unidad":"ST","precioVenta":0}
				""")).andReturn());
		String norte = proveedor("900111222", "Papeles del Norte SAS");
		String caribe = proveedor("900333444", "Distribuidora Caribe SAS");

		mvc.perform(json(put("/api/v1/productos/" + papel + "/proveedores/" + norte).cookie(admin), """
				{"codigoProveedor":"PB-500","ultimoCosto":42}
				"""))
			.andExpect(jsonPath("$", hasSize(1)));
		mvc.perform(json(put("/api/v1/productos/" + papel + "/proveedores/" + caribe).cookie(admin), """
				{"ultimoCosto":39}
				"""))
			.andExpect(jsonPath("$", hasSize(2)))
			.andExpect(jsonPath("$[0].nombre").value("Distribuidora Caribe SAS"))
			.andExpect(jsonPath("$[1].codigoProveedor").value("PB-500"));
		mvc.perform(delete("/api/v1/productos/" + papel + "/proveedores/" + norte).cookie(admin))
			.andExpect(jsonPath("$", hasSize(1)));
	}

	private String proveedor(String nit, String nombre) throws Exception {
		return codigo(mvc.perform(json(post("/api/v1/terceros").cookie(admin), """
				{"tipoPersona":"JURIDICA","tipoDocumento":"31","numeroDocumento":"%s","razonSocial":"%s",
				 "telefono":"3001234567","municipio":"08001","proveedor":{"plazoDias":30}}
				""".formatted(nit, nombre)))
			.andExpect(status().isCreated())
			.andReturn());
	}

	private String codigo(MvcResult resultado) throws Exception {
		return resultado.getResponse().getContentAsString().split("\"codigo\":\"")[1].substring(0, 12);
	}

	private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder peticion, String cuerpo) {
		return peticion.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
	}

}
