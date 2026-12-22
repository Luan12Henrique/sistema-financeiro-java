package br.com.financeiro.model;

// Esta classe representará as movimentações financeiras, como receitas e despesas.

public class Movimentacao {

    private int id;
    private String descricao;
    private double valor;
    private String tipo;
    private String status;
    private String data;
    private int contaId;
    private int categoriaId;

    public Movimentacao(int id, String descricao, double valor,
            String tipo, String status, String data,
            int contaId, int categoriaId) {

        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.tipo = tipo;
        this.status = status;
        this.data = data;
        this.contaId = contaId;
        this.categoriaId = categoriaId;
    }

    public int getId() {
        return id;
    }

    public String getDescricao() {
        return descricao;
    }

    public double getValor() {
        return valor;
    }

    public String getTipo() {
        return tipo;
    }

    public String getStatus() {
        return status;
    }

    public String getData() {
        return data;
    }

    public int getContaId() {
        return contaId;
    }

    public int getCategoriaId() {
        return categoriaId;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public void setValor(double valor) {
        this.valor = valor;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setData(String data) {
        this.data = data;
    }

    public void setContaId(int contaId) {
        this.contaId = contaId;
    }

    public void setCategoriaId(int categoriaId) {
        this.categoriaId = categoriaId;
    }
}
