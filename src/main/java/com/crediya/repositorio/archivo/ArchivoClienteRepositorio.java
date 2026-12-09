package com.crediya.repositorio.archivo;

import com.crediya.modelo.Cliente;

import java.nio.file.Path;

public class ArchivoClienteRepositorio extends ArchivoRepositorio<Cliente> {

    public ArchivoClienteRepositorio(Path directorio) {
        super(directorio, "clientes.txt");
    }

    @Override
    protected String encabezado() {
        return "id;nombre;documento;correo;telefono";
    }

    @Override
    protected String aLinea(Cliente c) {
        return String.join(SEPARADOR, String.valueOf(c.getId()), texto(c.getNombre()), texto(c.getDocumento()),
                texto(c.getCorreo()), texto(c.getTelefono()));
    }

    @Override
    protected Cliente desdeCampos(String[] c) {
        return new Cliente(Integer.parseInt(c[0]), c[1], c[2], c[3], c[4]);
    }
}
