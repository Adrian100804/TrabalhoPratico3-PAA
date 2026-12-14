import java.util.Locale;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in).useLocale(Locale.US);
        if (!sc.hasNextInt()) return;
        
        int N = sc.nextInt();
        Empresa[] empresas = new Empresa[N];
        
        for (int i = 0; i < N; i++) {
            empresas[i] = new Empresa(sc.next());
            for (int t = 0; t < 12; t++) {
                empresas[i].historico[t] = sc.nextDouble();
            }
            empresas[i].futuro = sc.nextDouble();
        }
        sc.close();

        System.out.println("=== ABORDAGEM 1: MAXIMIZAR RETORNO MÉDIO (Rp) ===");
        executarEImprimir(empresas, false);

        System.out.println("\n=== ABORDAGEM 2: MAXIMIZAR SHARPE RATIO (SR) ===");
        executarEImprimir(empresas, true);
    }

    private static void executarEImprimir(Empresa[] empresas, boolean maxSharpe) {
        ForcaBruta fb = new ForcaBruta(empresas, maxSharpe);
        Resultado resFB = fb.executar();
        System.out.println("-> Algoritmo: Força Bruta");
        imprimirResultado(resFB, empresas);

        AlgoritmoGenetico ag = new AlgoritmoGenetico(empresas, maxSharpe, 42L);
        Resultado resAG = ag.executar();
        System.out.println("-> Algoritmo: Genético");
        imprimirResultado(resAG, empresas);
    }

    private static void imprimirResultado(Resultado r, Empresa[] emp) {
        String pesosStr = "[";
        for (int i = 0; i < r.pesos.length; i++) {
            pesosStr += emp[i].codigo + "=" + String.format(Locale.US, "%.1f", r.pesos[i] / 10.0);
            if (i < r.pesos.length - 1) {
                pesosStr += ", ";
            }
        }
        pesosStr += "]";

        System.out.printf(Locale.US, "   Pesos: %s\n", pesosStr);
        System.out.printf(Locale.US, "   R_p (Histórico): %.4f\n", r.rp);
        System.out.printf(Locale.US, "   Sharpe Ratio: %.4f\n", r.sharpe);
        System.out.printf(Locale.US, "   Retorno Real Futuro: %.4f\n", r.rReal);
        System.out.printf(Locale.US, "   Tempo: %d ms\n", r.tempoMs);
    }

    public static double calcularRpMedio(double[] rpMeses) {
        double soma = 0;
        for (double r : rpMeses) {
            soma += r;
        }
        return soma / 12.0;
    }

    public static double calcularDesvioPadrao(double[] rpMeses, double rpMedio) {
        double somaQuad = 0;
        for (double r : rpMeses) {
            somaQuad += Math.pow(r - rpMedio, 2);
        }
        return Math.sqrt(somaQuad / 12.0);
    }

    public static double calcularSharpe(double rpMedio, double desvio) {
        if (desvio == 0) {
            return 0.0;
        }
        return rpMedio / desvio;
    }

    public static double calcularRetornoReal(int[] pesos, Empresa[] empresas) {
        double real = 0;
        for (int i = 0; i < pesos.length; i++) {
            real += (pesos[i] / 10.0) * empresas[i].futuro;
        }
        return real;
    }
}