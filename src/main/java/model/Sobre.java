package model;

public class Sobre extends Envio{
    private int cantidadHojas;
    private String servicio;

    public Sobre(String descripcionContenido, String nombreDestinatario, String zonaDestino, String destinatario, String estado, String codigoSeguimiento, Remitente remitente, int cantidadHojas, String servicio) {
        super(descripcionContenido, nombreDestinatario, zonaDestino, destinatario, estado, codigoSeguimiento, remitente);
        this.cantidadHojas = cantidadHojas;
        this.servicio = servicio;
    }

    @Override
    public int calcularCostoBase(){
        int costo=3000;
        if("Certificado".equalsIgnoreCase(servicio)){
            costo+=2000;
        }
        if (cantidadHojas > 50){
            costo +=1000;
        }
        return costo;
    }

    @Override
    public String getTipoEnvio(){
        return "Sobre";
    }

    public int getCantidadHojas() {
        return cantidadHojas;
    }

    public void setCantidadHojas(int cantidadHojas) {
        if (cantidadHojas < 1 || cantidadHojas >100){
            throw new IllegalArgumentException("La cantidad de hojas de un sobre debe estar entre 1 y 100.  ");
        }
        this.cantidadHojas = cantidadHojas;
    }


    public String getServicio() {
        return servicio;
    }

    public void setServicio(String servicio) {
        if (servicio == null || (!servicio.equals("Normal") && !servicio.equals("Certificado"))) {
            throw new IllegalArgumentException("El servicio del sobre debe ser normal o certificado");

        }
        this.servicio = servicio;
    }
}
