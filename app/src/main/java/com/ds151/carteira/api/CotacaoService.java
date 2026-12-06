package com.ds151.carteira.api;

import com.ds151.carteira.model.Moeda;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Consulta a Awesome API.
 * Documentação: https://docs.awesomeapi.com.br/api-de-moedas
 *
 * O campo "bid" é quantas unidades da moeda de destino equivalem a 1 unidade
 * da moeda de origem. Pares que a API não publica (por exemplo BRL-BTC)
 * são calculados pelas duas cotações em real.
 */
public final class CotacaoService {

    private static final String BASE = "https://economia.awesomeapi.com.br/json/last/";

    private CotacaoService() {
    }

    public static final class Resultado {
        public final BigDecimal taxa;
        public final BigDecimal valorDestino;
        public final boolean direta;

        Resultado(BigDecimal taxa, BigDecimal valorDestino, boolean direta) {
            this.taxa = taxa;
            this.valorDestino = valorDestino;
            this.direta = direta;
        }
    }

    public static Resultado converter(Moeda origem, Moeda destino, BigDecimal valor) throws IOException {
        Taxa taxa = obterTaxa(origem.getCodigo(), destino.getCodigo());
        int escala = destino.isCripto() ? 8 : 2;
        BigDecimal convertido = valor.multiply(taxa.valor).setScale(escala, RoundingMode.HALF_UP);
        return new Resultado(taxa.valor, convertido, taxa.direta);
    }

    private static Taxa obterTaxa(String origem, String destino) throws IOException {
        BigDecimal direta = tentarBid(origem, destino);
        if (direta != null) {
            return new Taxa(direta, true);
        }

        BigDecimal origemEmReal = "BRL".equals(origem) ? BigDecimal.ONE : tentarBid(origem, "BRL");
        BigDecimal destinoEmReal = "BRL".equals(destino) ? BigDecimal.ONE : tentarBid(destino, "BRL");
        if (origemEmReal == null || destinoEmReal == null || destinoEmReal.signum() == 0) {
            throw new IOException("Cotação indisponível para " + origem + "-" + destino);
        }
        BigDecimal cruzada = origemEmReal.divide(destinoEmReal, 12, RoundingMode.HALF_UP);
        return new Taxa(cruzada, false);
    }

    private static BigDecimal tentarBid(String de, String para) throws IOException {
        HttpURLConnection conexao = (HttpURLConnection) new URL(BASE + de + "-" + para).openConnection();
        try {
            conexao.setRequestMethod("GET");
            conexao.setConnectTimeout(15000);
            conexao.setReadTimeout(15000);
            conexao.setRequestProperty("Accept", "application/json");
            conexao.setRequestProperty("User-Agent", "CarteiraDS151/1.0");

            int codigo = conexao.getResponseCode();
            if (codigo == 404) {
                return null;
            }
            if (codigo != 200) {
                throw new IOException("Falha ao consultar cotação (" + codigo + ")");
            }

            String corpo = ler(conexao.getInputStream());
            JSONObject raiz = new JSONObject(corpo);
            String chave = de + para;
            if (!raiz.has(chave)) {
                return null;
            }
            return new BigDecimal(raiz.getJSONObject(chave).getString("bid"));
        } catch (JSONException e) {
            throw new IOException("Resposta inválida da Awesome API", e);
        } finally {
            conexao.disconnect();
        }
    }

    private static String ler(InputStream entrada) throws IOException {
        StringBuilder texto = new StringBuilder();
        try (BufferedReader leitor = new BufferedReader(new InputStreamReader(entrada, StandardCharsets.UTF_8))) {
            String linha;
            while ((linha = leitor.readLine()) != null) {
                texto.append(linha);
            }
        }
        return texto.toString();
    }

    private static final class Taxa {
        final BigDecimal valor;
        final boolean direta;

        Taxa(BigDecimal valor, boolean direta) {
            this.valor = valor;
            this.direta = direta;
        }
    }
}
