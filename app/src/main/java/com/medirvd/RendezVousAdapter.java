package com.medirvd;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * Adaptateur RecyclerView pour l'affichage de la liste des rendez-vous.
 */
public class RendezVousAdapter extends RecyclerView.Adapter<RendezVousAdapter.RendezVousViewHolder> {

    private final Context context;
    private List<RendezVous> listeRdv;
    private final Runnable onRdvChangedListener;

    public RendezVousAdapter(Context context, List<RendezVous> listeRdv, Runnable onRdvChangedListener) {
        this.context = context;
        this.listeRdv = listeRdv;
        this.onRdvChangedListener = onRdvChangedListener;
    }

    public void updateList(List<RendezVous> nouvelleListe) {
        this.listeRdv = nouvelleListe;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RendezVousViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_rendezvous, parent, false);
        return new RendezVousViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RendezVousViewHolder holder, int position) {
        RendezVous rdv = listeRdv.get(position);

        holder.tvNomMedecin.setText(rdv.getNomMedecin());
        holder.tvSpecialite.setText(rdv.getSpecialiteMedecin());
        holder.tvDate.setText(rdv.getDate());
        holder.tvHeure.setText(rdv.getHeure());
        holder.tvStatut.setText(rdv.getStatut());

        // Couleur dynamique du statut
        if ("CONFIRME".equalsIgnoreCase(rdv.getStatut())) {
            holder.tvStatut.setTextColor(Color.parseColor("#2E7D32")); // Vert
            holder.btnAnnulerRdv.setVisibility(View.VISIBLE);
        } else if ("ANNULE".equalsIgnoreCase(rdv.getStatut())) {
            holder.tvStatut.setTextColor(Color.parseColor("#D32F2F")); // Rouge
            holder.btnAnnulerRdv.setVisibility(View.GONE);
        } else {
            holder.tvStatut.setTextColor(Color.parseColor("#718096")); // Gris
            holder.btnAnnulerRdv.setVisibility(View.GONE);
        }

        // Action 1 : Afficher les détails du rendez-vous sans changer d'écran
        holder.btnDetailsRdv.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Détails du Rendez-vous #" + rdv.getId())
                    .setMessage("Médecin : " + rdv.getNomMedecin() + "\n" +
                            "Spécialité : " + rdv.getSpecialiteMedecin() + "\n" +
                            "Date : " + rdv.getDate() + " à " + rdv.getHeure() + "\n" +
                            "Statut : " + rdv.getStatut())
                    .setIcon(R.drawable.ic_calendar)
                    .setPositiveButton("Fermer", (dialog, which) -> dialog.dismiss())
                    .show();
        });

        // Action 2 : Annuler le rendez-vous sans créer une nouvelle interface
        holder.btnAnnulerRdv.setOnClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Annuler le Rendez-vous")
                    .setMessage("Êtes-vous sûr de vouloir annuler ce rendez-vous avec " + rdv.getNomMedecin() + " ?")
                    .setIcon(R.drawable.ic_logout)
                    .setPositiveButton("Oui, annuler", (dialog, which) -> {
                        boolean succes = RendezVousRepository.getInstance().annulerRendezVous(rdv.getId());
                        if (succes) {
                            Toast.makeText(context, "Rendez-vous annulé avec succès.", Toast.LENGTH_SHORT).show();
                            if (onRdvChangedListener != null) {
                                onRdvChangedListener.run();
                            }
                        }
                    })
                    .setNegativeButton("Non", (dialog, which) -> dialog.dismiss())
                    .show();
        });
    }

    @Override
    public int getItemCount() {
        return listeRdv != null ? listeRdv.size() : 0;
    }

    public static class RendezVousViewHolder extends RecyclerView.ViewHolder {
        TextView tvNomMedecin, tvSpecialite, tvDate, tvHeure, tvStatut;
        Button btnDetailsRdv, btnAnnulerRdv;

        public RendezVousViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNomMedecin = itemView.findViewById(R.id.tvRdvNomMedecinItem);
            tvSpecialite = itemView.findViewById(R.id.tvRdvSpecialiteItem);
            tvDate = itemView.findViewById(R.id.tvRdvDateItem);
            tvHeure = itemView.findViewById(R.id.tvRdvHeureItem);
            tvStatut = itemView.findViewById(R.id.tvRdvStatutItem);
            btnDetailsRdv = itemView.findViewById(R.id.btnDetailsRdv);
            btnAnnulerRdv = itemView.findViewById(R.id.btnAnnulerRdv);
        }
    }
}