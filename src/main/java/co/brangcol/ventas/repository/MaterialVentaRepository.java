package co.brangcol.ventas.repository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import co.brangcol.ventas.model.MaterialPendiente;
import co.brangcol.ventas.model.MaterialSalida;
import co.brangcol.ventas.model.MaterialVenta;

// Material de las lineas de venta: lo descontado, lo pendiente y las lineas que no usaron material
@Repository
public class MaterialVentaRepository {

	private final JdbcTemplate jdbc;

	public MaterialVentaRepository(JdbcTemplate jdbc) {
		this.jdbc = jdbc;
	}

	public List<MaterialVenta> deVenta(String codigo) {
		Map<Integer, MaterialVenta> lineas = new LinkedHashMap<>();
		jdbc.query("""
				select m.orden, m.estado, x.material, x.cantidad, x.unidad, x.origen
				from ventas.material_de_venta(?) m
				left join lateral jsonb_to_recordset(m.materiales) x(material varchar, cantidad numeric, unidad varchar, origen varchar) on true
				order by m.orden
				""", rs -> {
			int orden = rs.getInt("orden");
			MaterialVenta linea = lineas.get(orden);
			if (linea == null) {
				linea = new MaterialVenta(orden, rs.getString("estado"), new ArrayList<>());
				lineas.put(orden, linea);
			}
			if (rs.getString("material") != null) {
				linea.materiales().add(new MaterialSalida(rs.getString("material"), rs.getBigDecimal("cantidad"),
						rs.getString("unidad"), rs.getString("origen")));
			}
		}, codigo);
		return new ArrayList<>(lineas.values());
	}

	public List<MaterialPendiente> pendientes(LocalDate desde, LocalDate hasta) {
		return jdbc.query("select * from ventas.material_pendiente(?, ?)",
				(rs, n) -> new MaterialPendiente(rs.getString("venta"), rs.getString("numero"),
						rs.getObject("fecha", LocalDate.class), rs.getString("cliente"), rs.getInt("orden"),
						rs.getString("descripcion"), rs.getString("item")),
				desde, hasta);
	}

	public void marcarSinMaterial(String venta, int orden, boolean siempre) {
		jdbc.queryForObject("select 1 from ventas.marcar_sin_material(?, ?, ?)", Integer.class, venta, orden, siempre);
	}

}
