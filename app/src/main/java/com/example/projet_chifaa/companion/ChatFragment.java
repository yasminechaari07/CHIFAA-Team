package com.example.projet_chifaa.companion;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.widget.NestedScrollView;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.api.ApiErrors;
import com.example.projet_chifaa.api.ChifaaApi;
import com.example.projet_chifaa.navigation.Destination;
import com.example.projet_chifaa.navigation.DetailActivity;
import com.example.projet_chifaa.navigation.ScreenInsets;
import com.example.projet_chifaa.session.DemoAccount;
import com.example.projet_chifaa.session.DemoSession;
import com.google.android.material.snackbar.Snackbar;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.List;

/**
 * Compagnon (M5). Toutes les réponses viennent du serveur, qui vérifie d'abord la détresse.
 * Dans l'onglet : la conversation en cours. Avec un identifiant : une conversation de l'historique.
 */
public class ChatFragment extends Fragment {

    private ChatViewModel viewModel;
    private DemoAccount account;
    private Snackbar errorBar;

    public ChatFragment() {
        super(R.layout.fragment_chat);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        account = DemoSession.getAccount();
        if (account == null) {
            return; // L'activité est en train de revenir à l'écran de bienvenue.
        }
        viewModel = new ViewModelProvider(requireActivity()).get(ChatViewModel.class);
        String openedId = getArguments() == null ? null
                : getArguments().getString(DetailActivity.ARG_ITEM_ID);
        if (openedId != null) {
            viewModel.sessionId = openedId;
            view.findViewById(R.id.chat_actions).setVisibility(View.GONE);
        } else {
            // Dans l'onglet, rien d'autre ne laisse de place au clavier.
            ScreenInsets.applyKeyboard(view);
        }
        view.findViewById(R.id.button_new_chat).setOnClickListener(v -> startNewChat());
        view.findViewById(R.id.button_chat_history).setOnClickListener(v ->
                DetailActivity.open(requireActivity(), Destination.CHAT_HISTORY));
        view.findViewById(R.id.button_send).setOnClickListener(v -> send());
        load();
    }

    @Override
    public void onDestroyView() {
        hideError();
        super.onDestroyView();
    }

    private void startNewChat() {
        ViewGroup list = requireView().findViewById(R.id.list_messages);
        if (viewModel.sessionId != null && list.getChildCount() == 0) {
            return; // La conversation affichée est déjà vide.
        }
        list.removeAllViews();
        viewModel.sessionId = null;
        load();
    }

    /** Ouvre une conversation, ou relit celle qui est déjà ouverte. */
    private void load() {
        setBusy(true);
        if (viewModel.sessionId == null) {
            ChifaaApi.openChat(account.getAccessToken(), (json, error) -> {
                if (error == null) {
                    try {
                        JSONObject session = new JSONObject(json);
                        viewModel.sessionId = session.getString("sessionId");
                        viewModel.privacyNotice = session.getString("privacyNotice");
                    } catch (JSONException exception) { throw new IllegalStateException(exception); }
                }
                if (getView() == null) return;
                if (error != null) {
                    showError(error, this::load);
                    return;
                }
                showNotice();
                setBusy(false);
            });
            return;
        }
        showNotice();
        ChifaaApi.loadMessages(account.getAccessToken(), viewModel.sessionId, (json, error) -> {
            if (getView() == null) return;
            if (error != null) {
                showError(error, this::load);
                return;
            }
            ((ViewGroup) requireView().findViewById(R.id.list_messages)).removeAllViews();
            show(json);
            setBusy(false);
        });
    }

    private void send() {
        EditText input = requireView().findViewById(R.id.input_message);
        String text = input.getText().toString().trim();
        if (text.isEmpty()) {
            return;
        }
        hideError();
        setBusy(true);
        ChifaaApi.sendMessage(account.getAccessToken(), viewModel.sessionId, text, (json, error) -> {
            if (getView() == null) return;
            setBusy(false);
            if (error != null) {
                // Le texte reste dans le champ : il suffit de renvoyer.
                errorBar = Snackbar.make(requireView().findViewById(R.id.chat_messages_area),
                        ApiErrors.messageOf(error), Snackbar.LENGTH_LONG);
                errorBar.show();
                return;
            }
            input.setText("");
            show(json);
        });
    }

    /** Ajoute les messages, puis montre le dernier message écrit et le début de sa réponse. */
    private void show(String json) {
        List<ChatMessage> messages;
        try {
            messages = ChatMessage.listFromJson(json);
        } catch (JSONException exception) { throw new IllegalStateException(exception); }
        ViewGroup list = requireView().findViewById(R.id.list_messages);
        View lastQuestion = null;
        for (ChatMessage message : messages) {
            View item = message.fromUser ? addQuestion(list, message) : addAnswer(list, message);
            if (message.fromUser) {
                lastQuestion = item;
            }
        }
        if (lastQuestion != null) {
            View target = lastQuestion;
            NestedScrollView scroll = requireView().findViewById(R.id.scroll_chat);
            scroll.post(() -> scroll.smoothScrollTo(0, list.getTop() + target.getTop()));
        }
    }

    private View addQuestion(ViewGroup list, ChatMessage message) {
        View item = LayoutInflater.from(list.getContext())
                .inflate(R.layout.item_chat_question, list, false);
        ((TextView) item.findViewById(R.id.text_message)).setText(message.text);
        list.addView(item);
        return item;
    }

    private View addAnswer(ViewGroup list, ChatMessage message) {
        View item = LayoutInflater.from(list.getContext())
                .inflate(R.layout.item_chat_answer, list, false);
        ((TextView) item.findViewById(R.id.text_message)).setText(message.text);

        View openSheet = item.findViewById(R.id.button_open_sheet);
        openSheet.setVisibility(message.sheetId == null ? View.GONE : View.VISIBLE);
        openSheet.setOnClickListener(v ->
                DetailActivity.open(requireActivity(), Destination.SHEET, message.sheetId));

        View openDirectory = item.findViewById(R.id.button_open_directory);
        openDirectory.setVisibility(message.directorySuggested ? View.VISIBLE : View.GONE);
        openDirectory.setOnClickListener(v ->
                DetailActivity.open(requireActivity(), Destination.DIRECTORY));

        RatingBar ratingBar = item.findViewById(R.id.rating_answer);
        ratingBar.setRating(message.rating);
        ratingBar.setTag(message.rating);
        ratingBar.setOnRatingBarChangeListener((bar, value, fromUser) -> {
            if (fromUser) {
                rate(bar, message.id, Math.max(1, Math.round(value)));
            }
        });
        list.addView(item);
        return item;
    }

    /** L'étiquette de la barre garde la dernière note enregistrée, à remettre en cas d'échec. */
    private void rate(RatingBar bar, String messageId, int rating) {
        bar.setRating(rating);
        ChifaaApi.rateAnswer(account.getAccessToken(), viewModel.sessionId, messageId, rating,
                (json, error) -> {
                    if (error == null) {
                        bar.setTag(rating);
                    } else {
                        bar.setRating((int) bar.getTag());
                    }
                    if (getView() == null) return;
                    Snackbar.make(requireView().findViewById(R.id.chat_messages_area),
                            error == null ? R.string.chat_rating_saved : ApiErrors.messageOf(error),
                            Snackbar.LENGTH_SHORT).show();
                });
    }

    private void showNotice() {
        TextView notice = requireView().findViewById(R.id.text_privacy_notice);
        notice.setText(viewModel.privacyNotice);
        notice.setVisibility(viewModel.privacyNotice == null ? View.GONE : View.VISIBLE);
    }

    private void setBusy(boolean busy) {
        View view = requireView();
        view.findViewById(R.id.progress_chat).setVisibility(busy ? View.VISIBLE : View.GONE);
        view.findViewById(R.id.button_send).setEnabled(!busy);
        view.findViewById(R.id.button_new_chat).setEnabled(!busy);
    }

    /** Sans conversation ouverte, rien ne peut être envoyé : il faut réessayer. */
    private void showError(String error, Runnable retry) {
        requireView().findViewById(R.id.progress_chat).setVisibility(View.GONE);
        errorBar = Snackbar.make(requireView().findViewById(R.id.chat_messages_area),
                        ApiErrors.messageOf(error), Snackbar.LENGTH_INDEFINITE)
                .setAction(R.string.action_retry, v -> retry.run());
        errorBar.show();
    }

    private void hideError() {
        if (errorBar != null) {
            errorBar.dismiss();
        }
    }
}
