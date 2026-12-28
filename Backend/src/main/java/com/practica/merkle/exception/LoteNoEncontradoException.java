
package com.practica.merkle.exception;

public class LoteNoEncontradoException extends RuntimeException {

    public LoteNoEncontradoException(Long id) {
        super("No se ha encontrado el lote con ID: " + id);
    }
}

