package co.brangcol.reporte;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.io.ByteArrayInputStream;
import java.util.List;

import org.apache.poi.xssf.usermodel.XSSFWorkbook;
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
class ReportesFlujoTest extends PruebaIntegracion {

	private static int contador = 0;

	@Autowired
	private MockMvc mvc;

	private Cookie admin;

	@BeforeEach
	void iniciar() throws Exception {
		contador++;
		String correo = "reportes" + contador + "@prueba.co";
		DatosPrueba.crearEmpresa(correo);
		MvcResult login = mvc.perform(json(post("/api/v1/auth/login"),
				"{\"correo\":\"" + correo + "\",\"contrasena\":\"" + DatosPrueba.CLAVE + "\"}"))
			.andReturn();
		Cookie cookie = login.getResponse().getCookie("bc_sesion");
		assertNotNull(cookie);
		admin = new Cookie("bc_sesion", cookie.getValue());
		String cajas = mvc.perform(get("/api/v1/tesoreria/cajas").cookie(admin)).andReturn().getResponse().getContentAsString();
		List<String> caja = JsonPath.read(cajas, "$[?(@.nombre == 'Caja general')].codigo");
		String medios = mvc.perform(get("/api/v1/tesoreria/medios-pago").cookie(admin)).andReturn().getResponse().getContentAsString();
		List<String> efectivo = JsonPath.read(medios, "$[?(@.nombre == 'Efectivo')].codigo");
		mvc.perform(json(post("/api/v1/ventas").cookie(admin), """
				{"lineas":[{"descripcion":"Diseño de logo","cantidad":1,"precio":250000}],
				 "pagos":[{"medio":"%s","cuenta":"%s","valor":250000}]}
				""".formatted(efectivo.get(0), caja.get(0)))).andExpect(status().isCreated());
	}

	@Test
	void tableroEInformes() throws Exception {
		mvc.perform(get("/api/v1/reportes/tablero").cookie(admin))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.vendidoHoy").value(250000.0))
			.andExpect(jsonPath("$.ventasHoy").value(1))
			.andExpect(jsonPath("$.estado.dinero").value(250000.0))
			.andExpect(jsonPath("$.semanas", hasSize(8)))
			.andExpect(jsonPath("$.meses", hasSize(6)));

		mvc.perform(get("/api/v1/reportes").cookie(admin))
			.andExpect(jsonPath("$[?(@.nombre == 'ventas-por-vendedor')]", hasSize(1)));
		mvc.perform(get("/api/v1/reportes/ventas").cookie(admin))
			.andExpect(jsonPath("$.filas", hasSize(1)))
			.andExpect(jsonPath("$.totales.total").value(250000.0))
			.andExpect(jsonPath("$.totales.numero").value("Total"));
		// En pantalla se pide una pagina; los totales son de todas las filas
		mvc.perform(get("/api/v1/reportes/ventas?pagina=7").cookie(admin))
			.andExpect(jsonPath("$.filas", hasSize(1)))
			.andExpect(jsonPath("$.totalFilas").value(1))
			.andExpect(jsonPath("$.pagina").value(0))
			.andExpect(jsonPath("$.totalPaginas").value(1))
			.andExpect(jsonPath("$.totales.total").value(250000.0));
		mvc.perform(get("/api/v1/reportes/finanzas").cookie(admin))
			.andExpect(jsonPath("$.filas[0].valor").value(250000.0));
		// Productos vendidos: precio promedio y margen sin sumarse en los totales
		mvc.perform(get("/api/v1/reportes/productos-mas-vendidos").cookie(admin))
			.andExpect(jsonPath("$.filas[0].precio_promedio").value(250000.0))
			.andExpect(jsonPath("$.filas[0].margen").value(100.0))
			.andExpect(jsonPath("$.totales.utilidad").value(250000.0))
			.andExpect(jsonPath("$.totales.precio_promedio").doesNotExist())
			.andExpect(jsonPath("$.totales.margen").doesNotExist());
		mvc.perform(get("/api/v1/reportes/no-existe").cookie(admin)).andExpect(status().isNotFound());
		mvc.perform(get("/api/v1/reportes/ventas?desde=2026-12-01&hasta=2026-01-01").cookie(admin))
			.andExpect(status().isBadRequest());

		byte[] excel = mvc.perform(get("/api/v1/reportes/ventas-por-vendedor/excel").cookie(admin))
			.andExpect(status().isOk())
			.andReturn().getResponse().getContentAsByteArray();
		byte[] productos = mvc.perform(get("/api/v1/reportes/productos-mas-vendidos/excel").cookie(admin))
			.andExpect(status().isOk())
			.andReturn().getResponse().getContentAsByteArray();
		try (XSSFWorkbook libro = new XSSFWorkbook(new ByteArrayInputStream(productos))) {
			assertEquals("Margen", libro.getSheetAt(0).getRow(3).getCell(8).getStringCellValue());
			assertEquals(100.0, libro.getSheetAt(0).getRow(4).getCell(8).getNumericCellValue());
		}
		try (XSSFWorkbook libro = new XSSFWorkbook(new ByteArrayInputStream(excel))) {
			assertEquals("Ventas por vendedor", libro.getSheetAt(0).getRow(0).getCell(0).getStringCellValue());
			assertEquals(250000.0, libro.getSheetAt(0).getRow(4).getCell(2).getNumericCellValue());
			assertTrue(libro.getSheetAt(0).getRow(5).getCell(0).getStringCellValue().startsWith("Total"));
		}
	}

	private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder peticion, String cuerpo) {
		return peticion.contentType(MediaType.APPLICATION_JSON).content(cuerpo);
	}

}
