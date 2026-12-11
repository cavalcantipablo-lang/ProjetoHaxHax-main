package haxHax.partida;

public class Cronometro {

    private static final int DURACAO_PADRAO = 120;

    private long tempoRestante;
    private long ultimoInstante;
    private boolean ativo;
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

        this.duracaoInicial = duracaoSegundos * 1_000_000_000L;
        this.tempoRestante = duracaoInicial;
        this.ativo = false;
    }

    public void iniciar() {

        if (!ativo && !isFinalizado()) {
            ultimoInstante = System.nanoTime();
            ativo = true;
        }
    }

    public void atualizar() {

        if (!ativo) {
            return;
        }

        long instanteAtual = System.nanoTime();
        long tempoDecorrido = instanteAtual - ultimoInstante;

        tempoRestante = Math.max(
                0,
                tempoRestante - tempoDecorrido
        );

        ultimoInstante = instanteAtual;

        if (tempoRestante == 0) {
            ativo = false;
        }
    }

    public void parar() {
        atualizar();
        ativo = false;
    }

    public void reiniciar() {
        tempoRestante = duracaoInicial;
        ativo = false;
    }

    public int getMinutos() {
        return (int) (getTempoRestanteEmSegundos() / 60);
    }

    public int getSegundos() {
        return (int) (getTempoRestanteEmSegundos() % 60);
    }

    public long getTempoRestanteEmSegundos() {
        return (tempoRestante + 999_999_999L) / 1_000_000_000L;
    }

    public String getTempoFormatado() {
        return String.format(
                "%02d:%02d",
                getMinutos(),
                getSegundos()
        );
    }

    public boolean isFinalizado() {
        return tempoRestante <= 0;
    }

    public boolean isAtivo() {
        return ativo;
    }
}