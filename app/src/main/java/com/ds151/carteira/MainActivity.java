package com.ds151.carteira;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.ds151.carteira.data.CarteiraRepository;
import com.ds151.carteira.databinding.ActivityMainBinding;
import com.ds151.carteira.model.Moeda;
import com.ds151.carteira.util.Dinheiro;

public class MainActivity extends AppCompatActivity {

    private ActivityMainBinding binding;
    private CarteiraRepository carteira;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        carteira = new CarteiraRepository(this);

        binding.cardDepositar.setOnClickListener(v ->
                startActivity(new Intent(this, DepositoActivity.class)));
        binding.cardListar.setOnClickListener(v ->
                startActivity(new Intent(this, ListarRecursosActivity.class)));
        binding.cardConverter.setOnClickListener(v ->
                startActivity(new Intent(this, ConverterActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        binding.txtSaldo.setText(Dinheiro.formatar(Moeda.BRL, carteira.getSaldo(Moeda.BRL)));
    }
}
