package com.medirvd;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.Locale;

/**
 * Adaptateur RecyclerView pour l'affichage de la liste des médecins.
 */
public class MedecinAdapter extends RecyclerView.Adapter<MedecinAdapter.MedecinViewHolder> {

    private final Context context;
    private List<Medecin> listeMedecins;

    public MedecinAdapter(Context context, List<Medecin> listeMedecins) {
        this.context = context;
        this.listeMedecins = listeMedecins;
    }

    /**
     * Mettre à jour la liste affichée après une recherche ou un filtrage.
     */
    public void updateList(List<Medecin> nouvelleListe) {
        this.listeMedecins = nouvelleListe;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MedecinViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_medecin, parent, false);
        return new MedecinViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MedecinViewHolder holder, int position) {
        Medecin medecin = listeMedecins.get(position);

        holder.tvNom.setText(medecin.getNom());
        holder.tvSpecialite.setText(medecin.getSpecialite());
        holder.tvCabinetAdresse.setText(String.format("%s - %s", medecin.getCabinet(), medecin.getAdresse()));
        holder.tvTarif.setText(String.format(Locale.getDefault(), "Tarif : %.0f DH", medecin.getTarif()));
        holder.tvDisponibilite.setText(String.format("%s (%s - %s)",
                medecin.getJoursDisponibles(), medecin.getHeureDebut(), medecin.getHeureFin()));

        // Événement au clic sur la carte ou sur le bouton "Voir le médecin"
        View.OnClickListener clickListener = v -> ouvrirDetailMedecin(medecin.getId());

        holder.cardMedecin.setOnClickListener(clickListener);
        holder.btnVoirMedecin.setOnClickListener(clickListener);
    }

    @Override
    public int getItemCount() {
        return listeMedecins != null ? listeMedecins.size() : 0;
    }

    /**
     * Ouvre l'écran de détail du médecin en transmettant medecinId via Intent.
     */
    private void ouvrirDetailMedecin(int medecinId) {
        Intent intent = new Intent(context, DetailMedecinActivity.class);
        intent.putExtra("medecinId", medecinId);
        context.startActivity(intent);
    }

    // Class ViewHolder pour mémoriser les éléments de vue
    public static class MedecinViewHolder extends RecyclerView.ViewHolder {

        CardView cardMedecin;
        TextView tvNom, tvSpecialite, tvCabinetAdresse, tvTarif, tvDisponibilite;
        Button btnVoirMedecin;

        public MedecinViewHolder(@NonNull View itemView) {
            super(itemView);
            cardMedecin = itemView.findViewById(R.id.cardMedecin);
            tvNom = itemView.findViewById(R.id.tvNomMedecin);
            tvSpecialite = itemView.findViewById(R.id.tvSpecialiteMedecin);
            tvCabinetAdresse = itemView.findViewById(R.id.tvCabinetAdresse);
            tvTarif = itemView.findViewById(R.id.tvTarifMedecin);
            tvDisponibilite = itemView.findViewById(R.id.tvDisponibiliteMedecin);
            btnVoirMedecin = itemView.findViewById(R.id.btnVoirMedecin);
        }
    }
}