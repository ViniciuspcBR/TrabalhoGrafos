package model;

public class No {
    private String codigo; // ex: "A", "B"
    private String nome;   // ex: "Criciúma" (opcional, para a tela visual)

    public No(String codigo) {
        this.codigo = codigo;
        this.nome = codigo; // por padrão o nome é o próprio código
    }

    public No(String codigo, String nome) {
        this.codigo = codigo;
        this.nome = nome;
    }

    public String getCodigo() { return codigo; }
    public String getNome()   { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    @Override
    public String toString() {
        return codigo + " - " + nome;
    }
}