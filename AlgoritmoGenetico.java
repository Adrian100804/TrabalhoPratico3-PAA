import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class AlgoritmoGenetico {
    private Empresa[] empresas;
    private int N;
    private boolean maxSharpe;
    private Random rand;

    private int popSize = 50; 
    private int maxGeracoes = 100;
    private double txCruzamento = 0.8;
    private double txMutacao = 0.1;
    private int tamanhoTorneio = 3;

    public AlgoritmoGenetico(Empresa[] empresas, boolean maxSharpe, long seed) {
        this.empresas = empresas;
        this.N = empresas.length;
        this.maxSharpe = maxSharpe;
        this.rand = new Random(seed);
    }

    public Resultado executar() {
        long inicio = System.nanoTime();
        
        List<int[]> populacao = inicializarPopulacao();
        int[] melhorGlobal = new int[N];
        double melhorFitnessGlobal = -999999.0;

        for (int g = 0; g < maxGeracoes; g++) {
            List<Double> fitnessPop = new ArrayList<>();
            int melhorIdxLocal = 0;
            double melhorFitLocal = -999999.0;

            for (int i = 0; i < popSize; i++) {
                double fit = avaliar(populacao.get(i));
                fitnessPop.add(fit);
                if (fit > melhorFitLocal) {
                    melhorFitLocal = fit;
                    melhorIdxLocal = i;
                }
            }

            if (melhorFitLocal > melhorFitnessGlobal) {
                melhorFitnessGlobal = melhorFitLocal;
                melhorGlobal = populacao.get(melhorIdxLocal).clone();
            }

            List<int[]> novaPopulacao = new ArrayList<>();
            novaPopulacao.add(melhorGlobal.clone()); 

            while (novaPopulacao.size() < popSize) {
                int[] pai1 = selecaoTorneio(populacao, fitnessPop);
                int[] pai2 = selecaoTorneio(populacao, fitnessPop);
                int[] filho = new int[N];

                if (rand.nextDouble() < txCruzamento) {
                    for (int i = 0; i < N; i++) {
                        if (rand.nextBoolean()) {
                            filho[i] = pai1[i];
                        } else {
                            filho[i] = pai2[i];
                        }
                    }
                    reparar(filho);
                } else {
                    filho = pai1.clone();
                }

                mutar(filho);
                novaPopulacao.add(filho);
            }
            populacao = novaPopulacao;
        }

        double[] rpMeses = new double[12];
        for (int t = 0; t < 12; t++) {
            for (int i = 0; i < N; i++) {
                rpMeses[t] += (melhorGlobal[i] / 10.0) * empresas[i].historico[t];
            }
        }
        
        double rp = Main.calcularRpMedio(rpMeses);
        double desvio = Main.calcularDesvioPadrao(rpMeses, rp);

        Resultado res = new Resultado();
        res.pesos = melhorGlobal;
        res.rp = rp;
        res.desvio = desvio;
        res.sharpe = Main.calcularSharpe(rp, desvio);
        res.rReal = Main.calcularRetornoReal(melhorGlobal, empresas);
        res.tempoMs = (System.nanoTime() - inicio) / 1_000_000;
        return res;
    }

    private List<int[]> inicializarPopulacao() {
        List<int[]> pop = new ArrayList<>();
        for (int i = 0; i < popSize; i++) {
            int[] ind = new int[N];
            int soma = 0;
            while (soma < 10) {
                ind[rand.nextInt(N)]++;
                soma++;
            }
            pop.add(ind);
        }
        return pop;
    }

    private double avaliar(int[] cromossomo) {
        double[] rpMeses = new double[12];
        for (int t = 0; t < 12; t++) {
            for (int i = 0; i < N; i++) {
                rpMeses[t] += (cromossomo[i] / 10.0) * empresas[i].historico[t];
            }
        }
        
        double rp = Main.calcularRpMedio(rpMeses);
        if (!maxSharpe) return rp;
        double desvio = Main.calcularDesvioPadrao(rpMeses, rp);
        return Main.calcularSharpe(rp, desvio);
    }

    private int[] selecaoTorneio(List<int[]> pop, List<Double> fitness) {
        int melhorIdx = rand.nextInt(popSize);
        double melhorFit = fitness.get(melhorIdx);
        
        for (int i = 1; i < tamanhoTorneio; i++) {
            int idx = rand.nextInt(popSize);
            if (fitness.get(idx) > melhorFit) {
                melhorFit = fitness.get(idx);
                melhorIdx = idx;
            }
        }
        return pop.get(melhorIdx);
    }

    private void mutar(int[] cromossomo) {
        if (rand.nextDouble() < txMutacao) {
            int origem = rand.nextInt(N);
            int destino = rand.nextInt(N);
            if (cromossomo[origem] > 0) {
                cromossomo[origem]--;
                cromossomo[destino]++;
            }
        }
    }

    private void reparar(int[] cromossomo) {
        int soma = 0;
        for (int i = 0; i < N; i++) {
            soma += cromossomo[i];
        }
        
        while (soma > 10) {
            int idx = rand.nextInt(N);
            if (cromossomo[idx] > 0) {
                cromossomo[idx]--;
                soma--;
            }
        }
        while (soma < 10) {
            int idx = rand.nextInt(N);
            cromossomo[idx]++;
            soma++;
        }
    }
}