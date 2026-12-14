package model;

public abstract class Envio {
    private String descripcionContenido;
    private String nombreDestinatario;
    private String zonaDestino;
    private String destinatario;
    private String estado;
    private String codigoSeguimiento;
    private Remitente remitente;

    public Envio(){
    }


    public Envio(String descripcionContenido, String nombreDestinatario, String zonaDestino, String destinatario, String estado, String codigoSeguimiento, Remitente remitente) {
        this.descripcionContenido = descripcionContenido;
        this.nombreDestinatario = nombreDestinatario;
        this.zonaDestino = zonaDestino;
        this.destinatario = destinatario;
        this.estado = estado;
        this.codigoSeguimiento = codigoSeguimiento;
        this.remitente = remitente;
    }

    public abstract int calcularCostoBase();

    public abstract String getTipoEnvio();

    public double obtenerFactorZona() {
        if ("Regional".equalsIgnoreCase(zonaDestino)) {
            return 1.2;
        } else if ("Nacional".equalsIgnoreCase(zonaDestino)) {
            return 1.5;
        } else {
            return 1.0; // Local
        }
    }

    public int calcularCostoEnvio(boolean tieneDescuentoFrecuente) {
        double costo = calcularCostoBase() * obtenerFactorZona();
        if (tieneDescuentoFrecuente) {
            return (int) (costo * 0.90);
        } else {
            return (int) costo;
        }
    }

    public String getDescripcionContenido() {
        return descripcionContenido;
    }

    public void setDescripcionContenido(String descripcionContenido) {
        this.descripcionContenido = descripcionContenido;
    }

    public String getNombreDestinatario() {
        return nombreDestinatario;
    }

    public void setNombreDestinatario(String nombreDestinatario) {
        this.nombreDestinatario = nombreDestinatario;
    }

    public String getZonaDestino() {
        return zonaDestino;
    }

    public void setZonaDestino(String zonaDestino) {
        this.zonaDestino = zonaDestino;
    }

    public String getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(String destinatario) {
        this.destinatario = destinatario;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public String getCodigoSeguimiento() {
        return codigoSeguimiento;
    }

    public void setCodigoSeguimiento(String codigoSeguimiento) {
        this.codigoSeguimiento = codigoSeguimiento;
    }

    public Remitente getRemitente() {
        return remitente;
    }

    public void setRemitente(Remitente remitente) {
        this.remitente = remitente;
    }
}
