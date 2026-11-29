package co.brangcol.reporte.service.impl;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Component;

import co.brangcol.reporte.model.Columna;
import co.brangcol.reporte.model.DefinicionReporte;

// Los informes que se pueden ver, imprimir y descargar. Las consultas con fechas reciben desde y hasta.
@Component
public class CatalogoReportes {

	private static final String TEXTO = "TEXTO";

	private static final String DINERO = "DINERO";

	private static final String CANTIDAD = "CANTIDAD";

	private static final String ENTERO = "ENTERO";

	private static final String FECHA = "FECHA";

	// Valores de dinero o porcentaje que no se suman en la fila de totales (un promedio, un margen)
	private static final String PRECIO = "PRECIO";

	private static final String PORCENTAJE = "PORCENTAJE";

	private final List<DefinicionReporte> reportes = new ArrayList<>();

	public CatalogoReportes() {
		reportes.add(new DefinicionReporte("finanzas", "Resumen financiero",
				"Lo facturado, cobrado, comprado y pagado en el periodo, y lo que hay, se debe y nos deben hoy", "Finanzas", true,
				false, """
						with p as (select cast(? as date) as desde, cast(? as date) as hasta)
						select x.concepto, x.valor
						from p, reportes.resumen_periodo(p.desde, p.hasta) r, reportes.estado_financiero() e,
						lateral (values (1, 'Facturado en el periodo', r.facturado), (2, 'Cobrado en el periodo', r.cobrado),
						                (3, 'Comprado en el periodo', r.comprado), (4, 'Pagado en el periodo', r.pagado),
						                (5, 'Dinero hoy en cajas y bancos', e.dinero), (6, 'Nos deben hoy', e.nos_deben),
						                (7, 'De eso, vencido', e.vencido), (8, 'Debemos hoy a proveedores', e.debemos),
						                (9, 'Inventario valorizado', e.inventario),
						                (10, 'Anticipos y saldos a favor de clientes', e.anticipos_clientes),
						                (11, 'Pérdida por desperdicio en el periodo', reportes.perdida_desperdicio(p.desde, p.hasta))) x(orden, concepto, valor)
						order by x.orden
						""", List.of(new Columna("concepto", "Concepto", TEXTO), new Columna("valor", "Valor", DINERO))));
		reportes.add(new DefinicionReporte("flujo-caja", "Flujo de caja", "Lo que entró y salió por concepto, sin traslados",
				"Finanzas", true, false, """
						select case sentido when 'ENTRADA' then 'Entró' else 'Salió' end as sentido, categoria, concepto, valor
						from tesoreria.flujo_caja(?, ?)
						""", List.of(new Columna("sentido", "Movimiento", TEXTO), new Columna("categoria", "Categoría", TEXTO),
						new Columna("concepto", "Concepto", TEXTO), new Columna("valor", "Valor", DINERO))));
		reportes.add(new DefinicionReporte("gastos-por-concepto", "Gastos por concepto",
				"Gastos y compras de servicios agrupados por concepto", "Finanzas", true, true,
				"select categoria, concepto, total from reportes.gastos_por_concepto(?, ?)",
				List.of(new Columna("categoria", "Categoría", TEXTO), new Columna("concepto", "Concepto", TEXTO),
						new Columna("total", "Total sin IVA", DINERO))));
		reportes.add(new DefinicionReporte("ventas", "Ventas del periodo", "Cada factura y venta rápida con lo pagado y lo que debe",
				"Ventas", true, true, """
						select numero, fecha, cliente, vendedor, forma_pago, total, pagado, saldo, estado
						from reportes.ventas_detalle(?, ?)
						""", List.of(new Columna("numero", "Número", TEXTO), new Columna("fecha", "Fecha", FECHA),
						new Columna("cliente", "Cliente", TEXTO), new Columna("vendedor", "Vendedor", TEXTO),
						new Columna("forma_pago", "Forma de pago", TEXTO), new Columna("total", "Total", DINERO),
						new Columna("pagado", "Pagado", DINERO), new Columna("saldo", "Debe", DINERO),
						new Columna("estado", "Estado", TEXTO))));
		reportes.add(new DefinicionReporte("ventas-por-vendedor", "Ventas por vendedor",
				"Cuánto vendió y cotizó cada vendedor entre dos fechas", "Ventas", true, true, """
						select vendedor, documentos, total, promedio, cotizaciones, cotizado
						from reportes.ventas_por_vendedor(?, ?)
						""", List.of(new Columna("vendedor", "Vendedor", TEXTO), new Columna("documentos", "Ventas", ENTERO),
						new Columna("total", "Vendido", DINERO), new Columna("promedio", "Venta promedio", DINERO),
						new Columna("cotizaciones", "Cotizaciones", ENTERO), new Columna("cotizado", "Cotizado", DINERO))));
		reportes.add(new DefinicionReporte("productos-mas-vendidos", "Productos más vendidos",
				"Cantidad, precio promedio, ventas sin IVA, costo, utilidad, margen y lo que queda; de mayor a menor utilidad y sin lo devuelto",
				"Ventas", true, true, """
						select producto, unidad, cantidad, case when gastado is null then '' else trim_scale(round(gastado, 2)) || ' ' || unidad_gastado end as gastado,
						       precio_promedio, ventas, costo, utilidad, margen, disponible
						from reportes.productos_mas_vendidos(?, ?)
						order by utilidad desc, ventas desc
						""", List.of(new Columna("producto", "Producto o servicio", TEXTO), new Columna("unidad", "Unidad", TEXTO),
						new Columna("cantidad", "Cantidad", CANTIDAD), new Columna("gastado", "Material gastado", TEXTO),
						new Columna("precio_promedio", "Precio promedio", PRECIO), new Columna("ventas", "Ventas sin IVA", DINERO),
						new Columna("costo", "Costo", DINERO), new Columna("utilidad", "Utilidad", DINERO),
						new Columna("margen", "Margen", PORCENTAJE), new Columna("disponible", "Disponible hoy", CANTIDAD))));
		reportes.add(new DefinicionReporte("cartera", "Cartera por edades", "Lo que debe cada cliente según los días de vencida",
				"Ventas", false, true, """
						select e.cliente, coalesce(e.vigente, 0) as vigente, coalesce(e.dias_1_30, 0) as d1, coalesce(e.dias_31_60, 0) as d2,
						       coalesce(e.dias_61_90, 0) as d3, coalesce(e.mas_de_90, 0) as d4, e.total
						from reportes.v_cartera_edades e order by e.total desc
						""", List.of(new Columna("cliente", "Cliente", TEXTO), new Columna("vigente", "Al día", DINERO),
						new Columna("d1", "1 a 30 días", DINERO), new Columna("d2", "31 a 60", DINERO),
						new Columna("d3", "61 a 90", DINERO), new Columna("d4", "Más de 90", DINERO),
						new Columna("total", "Debe", DINERO))));
		reportes.add(new DefinicionReporte("compras-por-proveedor", "Compras por proveedor",
				"Cuánto se le compró a cada proveedor y cuánto se le debe", "Compras e inventario", true, true,
				"select proveedor, compras, total, debe from reportes.compras_por_proveedor(?, ?)",
				List.of(new Columna("proveedor", "Proveedor", TEXTO), new Columna("compras", "Compras", ENTERO),
						new Columna("total", "Total", DINERO), new Columna("debe", "Se le debe", DINERO))));
		reportes.add(new DefinicionReporte("inventario", "Inventario valorizado", "Existencias de cada bodega a su costo promedio",
				"Compras e inventario", false, true, """
						select bodega, sku, item, unidad, cantidad, costo_promedio, valor
						from reportes.v_inventario_valorizado where cantidad <> 0 order by bodega, item
						""", List.of(new Columna("bodega", "Bodega", TEXTO), new Columna("sku", "Código", TEXTO),
						new Columna("item", "Producto", TEXTO), new Columna("unidad", "Unidad", TEXTO),
						new Columna("cantidad", "Cantidad", CANTIDAD), new Columna("costo_promedio", "Costo promedio", DINERO),
						new Columna("valor", "Valor", DINERO))));
		agregarDesperdicio();
		agregarTrabajosPorFacturar();
	}

	// Cuentas abiertas: trabajos hechos que todavia no se facturan
	private void agregarTrabajosPorFacturar() {
		reportes.add(new DefinicionReporte("trabajos-por-facturar", "Trabajos por facturar",
				"Cuentas abiertas: trabajos hechos, su costo, lo pagado y lo que falta", "Ventas", false, true, """
						select cuenta, cliente, abierta, ultimo_trabajo, trabajos, total, costo, pagado, falta
						from reportes.trabajos_por_facturar()
						""", List.of(new Columna("cuenta", "Cuenta", TEXTO), new Columna("cliente", "Cliente", TEXTO),
						new Columna("abierta", "Abierta", FECHA), new Columna("ultimo_trabajo", "Último trabajo", FECHA),
						new Columna("trabajos", "Trabajos", ENTERO), new Columna("total", "Total", DINERO),
						new Columna("costo", "Costo del material", DINERO), new Columna("pagado", "Pagado", DINERO),
						new Columna("falta", "Falta", DINERO))));
	}

	// Merma y desperdicio por mes y material, a su costo (pérdida)
	private void agregarDesperdicio() {
		reportes.add(new DefinicionReporte("desperdicio", "Merma y desperdicio de material",
				"Material perdido por mes (merma normal o desperdicio por error), a su costo",
				"Compras e inventario", true, true, """
						select mes, material, unidad, cantidad, veces, total
						from reportes.desperdicio_por_material(?, ?)
						""", List.of(new Columna("mes", "Mes", FECHA), new Columna("material", "Material", TEXTO),
						new Columna("unidad", "Unidad", TEXTO), new Columna("cantidad", "Cantidad", CANTIDAD),
						new Columna("veces", "Registros", ENTERO), new Columna("total", "Pérdida", DINERO))));
	}

	public List<DefinicionReporte> todos() {
		return reportes;
	}

	public DefinicionReporte buscar(String nombre) {
		for (DefinicionReporte r : reportes) {
			if (r.nombre().equals(nombre)) {
				return r;
			}
		}
		return null;
	}

}
