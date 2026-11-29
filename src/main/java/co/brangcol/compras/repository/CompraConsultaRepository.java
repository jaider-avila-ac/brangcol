package co.brangcol.compras.repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.ResultSetExtractor;
import org.springframework.stereotype.Repository;

import co.brangcol.compras.model.CompraEncabezado;
import co.brangcol.compras.model.CompraResumen;
import co.brangcol.compras.model.CuentaCompra;
import co.brangcol.compras.model.DevolucionCompra;
import co.brangcol.compras.model.FiltroCompras;
import co.brangcol.compras.model.LineaCompra;
import co.brangcol.compras.model.Pagina;
import co.brangcol.compras.model.PagoCompra;
import co.brangcol.compras.model.RecepcionCompra;

@Repository
public class CompraConsultaRepository {

	static final String RESUMEN = """
			select c.codigo, c.numero, c.fecha, t.nombre_completo as proveedor, c.numero_factura_proveedor, c.forma_pago,
			       c.fecha_vencimiento, c.estado, c.estado_pago, c.estado_recepcion, c.total, c.saldo, count(*) over () as filas
			from compras.compra c
			join tercero.tercero t on t.empresa_id = c.empresa_id and t.id = c.tercero_id
			where c.estado <> 'BORRADOR'
			""";

	private final JdbcTemplate jdbc;

	public CompraConsultaRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public Pagina<CompraResumen> listar(FiltroCompras filtro) {
		StringBuilder sql = new StringBuilder(RESUMEN);
		List<Object> parametros = new ArrayList<>();
		if (filtro.texto() != null) {
			String patron = "%" + filtro.texto() + "%";
			sql.append(" and (c.numero ilike ? or c.numero_factura_proveedor ilike ? or t.nombre_completo ilike ?)");
			parametros.add(patron);
			parametros.add(patron);
			parametros.add(patron);
		}
		if (filtro.proveedor() != null) {
			sql.append(" and t.codigo = ?");
			parametros.add(filtro.proveedor());
		}
		if (filtro.porRecibir()) {
			sql.append(" and c.estado = 'CONFIRMADA' and c.estado_recepcion in ('PENDIENTE','PARCIAL')");
		}
		if (filtro.soloPendientes()) {
			sql.append(" and c.estado = 'CONFIRMADA' and c.saldo > 0");
		}
		sql.append(" order by c.fecha desc, c.id desc limit ? offset ?");
		parametros.add(filtro.tamano());
		parametros.add(filtro.pagina() * filtro.tamano());
		return jdbc.query(sql.toString(), new ResumenExtractor(), parametros.toArray());
	}

	public CompraEncabezado encabezado(String codigo) {
		List<CompraEncabezado> encontradas = jdbc.query("""
				select c.codigo, c.numero, c.fecha, t.codigo as proveedor_codigo, t.nombre_completo as proveedor,
				       t.es_proveedor_general, c.numero_factura_proveedor, b.nombre as bodega, c.forma_pago,
				       c.fecha_vencimiento, c.estado, c.estado_pago, c.subtotal - c.total_descuento as subtotal,
				       c.total_impuesto, c.total_retencion, c.total, c.total_pagado, c.saldo, c.observaciones,
				       c.motivo_anulacion, c.estado_recepcion, o.codigo as orden_codigo, o.numero as orden_numero
				from compras.compra c
				left join compras.orden_compra o on o.empresa_id = c.empresa_id and o.id = c.orden_compra_id
				join tercero.tercero t on t.empresa_id = c.empresa_id and t.id = c.tercero_id
				left join inventario.bodega b on b.empresa_id = c.empresa_id and b.id = c.bodega_id
				where c.codigo = ? and c.estado <> 'BORRADOR'
				""", (rs, n) -> new CompraEncabezado(rs.getString("codigo"), rs.getString("numero"),
				rs.getObject("fecha", LocalDate.class), rs.getString("proveedor_codigo"), rs.getString("proveedor"),
				rs.getBoolean("es_proveedor_general"), rs.getString("numero_factura_proveedor"),
				rs.getString("bodega"), rs.getString("forma_pago"), rs.getObject("fecha_vencimiento", LocalDate.class),
				rs.getString("estado"), rs.getString("estado_pago"), rs.getBigDecimal("subtotal"),
				rs.getBigDecimal("total_impuesto"), rs.getBigDecimal("total_retencion"), rs.getBigDecimal("total"),
				rs.getBigDecimal("total_pagado"), rs.getBigDecimal("saldo"), rs.getString("observaciones"),
				rs.getString("motivo_anulacion"), rs.getString("estado_recepcion"), rs.getString("orden_codigo"),
				rs.getString("orden_numero")), codigo);
		return encontradas.isEmpty() ? null : encontradas.get(0);
	}

	public List<LineaCompra> lineas(String codigo) {
		return jdbc.query("""
				select l.orden, i.codigo as item, co.codigo as concepto, l.descripcion, l.cantidad, u.nombre as unidad, l.contenido,
				       (select ub.simbolo from parametro.unidad_medida ub where ub.id = i.unidad_base_id) as unidad_base,
				       l.precio_unitario, l.impuesto_porcentaje, l.subtotal - l.valor_descuento as subtotal,
				       l.valor_impuesto, l.total,
				       coalesce((select sum(d.cantidad) from compras.devolucion_linea d
				                 where d.empresa_id = l.empresa_id and d.compra_linea_id = l.id), 0) as devuelta,
				       case when l.item_id is null then 0 else compras.cantidad_recibida(l.id) end as recibida
				from compras.compra c
				join compras.compra_linea l on l.empresa_id = c.empresa_id and l.compra_id = c.id
				left join producto.item i on i.empresa_id = l.empresa_id and i.id = l.item_id
				left join tesoreria.concepto co on co.empresa_id = l.empresa_id and co.id = l.concepto_id
				join parametro.unidad_medida u on u.id = l.unidad_id
				where c.codigo = ?
				order by l.orden, l.id
				""", (rs, n) -> new LineaCompra(rs.getInt("orden"), rs.getString("item"), rs.getString("concepto"),
				rs.getString("descripcion"), rs.getBigDecimal("cantidad"), rs.getString("unidad"),
				rs.getBigDecimal("precio_unitario"), rs.getBigDecimal("impuesto_porcentaje"),
				rs.getBigDecimal("subtotal"), rs.getBigDecimal("valor_impuesto"), rs.getBigDecimal("total"),
				rs.getBigDecimal("devuelta"), rs.getBigDecimal("recibida"), rs.getBigDecimal("contenido"),
				rs.getString("unidad_base")), codigo);
	}

	public List<PagoCompra> pagos(String codigo) {
		return jdbc.query("""
				select e.codigo as egreso, e.numero, a.fecha, a.origen, cd.nombre as cuenta, mp.nombre as medio, a.valor
				from compras.compra c
				join compras.pago_aplicacion a on a.empresa_id = c.empresa_id and a.compra_id = c.id and not a.anulada
				left join tesoreria.comprobante_egreso e on e.empresa_id = a.empresa_id and e.id = a.egreso_id
				left join tesoreria.cuenta_dinero cd on cd.empresa_id = e.empresa_id and cd.id = e.cuenta_dinero_id
				left join tesoreria.medio_pago mp on mp.empresa_id = e.empresa_id and mp.id = e.medio_pago_id
				where c.codigo = ?
				order by a.id
				""", (rs, n) -> new PagoCompra(rs.getString("egreso"), rs.getString("numero"),
				rs.getObject("fecha", LocalDate.class), rs.getString("origen"), rs.getString("cuenta"),
				rs.getString("medio"), rs.getBigDecimal("valor")), codigo);
	}

	public List<DevolucionCompra> devoluciones(String codigo) {
		return jdbc.query("""
				select d.codigo, d.fecha, d.motivo, d.total
				from compras.compra c
				join compras.devolucion d on d.empresa_id = c.empresa_id and d.compra_id = c.id
				where c.codigo = ?
				order by d.id
				""", (rs, n) -> new DevolucionCompra(rs.getString("codigo"), rs.getObject("fecha", LocalDate.class),
				rs.getString("motivo"), rs.getBigDecimal("total")), codigo);
	}

	public List<CuentaCompra> cuentas(String codigo) {
		return jdbc.query("select cuenta, nombre, debito, credito, detalle from compras.cuentas_de_compra(?)",
				(rs, n) -> new CuentaCompra(rs.getString("cuenta"), rs.getString("nombre"), rs.getBigDecimal("debito"),
						rs.getBigDecimal("credito"), rs.getString("detalle")),
				codigo);
	}

	public List<RecepcionCompra> recepciones(String codigo) {
		return jdbc.query("""
				select r.codigo, r.numero, r.fecha, b.nombre as bodega, r.estado, r.motivo_anulacion,
				       (select btrim(p.nombres || ' ' || coalesce(p.apellidos, '')) from plataforma.persona p where p.id = r.creado_por) as recibio,
				       (select string_agg(trim_scale(rl.cantidad)::text || ' ' || lower(u.nombre) || ' de ' || l.descripcion, ', ' order by l.orden)
				        from compras.recepcion_linea rl
				        join compras.compra_linea l on l.empresa_id = rl.empresa_id and l.id = rl.compra_linea_id
				        join parametro.unidad_medida u on u.id = l.unidad_id
				        where rl.empresa_id = r.empresa_id and rl.recepcion_id = r.id) as detalle
				from compras.compra c
				join compras.recepcion r on r.empresa_id = c.empresa_id and r.compra_id = c.id
				join inventario.bodega b on b.empresa_id = r.empresa_id and b.id = r.bodega_id
				where c.codigo = ?
				order by r.id
				""", (rs, n) -> new RecepcionCompra(rs.getString("codigo"), rs.getString("numero"),
				rs.getObject("fecha", LocalDate.class), rs.getString("bodega"), rs.getString("estado"),
				rs.getString("motivo_anulacion"), rs.getString("recibio"), rs.getString("detalle")), codigo);
	}

	public List<CompraResumen> deOrden(String orden) {
		return jdbc.query(RESUMEN + " and c.orden_compra_id = (select id from compras.orden_compra where codigo = ?) order by c.id",
				(rs, n) -> resumen(rs), orden);
	}

	static CompraResumen resumen(ResultSet rs) throws SQLException {
		return new CompraResumen(rs.getString("codigo"), rs.getString("numero"), rs.getObject("fecha", LocalDate.class),
				rs.getString("proveedor"), rs.getString("numero_factura_proveedor"), rs.getString("forma_pago"),
				rs.getObject("fecha_vencimiento", LocalDate.class), rs.getString("estado"), rs.getString("estado_pago"),
				rs.getString("estado_recepcion"), rs.getBigDecimal("total"), rs.getBigDecimal("saldo"));
	}

	private static final class ResumenExtractor implements ResultSetExtractor<Pagina<CompraResumen>> {

		@Override
		public Pagina<CompraResumen> extractData(ResultSet rs) throws SQLException {
			List<CompraResumen> items = new ArrayList<>();
			long total = 0;
			while (rs.next()) {
				items.add(resumen(rs));
				total = rs.getLong("filas");
			}
			return new Pagina<>(items, total);
		}

	}

}
