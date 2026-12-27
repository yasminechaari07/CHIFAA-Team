package com.example.projet_chifaa.staff;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.content.res.AppCompatResources;
import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.session.StaffAccount;
import com.example.projet_chifaa.session.StaffSession;
import com.example.projet_chifaa.staff.data.StatisticsFragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.function.Consumer;

/**
 * Tableau de bord : le rôle connecté et une carte par fonctionnalité.
 * Les cartes viennent du menu du rôle : un rôle ne voit donc que ses fonctionnalités.
 */
public class StaffDashboardFragment extends Fragment {

    public StaffDashboardFragment() {
        super(R.layout.fragment_staff_dashboard);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        StaffAccount account = StaffSession.getAccount();
        if (account == null) {
            return; // L'activité est en train de revenir à l'écran de bienvenue.
        }
        ((ImageView) view.findViewById(R.id.image_role)).setImageResource(account.role.iconRes);
        ((TextView) view.findViewById(R.id.text_role)).setText(
                getString(R.string.staff_space_title, getString(account.role.getLabelRes())));
        ((TextView) view.findViewById(R.id.text_role_intro)).setText(account.role.introRes);

        BottomNavigationView tabs = requireActivity().findViewById(R.id.bottom_navigation);
        Menu menu = tabs.getMenu();
        ViewGroup cards = view.findViewById(R.id.staff_cards);
        for (int i = 0; i < menu.size(); i++) {
            if (menu.getItem(i).getItemId() != R.id.staff_home) {
                MenuItem item = menu.getItem(i);
                addCard(cards, item.getIcon().getConstantState().newDrawable(getResources(),
                                requireContext().getTheme()).mutate(),
                        item.getTitle(), item.getContentDescription(),
                        activity -> activity.selectTab(item.getItemId()));
            }
        }
        if (account.role == StaffRole.DATA_STEWARD) {
            // B7 : la barre du bas a déjà ses 5 onglets, l'écran s'ouvre donc par une carte.
            addCard(cards, AppCompatResources.getDrawable(requireContext(), R.drawable.ic_chart),
                    getString(R.string.statistics_title), getString(R.string.statistics_description),
                    activity -> activity.openScreen(new StatisticsFragment()));
        }
    }

    private void addCard(ViewGroup cards, Drawable icon, CharSequence title, CharSequence description,
                         Consumer<StaffActivity> onTap) {
        View card = LayoutInflater.from(cards.getContext())
                .inflate(R.layout.item_destination, cards, false);
        ((ImageView) card.findViewById(R.id.image_icon)).setImageDrawable(icon);
        ((TextView) card.findViewById(R.id.text_title)).setText(title);
        ((TextView) card.findViewById(R.id.text_description)).setText(description);
        card.setOnClickListener(v -> onTap.accept((StaffActivity) requireActivity()));
        cards.addView(card);
    }
}
