package com.example.apptosmetodologias;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class RestauranteAdapter extends RecyclerView.Adapter<RestauranteAdapter.ViewHolder> {

    public static final int MAX_SELECCION = 2;

    public interface OnRestauranteListener {
        void onSeleccionCambiada(int cantidad);
        void onAbrirDetalle(Restaurante restaurante);
    }

    private List<Restaurante> listaRestaurantes;
    private List<Restaurante> seleccionados = new ArrayList<>();
    private Context context;
    private OnRestauranteListener listener;
    private boolean modoSeleccion = false;

    public RestauranteAdapter(Context context, List<Restaurante> listaRestaurantes, OnRestauranteListener listener) {
        this.context = context;
        this.listaRestaurantes = listaRestaurantes;
        this.listener = listener;
    }

    public void setModoSeleccion(boolean modoSeleccion) {
        this.modoSeleccion = modoSeleccion;
        seleccionados.clear();
        notifyDataSetChanged();
    }

    public List<Restaurante> getSeleccionados() {
        return seleccionados;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View vista = LayoutInflater.from(context).inflate(R.layout.item_restaurante, parent, false);
        return new ViewHolder(vista);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Restaurante restaurante = listaRestaurantes.get(position);

        holder.tvNombre.setText(Traducciones.t(holder.itemView.getContext(), restaurante.getNombre()));
        holder.tvHorarioDireccion.setText(Traducciones.horarioDireccion(holder.itemView.getContext(), restaurante));
        holder.tvValoracion.setText(restaurante.getEstrellas());

        Set<String> alergenosActivos = AlergenosHelper.getAlergenosActivos(context);
        int compatibles = AlergenosHelper.contarPlatosAptos(context, restaurante);
        holder.tvCompatibilidadAlergenos.setText(compatibles == 0
                ? context.getString(R.string.compatibilidad_cero)
                : context.getResources().getQuantityString(
                R.plurals.compatibilidad_platos, compatibles, compatibles));
        holder.tvCompatibilidadAlergenos.setTextColor(ContextCompat.getColor(
                context, compatibles == 0 ? R.color.rojo_750 : R.color.verde_950));

        if (alergenosActivos.isEmpty()) {
            holder.tvFiltroAlergenos.setText(R.string.compatibilidad_sin_filtros);
        } else {
            holder.tvFiltroAlergenos.setText(context.getString(
                    R.string.compatibilidad_filtro,
                    AlergenosHelper.resumenAlergenos(alergenosActivos)));
        }

        // Fotos: portada + primeros platos compatibles que tengan imagen
        List<Integer> fotos = new ArrayList<>();
        if (restaurante.getPortada() != 0) {
            fotos.add(restaurante.getPortada());
        }
        for (Plato p : restaurante.getPlatos()) {
            if (AlergenosHelper.esPlatoApto(context, p)
                    && p.getImagen() != 0 && fotos.size() < 3) {
                fotos.add(p.getImagen());
            }
        }
        ponerFoto(holder.ivFoto1, fotos, 0);
        ponerFoto(holder.ivFoto2, fotos, 1);
        ponerFoto(holder.ivFoto3, fotos, 2);

        if (seleccionados.contains(restaurante)) {
            holder.itemView.setBackgroundResource(R.drawable.bg_tarjeta_seleccionada);
        } else {
            holder.itemView.setBackgroundResource(R.drawable.bg_tarjeta);
        }

        // Corazón: opaco si es favorito, semitransparente si no
        boolean favorito = FavoritosHelper.esFavorito(context, restaurante.getId());
        holder.btnFavorito.setAlpha(favorito ? 1f : 0.4f);

        holder.itemView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (modoSeleccion) {
                    if (seleccionados.contains(restaurante)) {
                        seleccionados.remove(restaurante);
                    } else if (seleccionados.size() < MAX_SELECCION) {
                        seleccionados.add(restaurante);
                    } else {
                        Toast.makeText(context, R.string.comparacion_maximo, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    notifyItemChanged(holder.getBindingAdapterPosition());
                    listener.onSeleccionCambiada(seleccionados.size());
                } else {
                    listener.onAbrirDetalle(restaurante);
                }
            }
        });

        holder.btnFavorito.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean ahora = FavoritosHelper.alternar(context, restaurante.getId());
                Toast.makeText(context, ahora ? R.string.favorito_anadido : R.string.favorito_eliminado,
                        Toast.LENGTH_SHORT).show();
                notifyItemChanged(holder.getBindingAdapterPosition());
            }
        });

        holder.btnReportar.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Toast.makeText(context, R.string.proximamente, Toast.LENGTH_SHORT).show();
            }
        });
    }
    // Si no hay foto para ese hueco, se queda el recuadro gris del layout
    private void ponerFoto(ImageView iv, List<Integer> fotos, int indice) {
        if (indice < fotos.size()) {
            iv.setImageResource(fotos.get(indice));
        } else {
            iv.setImageDrawable(null);
        }
    }
    @Override
    public int getItemCount() {
        return listaRestaurantes.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvNombre, tvHorarioDireccion, tvValoracion;
        TextView tvCompatibilidadAlergenos, tvFiltroAlergenos;
        ImageButton btnReportar, btnFavorito;
        ImageView ivFoto1, ivFoto2, ivFoto3;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNombre = itemView.findViewById(R.id.tvNombre);
            tvHorarioDireccion = itemView.findViewById(R.id.tvHorarioDireccion);
            tvValoracion = itemView.findViewById(R.id.tvValoracion);
            tvCompatibilidadAlergenos = itemView.findViewById(R.id.tvCompatibilidadAlergenos);
            tvFiltroAlergenos = itemView.findViewById(R.id.tvFiltroAlergenos);
            btnReportar = itemView.findViewById(R.id.btnReportar);
            btnFavorito = itemView.findViewById(R.id.btnFavorito);
            ivFoto1 = itemView.findViewById(R.id.ivFoto1);
            ivFoto2 = itemView.findViewById(R.id.ivFoto2);
            ivFoto3 = itemView.findViewById(R.id.ivFoto3);
        }
    }}