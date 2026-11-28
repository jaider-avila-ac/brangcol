package co.brangcol.tesoreria.service;

import java.time.LocalDate;

import co.brangcol.tesoreria.model.FlujoCaja;

public interface FlujoCajaService {

	FlujoCaja calcular(LocalDate desde, LocalDate hasta);

}
