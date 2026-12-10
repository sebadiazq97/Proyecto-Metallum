package cl.duoc.metallum.model;

import java.util.Objects;

/**
 * Representa a la empresa minera o contratista propietaria de una o más maquinarias.
 */
public class EmpresaMinera {

    public static final String FAENA_ESCONDIDA = "Escondida";
    public static final String FAENA_CHUQUICAMATA = "Chuquicamata";
    public static final String FAENA_COLLAHUASI = "Collahuasi";
    public static final String FAENA_EL_TENIENTE = "El Teniente";
    public static final String FAENA_LOS_PELAMBRES = "Los Pelambres";

    private int id;
    private String rut;
    private String razonSocial;
    private String faena;
    private String telefono;

    public EmpresaMinera(String rut, String razonSocial, String faena, String telefono) {
        this.id = 0;
        setRut(rut);
        setRazonSocial(razonSocial);
        setFaena(faena);
        setTelefono(telefono);
    }

    public EmpresaMinera(int id, String rut, String razonSocial, String faena, String telefono) {
        setId(id);
        setRut(rut);
        setRazonSocial(razonSocial);
        setFaena(faena);
        setTelefono(telefono);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador de la empresa no puede ser negativo.");
        }
        this.id = id;
    }

    public String getRut() {
        return rut;
    }

    public void setRut(String rut) {
        if (rut == null || rut.isBlank()) {
            throw new IllegalArgumentException("El RUT de la empresa es obligatorio.");
        }
        String limpio = rut.trim().toUpperCase();
        if (!limpio.matches("\\d{1,2}\\.\\d{3}\\.\\d{3}-[\\dK]")) {
            throw new IllegalArgumentException("El RUT debe tener el formato XX.XXX.XXX-X o X.XXX.XXX-X.");
        }
        this.rut = limpio;
    }

    public String getRazonSocial() {
        return razonSocial;
    }

    public void setRazonSocial(String razonSocial) {
        if (razonSocial == null || razonSocial.isBlank()) {
            throw new IllegalArgumentException("La razón social es obligatoria.");
        }
        this.razonSocial = razonSocial.trim();
    }

    public String getFaena() {
        return faena;
    }

    public void setFaena(String faena) {
        if (faena == null || faena.isBlank()) {
            throw new IllegalArgumentException("La faena principal es obligatoria.");
        }
        String limpia = faena.trim();
        if (!limpia.equals(FAENA_ESCONDIDA)
                && !limpia.equals(FAENA_CHUQUICAMATA)
                && !limpia.equals(FAENA_COLLAHUASI)
                && !limpia.equals(FAENA_EL_TENIENTE)
                && !limpia.equals(FAENA_LOS_PELAMBRES)) {
            throw new IllegalArgumentException(
                    "Faena no válida. Debe ser Escondida, Chuquicamata, Collahuasi, El Teniente o Los Pelambres."
            );
        }
        this.faena = limpia;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || telefono.isBlank()) {
            throw new IllegalArgumentException("El teléfono de contacto es obligatorio.");
        }
        String limpio = telefono.trim();
        if (!limpio.matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe contener exactamente 9 dígitos numéricos.");
        }
        this.telefono = limpio;
    }

    @Override
    public String toString() {
        return razonSocial + " (" + faena + ")";
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof EmpresaMinera that)) return false;
        return Objects.equals(rut, that.rut);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rut);
    }
}