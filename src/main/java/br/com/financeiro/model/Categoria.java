/*Esta classe representará as categorias financeiras cadastradas no sistema, como Alimentação, Transporte e Salário. */
package br.com.financeiro.model;

public class Categoria {

    private int id;
    private String nome;
    private String tipo;

    public Categoria(int id, String nome, String tipo) {
        this.id = id;
        this.nome = nome;
        this.tipo = tipo;
    }

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getTipo() {
        return tipo;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
