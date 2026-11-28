package co.brangcol.ventas.repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.ventas.model.MaterialLinea;
import co.brangcol.ventas.model.MedidaLinea;

// Medidas, acabado y material usado de las lineas de una venta o cotizacion, por orden de linea
@Repository
public class MedidaLineaRepository {

	private final JdbcTemplate jdbc;

	public MedidaLineaRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public Map<Integer, MedidaLinea> deVenta(String codigo) {
		return leer("""
				select l.orden, l.ancho, l.alto, a.codigo as acabado, a.nombre as acabado_nombre
				from ventas.factura d
				join ventas.factura_linea l on l.empresa_id = d.empresa_id and l.factura_id = d.id
				left join producto.acabado a on a.empresa_id = l.empresa_id and a.id = l.acabado_id
				where d.codigo = ?
				""", """
				select l.orden, i.codigo as item, i.nombre, m.cantidad_base, u.nombre as unidad, m.origen
				from ventas.factura d
				join ventas.factura_linea l on l.empresa_id = d.empresa_id and l.factura_id = d.id
				join ventas.linea_material m on m.empresa_id = l.empresa_id and m.factura_linea_id = l.id
				join producto.item i on i.empresa_id = m.empresa_id and i.id = m.item_id
				join parametro.unidad_medida u on u.id = i.unidad_base_id
				where d.codigo = ?
				order by m.id
				""", codigo);
	}

	public Map<Integer, MedidaLinea> deCotizacion(String codigo) {
		return leer("""
				select l.orden, l.ancho, l.alto, a.codigo as acabado, a.nombre as acabado_nombre
				from ventas.cotizacion d
				join ventas.cotizacion_linea l on l.empresa_id = d.empresa_id and l.cotizacion_id = d.id
				left join producto.acabado a on a.empresa_id = l.empresa_id and a.id = l.acabado_id
				where d.codigo = ?
				""", """
				select l.orden, i.codigo as item, i.nombre, m.cantidad_base, u.nombre as unidad, m.origen
				from ventas.cotizacion d
				join ventas.cotizacion_linea l on l.empresa_id = d.empresa_id and l.cotizacion_id = d.id
				join ventas.linea_material m on m.empresa_id = l.empresa_id and m.cotizacion_linea_id = l.id
				join producto.item i on i.empresa_id = m.empresa_id and i.id = m.item_id
				join parametro.unidad_medida u on u.id = i.unidad_base_id
				where d.codigo = ?
				order by m.id
				""", codigo);
	}

	private Map<Integer, MedidaLinea> leer(String sqlLineas, String sqlMateriales, String codigo) {
		Map<Integer, List<MaterialLinea>> materiales = new HashMap<>();
		jdbc.query(sqlMateriales, rs -> {
			materiales.computeIfAbsent(rs.getInt("orden"), k -> new ArrayList<>())
				.add(new MaterialLinea(rs.getString("item"), rs.getString("nombre"), rs.getBigDecimal("cantidad_base"),
						rs.getString("unidad"), rs.getString("origen")));
		}, codigo);
		Map<Integer, MedidaLinea> medidas = new HashMap<>();
		jdbc.query(sqlLineas, rs -> {
			BigDecimal ancho = rs.getBigDecimal("ancho");
			BigDecimal alto = rs.getBigDecimal("alto");
			List<MaterialLinea> usados = materiales.getOrDefault(rs.getInt("orden"), List.of());
			if (ancho != null || alto != null || rs.getString("acabado") != null || !usados.isEmpty()) {
				medidas.put(rs.getInt("orden"), new MedidaLinea(ancho, alto, rs.getString("acabado"),
						rs.getString("acabado_nombre"), usados));
			}
		}, codigo);
		return medidas;
	}

}
