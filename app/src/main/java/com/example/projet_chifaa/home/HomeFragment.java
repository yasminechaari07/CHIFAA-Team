package com.example.projet_chifaa.home;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.navigation.Destination;
import com.example.projet_chifaa.session.DemoAccount;
import com.example.projet_chifaa.session.DemoSession;
import com.google.android.material.snackbar.Snackbar;

import java.time.LocalDate;

/** Accueil : bienvenue, message du jour, témoignages et soutien. Les modules sont dans le menu latéral. */
public class HomeFragment extends Fragment {

    public HomeFragment() {
        super(R.layout.fragment_home);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        DemoAccount account = DemoSession.getAccount();
        if (account == null) {
            return; // L'activité est en train de revenir à l'écran de bienvenue.
        }

        setText(view, R.id.text_greeting, account.nickname.isEmpty()
                ? getString(R.string.home_greeting)
                : getString(R.string.home_greeting_name, account.nickname));
        setText(view, R.id.text_daily_message, DailyMessage.of(LocalDate.now(),
                getResources().getStringArray(R.array.daily_messages)));

        showStories(view.findViewById(R.id.list_stories));
        showSelfCare(view.findViewById(R.id.list_self_care));

        openOnTap(view, R.id.button_find_support, Destination.DIRECTORY);
        openOnTap(view, R.id.button_talk_companion, Destination.COMPANION);
        openOnTap(view, R.id.button_read_sheets, Destination.LIBRARY);
    }

    private void showStories(ViewGroup list) {
        for (Story story : Story.values()) {
            View card = LayoutInflater.from(list.getContext())
                    .inflate(R.layout.item_story, list, false);
            String title = getString(story.titleRes);
            ((ImageView) card.findViewById(R.id.image_story)).setImageResource(story.imageRes);
            setText(card, R.id.text_story_category, getString(story.categoryRes));
            setText(card, R.id.text_story_title, title);
            setText(card, R.id.text_story_summary, getString(story.summaryRes));
            setText(card, R.id.text_story_source,
                    getString(R.string.story_source, getString(story.sourceRes)));
            View button = card.findViewById(R.id.button_read_story);
            button.setContentDescription(getString(R.string.action_read_story_description, title));
            button.setOnClickListener(v -> openInBrowser(story));
            list.addView(card);
        }
    }

    private void showSelfCare(ViewGroup list) {
        for (SelfCareTip tip : SelfCareTip.values()) {
            View row = LayoutInflater.from(list.getContext())
                    .inflate(R.layout.item_self_care, list, false);
            ((ImageView) row.findViewById(R.id.image_icon)).setImageResource(tip.iconRes);
            setText(row, R.id.text_title, getString(tip.titleRes));
            setText(row, R.id.text_description, getString(tip.textRes));
            list.addView(row);
        }
    }

    private void openOnTap(View view, @IdRes int buttonId, Destination destination) {
        view.findViewById(buttonId).setOnClickListener(v -> open(destination));
    }

    private void open(Destination destination) {
        ((HomeActivity) requireActivity()).openModule(destination);
    }

    /** Le témoignage est lu sur le site de l'organisme : rien n'est copié dans l'application. */
    private void openInBrowser(Story story) {
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(story.url)));
        } catch (ActivityNotFoundException exception) {
            Snackbar.make(requireView(), R.string.error_no_browser, Snackbar.LENGTH_LONG).show();
        }
    }

    private static void setText(View parent, @IdRes int id, String text) {
        ((TextView) parent.findViewById(id)).setText(text);
    }
}
