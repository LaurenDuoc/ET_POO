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
        return "sobre";
    }

    public int getCantidadHojas() {
        return cantidadHojas;
    }

    public void setCantidadHojas(int cantidadHojas) {
        this.cantidadHojas = cantidadHojas;
    }

    public String getServicio() {
        return servicio;
    }

    public void setServicio(String servicio) {
        this.servicio = servicio;
    }
}
