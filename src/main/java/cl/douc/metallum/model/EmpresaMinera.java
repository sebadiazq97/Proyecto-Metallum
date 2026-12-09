package cl.douc.metallum.model;

public class EmpresaMinera {

    public static final String FAENA_ESCONDIDA = "Escondida";
    public static final String FAENA_CHUQUICAMATA = "Chuquicamata";
    public static final String FAENA_COLLAHUASI = "Collahuasi";
    public static final String FAENA_EL_TENIENTE = "El Teniente";
    public static final String FAENA_LOS_PELAMBRES ="Los Pelambres";

    private int id;
    private String rut;
    private String razonSocial;
    private String faena;
    private String telefono;

    public EmpresaMinera() {
    }

    public EmpresaMinera(String rut, String razonSocial, String faena, String telefono) {
        this.id = 0;
        setRut(rut);
        setRazonSocial(razonSocial);
        setFaena(faena);
        setTelefono(telefono);
        //this.rut = rut;
        //this.razonSocial = razonSocial;
        //this.faena = faena;
        //this.telefono = telefono;
    }

    public EmpresaMinera(int id, String rut, String razonSocial, String faena, String telefono) {
        setId(id);
        setRut(rut);
        setRazonSocial(razonSocial);
        setFaena(faena);
        setTelefono(telefono);

        this.id = 0;
        this.rut = rut;
        this.razonSocial = razonSocial;
        this.faena = faena;
        this.telefono = telefono;
    }



}
