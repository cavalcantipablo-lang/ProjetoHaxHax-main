package haxHax.loja;

// Poderes que o jogador pode comprar na loja e usar durante a partida
public enum Poder {
    BARREIRA_DEFENSIVA("Barreira Defensiva", 10, "Cria uma parede temporária diante do seu gol"),
    CHUTE_CERTEIRO("Chute Certeiro", 20, "Chuta direto ao centro do gol");

    private final String nome;
    private final int preco;
    private final String descricao;

    Poder(String nome, int preco, String descricao) {
        this.nome = nome;
        this.preco = preco;
        this.descricao = descricao;
    }

    public String getNome() {
        return nome;
    }

    public int getPreco() {
        return preco;
    }

    public String getDescricao() {
        return descricao;
    }
}