package com.ds151.carteira.data;

import android.content.Context;
import android.content.SharedPreferences;

import com.ds151.carteira.model.Moeda;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Guarda o saldo de cada moeda no aparelho. Os dados continuam
 * disponíveis depois que o app é fechado.
 */
public class CarteiraRepository {

    private static final String PREFS = "carteira";

    private final SharedPreferences prefs;

    public CarteiraRepository(Context context) {
        prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public BigDecimal getSaldo(Moeda moeda) {
        String raw = prefs.getString(chave(moeda), "0");
        try {
            return new BigDecimal(raw);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    public boolean possuiSaldo(Moeda moeda, BigDecimal valor) {
        return getSaldo(moeda).compareTo(valor) >= 0;
    }

    public boolean depositar(BigDecimal valor) {
        BigDecimal novo = getSaldo(Moeda.BRL).add(valor);
        return salvar(Moeda.BRL, novo);
    }

    public boolean aplicarConversao(Moeda origem, BigDecimal valorOrigem,
                                    Moeda destino, BigDecimal valorDestino) {
        BigDecimal novoOrigem = getSaldo(origem).subtract(valorOrigem);
        BigDecimal novoDestino = getSaldo(destino).add(valorDestino);
        if (novoOrigem.signum() < 0) {
            novoOrigem = BigDecimal.ZERO;
        }
        return prefs.edit()
                .putString(chave(origem), normalizar(origem, novoOrigem))
                .putString(chave(destino), normalizar(destino, novoDestino))
                .commit();
    }

    private boolean salvar(Moeda moeda, BigDecimal valor) {
        return prefs.edit().putString(chave(moeda), normalizar(moeda, valor)).commit();
    }

    private String normalizar(Moeda moeda, BigDecimal valor) {
        int escala = moeda.isCripto() ? 8 : 2;
        return valor.setScale(escala, RoundingMode.HALF_UP).toPlainString();
    }

    private String chave(Moeda moeda) {
        return "saldo_" + moeda.getCodigo();
    }
}
