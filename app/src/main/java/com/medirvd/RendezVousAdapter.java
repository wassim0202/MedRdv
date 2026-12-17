package com.medirvd;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.appcompat.widget.PopupMenu;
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
        View view = LayoutInflater.from(context).inflate(R.layout.item_rdv, parent, false);
        return new RendezVousViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RendezVousViewHolder holder, int position) {
        RendezVous rdv = listeRdv.get(position);

        holder.tvNomMedecin.setText(rdv.getNomMedecin());
        holder.tvSpecialite.setText(rdv.getSpecialiteMedecin());
        holder.tvDate.setText(rdv.getDate());
        holder.tvHeure.setText(rdv.getHeure());
        holder.tvStatut.setText("CONFIRME".equals(rdv.getStatut()) ? "Confirmé" :
                "ANNULE".equals(rdv.getStatut()) ? "Annulé" : "Terminé");

        // Couleur dynamique du statut
        if ("CONFIRME".equalsIgnoreCase(rdv.getStatut())) {
            holder.tvStatut.setTextColor(Color.parseColor("#006F69")); // Vert
        } else if ("ANNULE".equalsIgnoreCase(rdv.getStatut())) {
            holder.tvStatut.setTextColor(Color.parseColor("#D32F2F")); // Rouge
        } else {
            holder.tvStatut.setTextColor(Color.parseColor("#506A77")); // Gris
        }

        holder.menu.setOnClickListener(v -> {
            RendezVousRepository repo = new RendezVousRepository(context);
            RendezVous current = repo.getById(rdv.getId());
            if (current == null) {
                onRdvChangedListener.run();
                return;
            }
            PopupMenu popup = new PopupMenu(context, v);
            popup.inflate(R.menu.menu_popup_rdv);
            popup.getMenu().findItem(R.id.action_edit_rdv).setVisible(current.editable());
            popup.getMenu().findItem(R.id.action_cancel_rdv).setVisible(current.editable());
            popup.setOnMenuItemClickListener(item -> {
                int action = item.getItemId();
                if (action == R.id.action_view_rdv) {
                    context.startActivity(new android.content.Intent(context, ConfirmationRdvActivity.class)
                            .putExtra("rendezVousId", rdv.getId()).putExtra("details", true));
                } else if (action == R.id.action_edit_rdv) {
                    PrendreRdvActivity.open(context, rdv.getPatientId(), rdv.getMedecinId(), rdv.getId());
                } else if (action == R.id.action_cancel_rdv) {
                    confirmCancel(rdv);
                } else return false;
                return true;
            });
            popup.show();
        });
    }

    private void confirmCancel(RendezVous rdv) {
        new AlertDialog.Builder(context)
                .setTitle("Annuler le Rendez-vous")
                .setMessage("Êtes-vous sûr de vouloir annuler ce rendez-vous avec " + rdv.getNomMedecin() + " ?")
                .setIcon(R.drawable.ic_logout)
                .setPositiveButton("Oui, annuler", (dialog, which) -> {
                    boolean succes = new RendezVousRepository(context).cancelRendezVous(rdv.getId(), new SessionManager(context).getPatientId());
                    if (succes) {
                        Toast.makeText(context, "Rendez-vous annulé avec succès.", Toast.LENGTH_SHORT).show();
                        if (onRdvChangedListener != null) {
                            onRdvChangedListener.run();
                        }
                    }
                })
                .setNegativeButton("Non", (dialog, which) -> dialog.dismiss())
                .show();
    }

    @Override
    public int getItemCount() {
        return listeRdv != null ? listeRdv.size() : 0;
    }

    public static class RendezVousViewHolder extends RecyclerView.ViewHolder {
        TextView tvNomMedecin, tvSpecialite, tvDate, tvHeure, tvStatut;
        final View menu;

        public RendezVousViewHolder(@NonNull View itemView) {
            super(itemView);
            tvNomMedecin = itemView.findViewById(R.id.tvRdvNomMedecinItem);
            tvSpecialite = itemView.findViewById(R.id.tvRdvSpecialiteItem);
            tvDate = itemView.findViewById(R.id.tvRdvDateItem);
            tvHeure = itemView.findViewById(R.id.tvRdvHeureItem);
            tvStatut = itemView.findViewById(R.id.tvRdvStatutItem);
            menu = itemView.findViewById(R.id.btnMenuRdv);
        }
    }
}