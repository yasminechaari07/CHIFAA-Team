package com.example.projet_chifaa.staff.safety;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.session.StaffAccount;
import com.example.projet_chifaa.session.StaffSession;

import org.json.JSONObject;

import java.util.List;
import java.util.stream.Collectors;

/** B3 : événements attribués à la personne connectée. */
public class MyEventsFragment extends EventListFragment {

    public MyEventsFragment() {
        super(R.string.staff_my_events_title);
    }

    @Override
    protected List<JSONObject> arrange(List<JSONObject> items) {
        StaffAccount account = StaffSession.getAccount();
        return super.arrange(items).stream()
                .filter(item -> account != null && account.staffId.equals(item.optString("reviewerId")))
                .collect(Collectors.toList());
    }
}
