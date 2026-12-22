package br.com.financeiro.view;

// Esta classe associa um texto legível a um objeto usado em campos de seleção.

public class ComboItem<T> {
    private final String texto;
    private final T valor;

    public ComboItem(String texto, T valor) {
        this.texto = texto;
        this.valor = valor;
    }

    public T getValor() { return valor; }

    @Override
    public String toString() { return texto; }
}
