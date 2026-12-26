package com.example.projet_chifaa.companion;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ApiErrors;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.navigation.Destination;
import com.example.projet_chifaa.navigation.DetailActivity;
import com.example.projet_chifaa.session.DemoAccount;
import com.example.projet_chifaa.session.DemoSession;
import com.example.projet_chifaa.ui.Dates;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.Instant;

/** Conversations de l'utilisatrice, de la plus récente à la plus ancienne. */
public class ChatHistoryFragment extends Fragment {

    public ChatHistoryFragment() {
        super(R.layout.fragment_chat_history);
    }

    @Override
    public void onStart() {
        super.onStart();
        DemoAccount account = DemoSession.getAccount();
        if (account != null) {
            load(account);
        }
    }

    private void load(DemoAccount account) {
        View progress = requireView().findViewById(R.id.progress_chat_history);
        progress.setVisibility(View.VISIBLE);
        ChifaaApi.loadChats(account.getAccessToken(), (json, error) -> {
            if (getView() == null) return;
            progress.setVisibility(View.GONE);
            if (error != null) {
                Snackbar.make(requireView(), ApiErrors.messageOf(error),
                                Snackbar.LENGTH_INDEFINITE)
                        .setAction(R.string.action_retry, v -> load(account)).show();
                return;
            }
            try {
                show(new JSONArray(json));
            } catch (JSONException exception) { throw new IllegalStateException(exception); }
        });
    }

    private void show(JSONArray sessions) throws JSONException {
        requireView().findViewById(R.id.text_chat_history_empty)
                .setVisibility(sessions.length() == 0 ? View.VISIBLE : View.GONE);
        ViewGroup list = requireView().findViewById(R.id.list_chats);
        list.removeAllViews();
        for (int i = 0; i < sessions.length(); i++) {
            JSONObject session = sessions.getJSONObject(i);
            String id = session.getString("sessionId");
            View item = LayoutInflater.from(list.getContext())
                    .inflate(R.layout.item_chat_session, list, false);
            ((TextView) item.findViewById(R.id.text_chat_date)).setText(
                    Dates.withTime(requireContext(), Instant.parse(session.getString("startedAt"))));
            ((TextView) item.findViewById(R.id.text_chat_first_message)).setText(
                    session.getString("firstMessage"));
            item.setOnClickListener(v ->
                    DetailActivity.open(requireActivity(), Destination.CHAT, id));
            list.addView(item);
        }
    }
}
