package co.brangcol.reporte.service.impl;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.CellStyle;
import org.apache.poi.ss.usermodel.FillPatternType;
import org.apache.poi.ss.usermodel.Font;
import org.apache.poi.ss.usermodel.IndexedColors;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Component;

import co.brangcol.reporte.model.Columna;
import co.brangcol.reporte.model.Tabla;

// Escribe un informe en una hoja de Excel: titulo, periodo, encabezados, filas y totales
@Component
public class ExcelReporte {

	public byte[] escribir(Tabla tabla) {
		try (XSSFWorkbook libro = new XSSFWorkbook(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
			Sheet hoja = libro.createSheet(tabla.titulo());
			CellStyle titulo = estiloNegrita(libro, false);
			CellStyle encabezado = estiloNegrita(libro, true);
			CellStyle dinero = libro.createCellStyle();
			dinero.setDataFormat(libro.createDataFormat().getFormat("#,##0"));
			CellStyle cantidad = libro.createCellStyle();
			cantidad.setDataFormat(libro.createDataFormat().getFormat("#,##0.####"));
			CellStyle porcentaje = libro.createCellStyle();
			porcentaje.setDataFormat(libro.createDataFormat().getFormat("0.0\"%\""));
			CellStyle fecha = libro.createCellStyle();
			fecha.setDataFormat(libro.createDataFormat().getFormat("dd/mm/yyyy"));
			CellStyle total = estiloNegrita(libro, false);
			total.setDataFormat(libro.createDataFormat().getFormat("#,##0"));

			Cell celdaTitulo = hoja.createRow(0).createCell(0);
			celdaTitulo.setCellValue(tabla.titulo());
			celdaTitulo.setCellStyle(titulo);
			hoja.createRow(1).createCell(0).setCellValue(tabla.subtitulo());

			List<Columna> columnas = tabla.columnas();
			Row filaEncabezado = hoja.createRow(3);
			for (int i = 0; i < columnas.size(); i++) {
				Cell celda = filaEncabezado.createCell(i);
				celda.setCellValue(columnas.get(i).titulo());
				celda.setCellStyle(encabezado);
			}
			int numero = 4;
			for (Map<String, Object> fila : tabla.filas()) {
				Row row = hoja.createRow(numero++);
				for (int i = 0; i < columnas.size(); i++) {
					Columna c = columnas.get(i);
					Object valor = fila.get(c.clave());
					escribirCelda(row.createCell(i), valor, estilo(c.tipo(), dinero, cantidad, porcentaje, fecha));
				}
			}
			if (tabla.totales() != null) {
				Row row = hoja.createRow(numero);
				for (int i = 0; i < columnas.size(); i++) {
					Object valor = tabla.totales().get(columnas.get(i).clave());
					Cell celda = row.createCell(i);
					escribirCelda(celda, valor, total);
					celda.setCellStyle(total);
				}
			}
			for (int i = 0; i < columnas.size(); i++) {
				hoja.autoSizeColumn(i);
			}
			libro.write(salida);
			return salida.toByteArray();
		}
		catch (IOException ex) {
			throw new IllegalStateException("No se pudo crear el archivo de Excel", ex);
		}
	}

	private CellStyle estilo(String tipo, CellStyle dinero, CellStyle cantidad, CellStyle porcentaje, CellStyle fecha) {
		return switch (tipo) {
			case "DINERO", "PRECIO" -> dinero;
			case "CANTIDAD" -> cantidad;
			case "PORCENTAJE" -> porcentaje;
			case "FECHA" -> fecha;
			default -> null;
		};
	}

	private void escribirCelda(Cell celda, Object valor, CellStyle estilo) {
		if (valor == null) {
			return;
		}
		if (valor instanceof BigDecimal numero) {
			celda.setCellValue(numero.doubleValue());
		} else if (valor instanceof Long entero) {
			celda.setCellValue(entero);
		} else if (valor instanceof LocalDate dia) {
			celda.setCellValue(dia);
		} else {
			celda.setCellValue(valor.toString());
		}
		if (estilo != null) {
			celda.setCellStyle(estilo);
		}
	}

	private CellStyle estiloNegrita(XSSFWorkbook libro, boolean relleno) {
		CellStyle estilo = libro.createCellStyle();
		Font fuente = libro.createFont();
		fuente.setBold(true);
		if (relleno) {
			fuente.setColor(IndexedColors.WHITE.getIndex());
			estilo.setFillForegroundColor(IndexedColors.DARK_BLUE.getIndex());
			estilo.setFillPattern(FillPatternType.SOLID_FOREGROUND);
		}
		estilo.setFont(fuente);
		return estilo;
	}

}
