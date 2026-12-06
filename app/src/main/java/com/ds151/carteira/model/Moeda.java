package com.ds151.carteira.model;

public enum Moeda {
    BRL("BRL", "Real", "R$"),
    USD("USD", "Dólar", "US$"),
    EUR("EUR", "Euro", "€"),
    BTC("BTC", "Bitcoin", "BTC"),
    ETH("ETH", "Ethereum", "ETH");

    private final String codigo;
    private final String nome;
    private final String simbolo;

    Moeda(String codigo, String nome, String simbolo) {
        this.codigo = codigo;
        this.nome = nome;
        this.simbolo = simbolo;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNome() {
        return nome;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public boolean isCripto() {
        return this == BTC || this == ETH;
    }

    @Override
    public String toString() {
        return nome + " (" + simbolo + ")";
    }
}
