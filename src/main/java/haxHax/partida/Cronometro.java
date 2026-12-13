package haxHax.partida;

public class Cronometro {
    private static final int DURACAO_PADRAO = 120;
    private static final long NANOS_POR_SEGUNDO = 1_000_000_000L;

    private volatile long tempoRestante;
    private volatile long ultimoInstante;
    private volatile boolean ativo;
    private final long duracaoInicial;

    public Cronometro() {
        this(DURACAO_PADRAO);
    }

    public Cronometro(int duracaoSegundos) {
        if (duracaoSegundos <= 0) {
            throw new IllegalArgumentException(
                    "A duração deve ser maior que zero."
            );
        }

        this.duracaoInicial = duracaoSegundos * NANOS_POR_SEGUNDO;
        this.tempoRestante = duracaoInicial;
        this.ativo = false;
    }

    public synchronized void iniciar() {
        if (!ativo && !isFinalizado()) {
            ultimoInstante = System.nanoTime();
            ativo = true;
        }
    }

    public synchronized void atualizar() {
        if (!ativo) {
            return;
        }

        long instanteAtual = System.nanoTime();
        long tempoDecorrido = Math.max(0L, instanteAtual - ultimoInstante);

        tempoRestante = Math.max(0L, tempoRestante - tempoDecorrido);
        ultimoInstante = instanteAtual;

        if (tempoRestante == 0L) {
            ativo = false;
        }
    }

    public synchronized void parar() {
        atualizar();
        ativo = false;
    }

    public synchronized void reiniciar() {
        tempoRestante = duracaoInicial;
        ultimoInstante = System.nanoTime();
        ativo = false;
    }

    public int getMinutos() {
        return (int) (getTempoRestanteEmSegundos() / 60);
    }

    public int getSegundos() {
        return (int) (getTempoRestanteEmSegundos() % 60);
    }

    public long getTempoRestanteEmSegundos() {
        return (tempoRestante + 999_999_999L) / NANOS_POR_SEGUNDO;
    }

    public String getTempoFormatado() {
        return String.format(
                "%02d:%02d",
                getMinutos(),
                getSegundos()
        );
    }

    public boolean isFinalizado() {
        return tempoRestante <= 0L;
    }

    public boolean isAtivo() {
        return ativo;
    }
}