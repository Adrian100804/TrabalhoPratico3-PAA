public class ForcaBruta {
    private Empresa[] empresas;
    private int N;
    private boolean maxSharpe;

    private int[] melhoresPesos;
    private double melhorFitness;
    private double melhorRp;
    private double melhorDesvio;
    private double melhorSharpe;

    public ForcaBruta(Empresa[] empresas, boolean maxSharpe) {
        this.empresas = empresas;
        this.N = empresas.length;
        this.maxSharpe = maxSharpe;
    }

    public Resultado executar() {
        long inicio = System.nanoTime();
        melhorFitness = -999999.0;
        melhoresPesos = new int[N];
        int[] pesosAtuais = new int[N];

        backtrack(0, 10, pesosAtuais);

        Resultado res = new Resultado();
        res.pesos = melhoresPesos;
        res.rp = melhorRp;
        res.desvio = melhorDesvio;
        res.sharpe = melhorSharpe;
        res.rReal = Main.calcularRetornoReal(melhoresPesos, empresas);
        res.tempoMs = (System.nanoTime() - inicio) / 1_000_000;
        return res;
    }

    private void backtrack(int idx, int restante, int[] pesos) {
        if (idx == N - 1) {
            pesos[idx] = restante;
            avaliarSolucao(pesos);
            return;
        }

        for (int w = 0; w <= restante; w++) {
            pesos[idx] = w;
            backtrack(idx + 1, restante - w, pesos);
        }
    }

    private void avaliarSolucao(int[] pesos) {
        double[] rpMeses = new double[12];
        
        for (int t = 0; t < 12; t++) {
            for (int i = 0; i < N; i++) {
                rpMeses[t] += (pesos[i] / 10.0) * empresas[i].historico[t];
            }
        }

        double rp = Main.calcularRpMedio(rpMeses);
        double desvio = Main.calcularDesvioPadrao(rpMeses, rp);
        double sharpe = Main.calcularSharpe(rp, desvio);
        
        double fitness = maxSharpe ? sharpe : rp;

        if (fitness > melhorFitness) {
            melhorFitness = fitness;
            melhorRp = rp;
            melhorDesvio = desvio;
            melhorSharpe = sharpe;
            for (int i = 0; i < N; i++) {
                melhoresPesos[i] = pesos[i];
            }
        }
    }
}