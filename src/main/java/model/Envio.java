package model;

public abstract class Envio {
    private String descripcionContenido;
    private String zonaDestino;
    private String destinatario;
    private String estado;
    private String codigoSeguimiento;
    private Remitente remitente;
    private String ciudadDestino;

    public Envio() {
    }


    public Envio(String descripcionContenido, String zonaDestino, String destinatario, String estado, String codigoSeguimiento, Remitente remitente, String ciudadDestino) {
        this.descripcionContenido = descripcionContenido;
        this.zonaDestino = zonaDestino;
        this.destinatario = destinatario;
        this.estado = estado;
        this.codigoSeguimiento = codigoSeguimiento;
        this.remitente = remitente;
        this.ciudadDestino = ciudadDestino;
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

    public int calcularCostoEnvio() {
        return calcularCostoEnvio(false);
    }

    public int calcularCostoEnvio(boolean tieneDescuentoFrecuente) {
        double costo = calcularCostoBase() * obtenerFactorZona();
        if (tieneDescuentoFrecuente) {
            costo = costo * 0.90;
        }
        return (int) Math.round(costo);
    }

    public String getDescripcionContenido() {
        return descripcionContenido;
    }

    public void setDescripcionContenido(String descripcionContenido) {
        if(descripcionContenido == null || descripcionContenido.trim().isEmpty()){
            throw new IllegalArgumentException("La descripcion del contenido es obligatoria");
        }
        if (descripcionContenido.trim().length() >60){
            throw new IllegalArgumentException("La descripción no puede superar los 60 caracteres.");
        }
        this.descripcionContenido=descripcionContenido.trim();
    }



    public String getZonaDestino() {
        return zonaDestino;
    }

    public void setZonaDestino(String zonaDestino) {
        if(zonaDestino==null || (!zonaDestino.equals("Local") && !zonaDestino.equals("Regional") && !zonaDestino.equals("Nacional"))){
            throw new IllegalArgumentException("La zona de destino debe ser Local, Regional o Nacional");
        }

        this.zonaDestino = zonaDestino;
    }

    public String getDestinatario() {
        return destinatario;
    }

    public void setDestinatario(String destinatario) {
        if(destinatario == null || destinatario.trim().isEmpty()){
            throw new IllegalArgumentException("El nombre del destinatario es obligatorio.");
        }
        this.destinatario = destinatario.trim();
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        if (estado==null || (!estado.equals("Admitido") &&
                !estado.equals("En bodega") && !estado.equals("En ruta") &&
                !estado.equals("Entregado"))){
            throw new IllegalArgumentException("El estado debe ser Admitido, en bodega, en ruta o entregado.");
        }
        this.estado = estado;
    }

    public String getCodigoSeguimiento() {
        return codigoSeguimiento;
    }

    private void setCodigoSeguimiento(String codigoSeguimiento) {
        if (codigoSeguimiento == null || codigoSeguimiento.trim().isEmpty()) {
            throw new IllegalArgumentException("El código de seguimiento es obligatorio. ");
        }
        String codLimpio = codigoSeguimiento.trim().toUpperCase();
        String prefijoEsperado;
        if ("Sobre".equalsIgnoreCase(getTipoEnvio())) {
            prefijoEsperado = "SB";
        } else if ("Paquete".equalsIgnoreCase(getTipoEnvio())) {
            prefijoEsperado = "PQ";
        } else {
            prefijoEsperado = "CG";
        }

        if (codLimpio.length() != 9 || !codLimpio.startsWith(prefijoEsperado + "-")) {
            throw new IllegalArgumentException("El código debe empezar con " + prefijoEsperado + "- y tener 9 caracteres.");
        }
        try {
            Integer.parseInt(codLimpio.substring(3));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Los últimos 6 caracteres del código deben ser números.");
        }

        this.codigoSeguimiento = codLimpio;
    }

    public Remitente getRemitente() {
        return remitente;
    }

    public void setRemitente(Remitente remitente) {
        if(remitente==null){
            throw new IllegalArgumentException("Todo envío debe tener un remitente asociado.");
        }
        this.remitente = remitente;
    }

    public String getCiudadDestino() {
        return ciudadDestino;
    }

    public void setCiudadDestino(String ciudadDestino) {
        if(ciudadDestino==null || ciudadDestino.trim().isEmpty()){
            throw new IllegalArgumentException("La ciudad de destino es obligatoria.");
        }
        this.ciudadDestino = ciudadDestino.trim();
    }
}
