package model;

public class Remitente {
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Remitente(String rut, String nombreCompleto, String telefono) {
        setRut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.trim().isEmpty()) {
            throw new IllegalArgumentException("El RUT del remitente es obligatorio.");
        }
        String rutLimpio = rut.trim().toUpperCase();
        if (!rutLimpio.matches("^\\d{7,8}-[0-9K]$")) {
            throw new IllegalArgumentException("El RUT debe tener 7 u 8 dígitos, guion y dígito verificador (ej: 12345678-5).");
        }
        this.rut = rutLimpio;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.trim().isEmpty()) {
            throw new IllegalArgumentException("El nombre completo del remitente es obligatorio.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.trim().isEmpty()) {
            throw new IllegalArgumentException("El teléfono del remitente es obligatorio.");
        }
        String telLimpio = telefono.trim();
        if (!telLimpio.matches("^\\d{9}$")) {
            throw new IllegalArgumentException("El teléfono del remitente debe tener exactamente 9 dígitos.");
        }
        this.telefono = telLimpio;
    }

    @Override
    public String toString(){
        return rut + "-" + nombreCompleto;
    }
}



