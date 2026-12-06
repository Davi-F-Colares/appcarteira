package com.ds151.carteira;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.ds151.carteira.api.CotacaoService;
import com.ds151.carteira.data.CarteiraRepository;
import com.ds151.carteira.databinding.ActivityConverterBinding;
import com.ds151.carteira.model.Moeda;
import com.ds151.carteira.util.Dinheiro;

import java.math.BigDecimal;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConverterActivity extends AppCompatActivity {

    private ActivityConverterBinding binding;
    private CarteiraRepository carteira;
    private final ExecutorService executor = Executors.newSingleThreadExecutor();
    private boolean emAndamento;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityConverterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        carteira = new CarteiraRepository(this);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.spinnerOrigem.setAdapter(criarAdapter());
        binding.spinnerDestino.setAdapter(criarAdapter());
        binding.spinnerDestino.setSelection(1);

        AdapterView.OnItemSelectedListener aoTrocar = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                atualizarSaldoDisponivel();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        binding.spinnerOrigem.setOnItemSelectedListener(aoTrocar);
        binding.spinnerDestino.setOnItemSelectedListener(aoTrocar);

        binding.btnConverter.setOnClickListener(v -> converter());
        binding.edtValor.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                converter();
                return true;
            }
            return false;
        });
        atualizarSaldoDisponivel();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executor.shutdownNow();
    }

    private ArrayAdapter<Moeda> criarAdapter() {
        ArrayAdapter<Moeda> adapter = new ArrayAdapter<>(this, R.layout.item_spinner, Moeda.values());
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        return adapter;
    }

    private void converter() {
        if (emAndamento) {
            return;
        }
        esconderTeclado();
        binding.txtMensagem.setVisibility(View.GONE);
        binding.cardResultado.setVisibility(View.GONE);

        Moeda origem = (Moeda) binding.spinnerOrigem.getSelectedItem();
        Moeda destino = (Moeda) binding.spinnerDestino.getSelectedItem();
        if (origem == destino) {
            mostrarErro(getString(R.string.erro_mesma_moeda));
            return;
        }

        BigDecimal valor;
        try {
            valor = Dinheiro.normalizar(origem, Dinheiro.lerValor(textoValor()));
        } catch (NumberFormatException e) {
            mostrarErro(getString(R.string.erro_valor_invalido));
            return;
        }
        if (valor.signum() <= 0) {
            mostrarErro(getString(R.string.erro_valor_invalido));
            return;
        }
        if (!carteira.possuiSaldo(origem, valor)) {
            mostrarErro(getString(
                    R.string.erro_saldo,
                    origem.getNome(),
                    Dinheiro.formatar(origem, carteira.getSaldo(origem))));
            return;
        }

        setCarregando(true);
        executor.execute(() -> {
            try {
                CotacaoService.Resultado resultado = CotacaoService.converter(origem, destino, valor);
                runOnUiThread(() -> {
                    if (isDestroyed()) {
                        return;
                    }
                    if (!carteira.aplicarConversao(origem, valor, destino, resultado.valorDestino)) {
                        mostrarErro(getString(R.string.erro_salvar));
                    } else {
                        mostrarSucesso(origem, destino, valor, resultado);
                    }
                    setCarregando(false);
                });
            } catch (Exception e) {
                runOnUiThread(() -> {
                    if (isDestroyed()) {
                        return;
                    }
                    mostrarErro(getString(R.string.erro_cotacao));
                    setCarregando(false);
                });
            }
        });
    }

    private void mostrarSucesso(Moeda origem, Moeda destino, BigDecimal valor, CotacaoService.Resultado resultado) {
        binding.txtResultadoValor.setText(Dinheiro.formatar(destino, resultado.valorDestino));
        StringBuilder detalhe = new StringBuilder();
        detalhe.append("Cotação: 1 ")
                .append(origem.getCodigo())
                .append(" = ")
                .append(Dinheiro.formatarNumero(resultado.taxa))
                .append(" ")
                .append(destino.getCodigo())
                .append("\nDebitado: ")
                .append(Dinheiro.formatar(origem, valor))
                .append("\nCreditado: ")
                .append(Dinheiro.formatar(destino, resultado.valorDestino))
                .append("\n\nNovo saldo em ")
                .append(origem.getNome())
                .append(": ")
                .append(Dinheiro.formatar(origem, carteira.getSaldo(origem)))
                .append("\nNovo saldo em ")
                .append(destino.getNome())
                .append(": ")
                .append(Dinheiro.formatar(destino, carteira.getSaldo(destino)));
        if (!resultado.direta) {
            detalhe.append("\n\n").append(getString(R.string.resultado_via_brl));
        }
        binding.txtResultadoDetalhe.setText(detalhe.toString());
        binding.cardResultado.setVisibility(View.VISIBLE);
        atualizarSaldoDisponivel();
    }

    private void mostrarErro(String texto) {
        binding.txtMensagem.setText(texto);
        binding.txtMensagem.setTextColor(ContextCompat.getColor(this, R.color.error));
        binding.txtMensagem.setVisibility(View.VISIBLE);
    }

    private void setCarregando(boolean carregando) {
        emAndamento = carregando;
        binding.progress.setVisibility(carregando ? View.VISIBLE : View.GONE);
        binding.txtProgresso.setVisibility(carregando ? View.VISIBLE : View.GONE);
        binding.btnConverter.setEnabled(!carregando);
        binding.spinnerOrigem.setEnabled(!carregando);
        binding.spinnerDestino.setEnabled(!carregando);
        binding.edtValor.setEnabled(!carregando);
    }

    private void atualizarSaldoDisponivel() {
        Moeda origem = (Moeda) binding.spinnerOrigem.getSelectedItem();
        if (origem == null) {
            return;
        }
        binding.txtSaldoDisponivel.setText(getString(
                R.string.saldo_disponivel,
                origem.getNome(),
                Dinheiro.formatar(origem, carteira.getSaldo(origem))));
    }

    private String textoValor() {
        return binding.edtValor.getText() == null ? "" : binding.edtValor.getText().toString();
    }

    private void esconderTeclado() {
        InputMethodManager teclado = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (teclado != null) {
            teclado.hideSoftInputFromWindow(binding.edtValor.getWindowToken(), 0);
        }
    }
}
