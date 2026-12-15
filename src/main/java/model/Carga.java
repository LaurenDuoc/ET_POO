package model;

public class Carga extends Envio implements Pesable {
    private int pesoKg;
    private int cantidadBultos;

    public Carga(String codigoSeguimiento, String descripcion, String destinatario,
                 String ciudadDestino, String zonaDestino, String estado, Remitente remitente,
                 int pesoKg, int cantidadBultos) {
        super(codigoSeguimiento, descripcion, destinatario, ciudadDestino, zonaDestino, estado, remitente);
        setPesoKg(pesoKg);
        setCantidadBultos(cantidadBultos);
    }

    @Override
    public int calcularCostoBase() {
        return 20000 + (pesoKg * 300) + (cantidadBultos * 4000);
    }

    @Override
    public String getTipoEnvio() {
        return "Carga";
    }

    @Override
    public int getPesoKg() {
        return pesoKg;
    }

    public void setPesoKg(int pesoKg) {
        if (pesoKg < 31 || pesoKg > 1000) {
            throw new IllegalArgumentException("El peso de una Carga debe ser un número entero entre 31 y 1.000 kg.");
        }
        this.pesoKg = pesoKg;
    }

    public int getCantidadBultos() {
        return cantidadBultos;
    }

    public void setCantidadBultos(int cantidadBultos) {
        if (cantidadBultos < 1 || cantidadBultos > 10) {
            throw new IllegalArgumentException("La cantidad de bultos de una Carga debe estar entre 1 y 10.");
        }
        this.cantidadBultos = cantidadBultos;
    }
}