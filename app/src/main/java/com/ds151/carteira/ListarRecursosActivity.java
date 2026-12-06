package com.ds151.carteira;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.ds151.carteira.adapter.RecursoAdapter;
import com.ds151.carteira.data.CarteiraRepository;
import com.ds151.carteira.databinding.ActivityListarBinding;
import com.ds151.carteira.model.Moeda;

import java.util.Arrays;

public class ListarRecursosActivity extends AppCompatActivity {

    private ActivityListarBinding binding;
    private RecursoAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityListarBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());
        adapter = new RecursoAdapter(Arrays.asList(Moeda.values()), new CarteiraRepository(this));
        binding.lista.setLayoutManager(new LinearLayoutManager(this));
        binding.lista.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.notifyDataSetChanged();
    }
}
