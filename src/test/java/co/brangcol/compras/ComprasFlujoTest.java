package co.brangcol.compras;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.empty;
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
class ComprasFlujoTest extends PruebaIntegracion {

	private static int contador = 0;

	@Autowired
	private MockMvc mvc;

	private Cookie admin;

	private String proveedor;

	private String papel;

	private String caja;

	private String efectivo;

	@BeforeEach
	void iniciar() throws Exception {
		contador++;
		String correo = "compras" + contador + "@prueba.co";
		DatosPrueba.crearEmpresa(correo);
		MvcResult login = mvc.perform(json(post("/api/v1/auth/login"),
				"{\"correo\":\"" + correo + "\",\"contrasena\":\"" + DatosPrueba.CLAVE + "\"}"))
			.andReturn();
		Cookie cookie = login.getResponse().getCookie("bc_sesion");
		assertNotNull(cookie);
		admin = new Cookie("bc_sesion", cookie.getValue());

		proveedor = leer(mvc.perform(json(post("/api/v1/terceros").cookie(admin), """
				{"tipoPersona":"JURIDICA","tipoDocumento":"31","numeroDocumento":"900555111","razonSocial":"Papeles del Norte SAS",
				 "telefono":"3005551111","municipio":"08001","proveedor":{"plazoDias":30}}
				""")).andExpect(status().isCreated()).andReturn(), "$.codigo");
		List<String> iva = JsonPath.read(texto(mvc.perform(get("/api/v1/impuestos").cookie(admin)).andReturn()),
				"$[?(@.tarifa == 19)].codigo");
		papel = leer(mvc.perform(json(post("/api/v1/productos").cookie(admin), """
				{"tipo":"SIMPLE","nombre":"Papel carta","unidad":"94","impuesto":"%s","precioVenta":100,
				 "unidades":[{"unidad":"RM","factor":500,"precioVenta":45000,"paraCompra":true,"paraVenta":true}]}
				""".formatted(iva.get(0)))).andExpect(status().isCreated()).andReturn(), "$.codigo");
		List<String> cajas = JsonPath.read(texto(mvc.perform(get("/api/v1/tesoreria/cajas").cookie(admin)).andReturn()),
				"$[?(@.nombre == 'Caja general')].codigo");
		caja = cajas.get(0);
		List<String> medios = JsonPath.read(
				texto(mvc.perform(get("/api/v1/tesoreria/medios-pago").cookie(admin)).andReturn()),
				"$[?(@.nombre == 'Efectivo')].codigo");
		efectivo = medios.get(0);
	}

	@Test
	void creditoConAbonoYDevolucion() throws Exception {
		String compra = leer(mvc.perform(json(post("/api/v1/compras").cookie(admin), """
				{"proveedor":"%s","factura":"fe-100","formaPago":"CREDITO","abono":10000,"cuenta":"%s","medio":"%s",
				 "lineas":[{"item":"%s","presentacion":"RM","cantidad":2,"costo":20000}]}
				""".formatted(proveedor, caja, efectivo, papel)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.total").value(47600.0))
			.andExpect(jsonPath("$.saldo").value(37600.0))
			.andExpect(jsonPath("$.facturaProveedor").value("FE-100"))
			.andExpect(jsonPath("$.pagos", hasSize(1)))
			.andExpect(jsonPath("$.cuentas[?(@.cuenta == '240810')].debito").value(7600.0))
			.andReturn(), "$.codigo");

		mvc.perform(json(post("/api/v1/compras/" + compra + "/devoluciones").cookie(admin), """
				{"motivo":"Resma humeda","lineas":[{"orden":1,"cantidad":1}]}
				"""))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.saldo").value(13800.0))
			.andExpect(jsonPath("$.lineas[0].devuelta").value(1.0))
			.andExpect(jsonPath("$.devoluciones", hasSize(1)));
		mvc.perform(json(post("/api/v1/compras/" + compra + "/devoluciones").cookie(admin), """
				{"motivo":"Otra","lineas":[{"orden":1,"cantidad":5}]}
				"""))
			.andExpect(status().isBadRequest());

		mvc.perform(get("/api/v1/compras/cuentas-por-pagar").cookie(admin))
			.andExpect(jsonPath("$[0].codigo").value(proveedor))
			.andExpect(jsonPath("$[0].total").value(13800.0));
		mvc.perform(get("/api/v1/compras/cuentas-por-pagar/" + proveedor).cookie(admin))
			.andExpect(jsonPath("$.pendientes", hasSize(1)));
		mvc.perform(get("/api/v1/productos/" + papel + "/compras").cookie(admin))
			.andExpect(jsonPath("$", hasSize(1)))
			.andExpect(jsonPath("$[0].costoBase").value(40.0));
		mvc.perform(get("/api/v1/compras/costo?item=" + papel + "&proveedor=" + proveedor).cookie(admin))
			.andExpect(jsonPath("$.costoProveedor").value(40.0));
	}

	@Test
	void contadoSinProveedorUsaElGeneral() throws Exception {
		String compra = leer(mvc.perform(json(post("/api/v1/compras").cookie(admin), """
				{"cuenta":"%s","medio":"%s","lineas":[{"item":"%s","cantidad":100,"costo":45}],
				 "precios":[{"item":"%s","precio":120}]}
				""".formatted(caja, efectivo, papel, papel)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.proveedorGeneral").value(true))
			.andExpect(jsonPath("$.proveedor").value("Proveedores varios"))
			.andExpect(jsonPath("$.estadoPago").value("PAGADA"))
			.andReturn(), "$.codigo");

		mvc.perform(json(post("/api/v1/compras").cookie(admin), """
				{"formaPago":"CREDITO","lineas":[{"item":"%s","cantidad":1,"costo":45}]}
				""".formatted(papel)))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.message").value("Para comprar a crédito elija el proveedor"));
		mvc.perform(json(post("/api/v1/compras").cookie(admin), """
				{"lineas":[{"item":"%s","cantidad":1,"costo":45}]}
				""".formatted(papel)))
			.andExpect(status().isBadRequest());

		mvc.perform(json(post("/api/v1/compras/" + compra + "/anular").cookie(admin), """
				{"motivo":"Registrada dos veces"}
				"""))
			.andExpect(jsonPath("$.estado").value("ANULADA"))
			.andExpect(jsonPath("$.pagos", empty()));
		mvc.perform(get("/api/v1/compras?texto=Proveedores").cookie(admin))
			.andExpect(jsonPath("$.content", not(empty())));
	}

	@Test
	void pagoAProveedorYSuAnulacion() throws Exception {
		String compra = leer(mvc.perform(json(post("/api/v1/compras").cookie(admin), """
				{"proveedor":"%s","formaPago":"CREDITO","lineas":[{"item":"%s","cantidad":10,"costo":40}]}
				""".formatted(proveedor, papel)))
			.andExpect(jsonPath("$.estadoPago").value("PENDIENTE"))
			.andReturn(), "$.codigo");

		String pago = leer(mvc.perform(json(post("/api/v1/compras/pagos").cookie(admin), """
				{"proveedor":"%s","valor":476,"cuenta":"%s","medio":"%s","compras":[{"compra":"%s","valor":476}]}
				""".formatted(proveedor, caja, efectivo, compra)))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.tipo").value("PAGO_PROVEEDOR"))
			.andReturn(), "$.codigo");
		mvc.perform(get("/api/v1/compras/" + compra).cookie(admin))
			.andExpect(jsonPath("$.estadoPago").value("PAGADA"));

		mvc.perform(json(post("/api/v1/compras/pagos/" + pago + "/anular").cookie(admin), """
				{"motivo":"Pago repetido"}
				"""))
			.andExpect(jsonPath("$.estado").value("ANULADO"));
		mvc.perform(get("/api/v1/compras/" + compra).cookie(admin))
			.andExpect(jsonPath("$.saldo").value(476.0));
		mvc.perform(get("/api/v1/compras/pagos").cookie(admin))
			.andExpect(jsonPath("$.content", hasSize(1)));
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
