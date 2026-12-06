package com.ds151.carteira;

import android.os.Bundle;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.ds151.carteira.data.CarteiraRepository;
import com.ds151.carteira.databinding.ActivityDepositoBinding;
import com.ds151.carteira.model.Moeda;
import com.ds151.carteira.util.Dinheiro;

import java.math.BigDecimal;

public class DepositoActivity extends AppCompatActivity {

    private ActivityDepositoBinding binding;
    private CarteiraRepository carteira;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDepositoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        carteira = new CarteiraRepository(this);

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        binding.btnDepositar.setOnClickListener(v -> confirmarDeposito());
        binding.edtValor.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_DONE) {
                confirmarDeposito();
                return true;
            }
            return false;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        atualizarSaldo();
    }

    private void confirmarDeposito() {
        esconderTeclado();
        BigDecimal valor;
        try {
            valor = Dinheiro.normalizar(Moeda.BRL, Dinheiro.lerValor(textoValor()));
        } catch (NumberFormatException e) {
            mostrarMensagem(getString(R.string.erro_valor_invalido), false);
            return;
        }
        if (valor.signum() <= 0) {
            mostrarMensagem(getString(R.string.erro_valor_invalido), false);
            return;
        }
        if (!carteira.depositar(valor)) {
            mostrarMensagem(getString(R.string.erro_salvar), false);
            return;
        }
        binding.edtValor.setText("");
        atualizarSaldo();
        mostrarMensagem(getString(R.string.deposito_ok, Dinheiro.formatar(Moeda.BRL, valor)), true);
    }

    private void atualizarSaldo() {
        binding.txtSaldoAtual.setText(Dinheiro.formatar(Moeda.BRL, carteira.getSaldo(Moeda.BRL)));
    }

    private String textoValor() {
        return binding.edtValor.getText() == null ? "" : binding.edtValor.getText().toString();
    }

    private void mostrarMensagem(String texto, boolean sucesso) {
        binding.txtMensagem.setText(texto);
        binding.txtMensagem.setTextColor(ContextCompat.getColor(this, sucesso ? R.color.success : R.color.error));
        binding.txtMensagem.setVisibility(View.VISIBLE);
    }

    private void esconderTeclado() {
        InputMethodManager teclado = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        if (teclado != null) {
            teclado.hideSoftInputFromWindow(binding.edtValor.getWindowToken(), 0);
        }
    }
}
