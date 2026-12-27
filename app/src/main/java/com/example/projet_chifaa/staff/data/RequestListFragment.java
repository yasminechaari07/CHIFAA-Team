package com.example.projet_chifaa.staff.data;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.staff.StaffCard;
import com.example.projet_chifaa.staff.StaffListFragment;
import com.example.projet_chifaa.staff.label.Labels;
import com.example.projet_chifaa.staff.label.RequestType;
import com.example.projet_chifaa.ui.Choice;

import org.json.JSONException;
import org.json.JSONObject;

/** B5 : demandes des utilisatrices sur leurs données, les ouvertes en premier. */
public class RequestListFragment extends StaffListFragment {

    private enum State implements Choice {
        OPEN(R.string.request_state_open),
        IN_PROGRESS(R.string.request_in_progress),
        CLOSED(R.string.request_state_closed);

        @StringRes
        private final int labelRes;

        State(@StringRes int labelRes) {
            this.labelRes = labelRes;
        }

        @Override
        public int getLabelRes() {
            return labelRes;
        }

        static State of(JSONObject request) {
            switch (request.optString("status")) {
                case "CLOSED": return CLOSED;
                case "IN_PROGRESS": return IN_PROGRESS;
                default: return OPEN; // PENDING
            }
        }
    }

    public RequestListFragment() {
        super(R.string.staff_tab_requests);
    }

    @Override
    protected String path() {
        return "/data/requests";
    }

    @Override
    protected Choice[] filters() {
        return State.values();
    }

    @Override
    protected boolean matches(JSONObject item, Choice filter) {
        return State.of(item) == filter;
    }

    @Override
    protected void bind(JSONObject item, StaffCard card) throws JSONException {
        String id = item.getString("requestId");
        State state = State.of(item);
        String info = getString(R.string.request_card, id,
                Labels.orNotSpecified(requireContext(), Labels.text(item, "userPid")),
                Labels.dateTime(requireContext(), item.getString("receivedAt")));
        String handledBy = Labels.text(item, "handledBy");
        card.title(Labels.of(requireContext(), RequestType.values(), item.getString("type")))
                .info(handledBy == null ? info
                        : info + "\n" + getString(R.string.request_handled_by, handledBy))
                .status(state == State.OPEN ? null : state == State.IN_PROGRESS
                        ? getString(R.string.request_in_progress)
                        : getString(R.string.request_closed_on,
                                Labels.dateTime(requireContext(), item.getString("closedAt"))))
                .alert(state == State.OPEN ? getString(R.string.request_open) : null)
                .onTap(() -> staffActivity().openScreen(RequestFragment.open(id)));
    }
}
