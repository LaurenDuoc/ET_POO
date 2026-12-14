package model;

public abstract class Envio {
    private String descripcionContenido;
    private String zonaDestino;
    private String destinatario;
    private String estado;
    private String codigoSeguimiento;
    private Remitente remitente;
    private String ciudadDestino;

    public Envio(){
    }


    public Envio(String descripcionContenido, String zonaDestino, String destinatario, String estado, String codigoSeguimiento, Remitente remitente, String ciudadDestino) {
        this.descripcionContenido = descripcionContenido;
        this.zonaDestino = zonaDestino;
        this.destinatario = destinatario;
        this.estado = estado;
        this.codigoSeguimiento = codigoSeguimiento;
        this.remitente = remitente;
        this.ciudadDestino=ciudadDestino;
    }

    public abstract int calcularCostoBase();

    public abstract String getTipoEnvio();

    public double obtenerFactorZona() {
        if ("Regional".equalsIgnoreCase(zonaDestino)) {
            return 1.2;
        } else if ("Nacional".equalsIgnoreCase(zonaDestino)) {
            return 1.5;
        } else {
            return 1.0;
        }
    }

    public int calcularCostoEnvio(boolean tieneDescuentoFrecuente) {
        public int calcularCostoEnvio () {
            return calcularCostoEnvio(false);
        }
        public int calcularCostoEnvio ( boolean tieneDescuentoFrecuente){
            double costo = calcularCostoBase() * obtenerFactorZona();
            if (tieneDescuentoFrecuente) {
                costo = costo * 0.90;
            }
            return (int) Math.round(costo);
        }
    }

    public String getDescripcionContenido() {
        return descripcionContenido;
    }

    private void setDescripcionContenido(String descripcionContenido) {
        if (codigoSeguimiento == null || codigoSeguimiento.trim().isEmpty()){
            throw new IllegalArgumentException("El código de seguimiento es obligatorio. ");
        }
        String codLimpio = codigoSeguimiento.trim().toUpperCase();
        String prefijoEsperado;
        if ("Sobre".equalsIgnoreCase(getTipoEnvio())){
            prefijoEsperado = "SB";
        }else if ("Paquete".equalsIgnoreCase(getTipoEnvio())){
            prefijoEsperado= "PQ";
        }else {
            prefijoEsperado = "CG";
        }

        if (codLimpio.length() !=9 || !codLimpio.startsWith(prefijoEsperado + "-"))
        this.descripcionContenido = descripcionContenido;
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

    public String getCiudadDestino() {
        return ciudadDestino;
    }

    public void setCiudadDestino(String ciudadDestino) {
        this.ciudadDestino = ciudadDestino;
    }
}
