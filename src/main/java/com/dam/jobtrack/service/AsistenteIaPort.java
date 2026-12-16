package com.dam.jobtrack.service;

import com.dam.jobtrack.exception.IaException;
import com.dam.jobtrack.model.Oferta;

public interface AsistenteIaPort {
    String generarCartaPresentacion(Oferta oferta) throws IaException;
}