package br.com.financeiro.model;

// Esta classe representará as transferências financeiras realizadas entre contas.

public class Transferencia {

    private int id;
    private int contaOrigemId;
    private int contaDestinoId;
    private double valor;
    private String data;
    private String descricao;

    public Transferencia(int id, int contaOrigemId,
            int contaDestinoId, double valor,
            String data, String descricao) {

        this.id = id;
        this.contaOrigemId = contaOrigemId;
        this.contaDestinoId = contaDestinoId;
        this.valor = valor;
        this.data = data;
        this.descricao = descricao;
    }

    public int getId() {
        return id;
    }

    public int getContaOrigemId() {
        return contaOrigemId;
    }

    public int getContaDestinoId() {
        return contaDestinoId;
    }

    public double getValor() {
        return valor;
    }

    public String getData() {
        return data;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setContaOrigemId(int contaOrigemId) {
        this.contaOrigemId = contaOrigemId;
    }

    public void setContaDestinoId(int contaDestinoId) {
        this.contaDestinoId = contaDestinoId;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public void setData(String data) {
        this.data = data;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }
}
