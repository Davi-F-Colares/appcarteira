package com.ds151.carteira.adapter;

import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.ds151.carteira.R;
import com.ds151.carteira.data.CarteiraRepository;
import com.ds151.carteira.databinding.ItemRecursoBinding;
import com.ds151.carteira.model.Moeda;
import com.ds151.carteira.util.Dinheiro;

import java.util.List;

public class RecursoAdapter extends RecyclerView.Adapter<RecursoAdapter.ViewHolder> {

    private final List<Moeda> moedas;
    private final CarteiraRepository carteira;

    public RecursoAdapter(List<Moeda> moedas, CarteiraRepository carteira) {
        this.moedas = moedas;
        this.carteira = carteira;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRecursoBinding binding = ItemRecursoBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Moeda moeda = moedas.get(position);
        holder.binding.txtNome.setText(moeda.getNome());
        holder.binding.txtCodigo.setText(moeda.getCodigo());
        holder.binding.txtSigla.setText(moeda.getCodigo());
        holder.binding.txtValor.setText(Dinheiro.formatar(moeda, carteira.getSaldo(moeda)));

        GradientDrawable circulo = new GradientDrawable();
        circulo.setShape(GradientDrawable.OVAL);
        circulo.setColor(ContextCompat.getColor(holder.itemView.getContext(), cor(moeda)));
        holder.binding.txtSigla.setBackground(circulo);
    }

    @Override
    public int getItemCount() {
        return moedas.size();
    }

    private int cor(Moeda moeda) {
        return switch (moeda) {
            case BRL -> R.color.brl;
            case USD -> R.color.usd;
            case EUR -> R.color.eur;
            case BTC -> R.color.btc;
            case ETH -> R.color.eth;
        };
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final ItemRecursoBinding binding;

        ViewHolder(ItemRecursoBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
