/*A classe Conta representará as contas financeiras cadastradas no sistema, como Nubank e Carteira. */
package br.com.financeiro.model;

public class Conta {

    private int id;
    private String nome;
    private String tipo;

    public Conta(int id, String nome, String tipo) {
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
