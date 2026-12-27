package com.example.projet_chifaa.game;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ApiErrors;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.library.SheetTopic;
import com.example.projet_chifaa.session.DemoAccount;
import com.example.projet_chifaa.session.DemoSession;
import com.example.projet_chifaa.ui.ApiChoice;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Modules du jeu choisis par l'équipe contenu. Les quiz eux-mêmes restent à développer. */
public class GameFragment extends Fragment {

    public GameFragment() {
        super(R.layout.fragment_game);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        load();
    }

    private void load() {
        DemoAccount account = DemoSession.getAccount();
        if (getView() == null || account == null) {
            return; // L'activité est en train de revenir à l'écran de bienvenue.
        }
        View progress = requireView().findViewById(R.id.progress_game);
        progress.setVisibility(View.VISIBLE);
        ChifaaApi.loadGameModules(account.getAccessToken(), (json, error) -> {
            if (getView() == null) {
                return;
            }
            progress.setVisibility(View.INVISIBLE);
            if (error != null) {
                Snackbar.make(requireView(), ApiErrors.messageOf(error), Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.action_retry, v -> load()).show();
                return;
            }
            try {
                show(new JSONArray(json));
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
        });
    }

    private void show(JSONArray modules) throws JSONException {
        ViewGroup list = requireView().findViewById(R.id.list_modules);
        list.removeAllViews();
        for (int i = 0; i < modules.length(); i++) {
            JSONObject module = modules.getJSONObject(i);
            View card = LayoutInflater.from(list.getContext()).inflate(R.layout.item_service, list, false);
            card.setClickable(false);
            card.setFocusable(false);
            ((TextView) card.findViewById(R.id.text_service_name)).setText(module.getString("title"));
            SheetTopic topic = ApiChoice.find(SheetTopic.values(), module.getString("topic"));
            ((TextView) card.findViewById(R.id.text_service_info)).setText(
                    topic == null ? "" : getString(topic.getLabelRes()));
            list.addView(card);
        }
        requireView().findViewById(R.id.text_game_empty)
                .setVisibility(modules.length() == 0 ? View.VISIBLE : View.GONE);
    }
}
