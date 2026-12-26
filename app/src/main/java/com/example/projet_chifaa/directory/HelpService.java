package com.example.projet_chifaa.directory;

import androidx.annotation.Nullable;

import com.example.projet_chifaa.library.SheetLanguage;
import com.example.projet_chifaa.profile.Governorate;
import com.example.projet_chifaa.ui.ApiChoice;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Service de l'annuaire. Un champ null n'est pas renseigné. */
class HelpService {
    final String id;
    final String name;
    @Nullable
    final ServiceType type;
    @Nullable
    final Governorate governorate;
    @Nullable
    final String address;
    @Nullable
    final String phone;
    final List<SheetLanguage> languages = new ArrayList<>();
    @Nullable
    final ServiceCost cost;
    @Nullable
    final LocalDate verifiedDate;

    private HelpService(JSONObject json) throws JSONException {
        id = json.getString("orgId");
        name = json.getString("name");
        type = ApiChoice.find(ServiceType.values(), text(json, "serviceType"));
        governorate = ApiChoice.find(Governorate.values(), text(json, "governorate"));
        address = text(json, "address");
        phone = text(json, "phone");
        JSONArray codes = json.getJSONArray("languages");
        for (int i = 0; i < codes.length(); i++) {
            SheetLanguage language = ApiChoice.find(SheetLanguage.values(), codes.getString(i));
            if (language != null) {
                languages.add(language);
            }
        }
        cost = ApiChoice.find(ServiceCost.values(), text(json, "cost"));
        String date = text(json, "verifiedDate");
        verifiedDate = date == null ? null : LocalDate.parse(date);
    }

    static HelpService fromJson(String json) throws JSONException {
        return new HelpService(new JSONObject(json));
    }

    static List<HelpService> listFromJson(String json) throws JSONException {
        JSONArray array = new JSONArray(json);
        List<HelpService> services = new ArrayList<>();
        for (int i = 0; i < array.length(); i++) {
            services.add(new HelpService(array.getJSONObject(i)));
        }
        return services;
    }

    /** null si le champ est absent ou vide. */
    @Nullable
    private static String text(JSONObject json, String key) {
        String value = json.isNull(key) ? "" : json.optString(key).trim();
        return value.isEmpty() ? null : value;
    }
}
