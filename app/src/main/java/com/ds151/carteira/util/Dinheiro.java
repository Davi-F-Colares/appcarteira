package com.ds151.carteira.util;

import com.ds151.carteira.model.Moeda;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Locale;

public final class Dinheiro {

    private static final Locale PT_BR = new Locale("pt", "BR");

    private Dinheiro() {
    }

    public static BigDecimal lerValor(String texto) {
        if (texto == null) {
            throw new NumberFormatException("vazio");
        }
        String s = texto.trim()
                .replace("R$", "")
                .replace("US$", "")
                .replace("€", "")
                .replace(" ", "");
        if (s.isEmpty()) {
            throw new NumberFormatException("vazio");
        }
        if (s.contains(",")) {
            s = s.replace(".", "").replace(",", ".");
        }
        return new BigDecimal(s);
    }

    public static BigDecimal normalizar(Moeda moeda, BigDecimal valor) {
        int escala = moeda.isCripto() ? 8 : 2;
        return valor.setScale(escala, RoundingMode.HALF_UP);
    }

    public static String formatar(Moeda moeda, BigDecimal valor) {
        NumberFormat formato = NumberFormat.getNumberInstance(PT_BR);
        formato.setGroupingUsed(true);
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(moeda.isCripto() ? 8 : 2);
        formato.setRoundingMode(RoundingMode.HALF_UP);
        return moeda.getSimbolo() + " " + formato.format(valor);
    }

    public static String formatarNumero(BigDecimal valor) {
        NumberFormat formato = NumberFormat.getNumberInstance(PT_BR);
        formato.setGroupingUsed(true);
        formato.setMinimumFractionDigits(2);
        formato.setMaximumFractionDigits(8);
        formato.setRoundingMode(RoundingMode.HALF_UP);
        return formato.format(valor);
    }
}
