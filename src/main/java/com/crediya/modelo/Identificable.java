package com.crediya.modelo;

/** Contrato para toda entidad que se persiste y se identifica con un id numérico. */
public interface Identificable {
    int getId();

    void setId(int id);
}
