public class Empresa {
    public String codigo;
    public double[] historico;
    public double futuro;

    public Empresa(String codigo) {
        this.codigo = codigo;
        this.historico = new double[12];
    }
}