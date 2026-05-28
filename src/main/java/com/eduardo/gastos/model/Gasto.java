package com.eduardo.gastos.model;

import java.time.LocalDate;

/**
 * Representa um gasto pessoal.
 * Autor: Eduardo Henrique Dos Santos
 */
public class Gasto {

    private int id;
    private String descricao;
    private double valor;
    private String categoria;
    private LocalDate data;

    public Gasto() {}

    public Gasto(String descricao, double valor, String categoria, LocalDate data) {
        this.descricao = descricao;
        this.valor = valor;
        this.categoria = categoria;
        this.data = data;
    }

    public Gasto(int id, String descricao, double valor, String categoria, LocalDate data) {
        this.id = id;
        this.descricao = descricao;
        this.valor = valor;
        this.categoria = categoria;
        this.data = data;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }

    public String getCategoria() { return categoria; }
    public void setCategoria(String categoria) { this.categoria = categoria; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    @Override
    public String toString() {
        return String.format("[%d] %s — R$ %.2f (%s) em %s", id, descricao, valor, categoria, data);
    }
}
