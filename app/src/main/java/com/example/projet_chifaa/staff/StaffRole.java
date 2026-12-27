package com.example.projet_chifaa.staff;

import android.content.Context;
import android.content.Intent;

import androidx.annotation.DrawableRes;
import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.staff.admin.AdminActivity;
import com.example.projet_chifaa.staff.clinical.ClinicalReviewerActivity;
import com.example.projet_chifaa.staff.content.ContentTeamActivity;
import com.example.projet_chifaa.staff.data.DataStewardActivity;
import com.example.projet_chifaa.staff.safety.SafetyReviewerActivity;
import com.example.projet_chifaa.ui.ApiChoice;

/** Les rôles de l'équipe, chacun avec son activité. */
public enum StaffRole implements ApiChoice {
    DATA_STEWARD(R.string.role_data_steward, "Data steward",
            R.string.role_data_steward_intro, R.drawable.ic_lock, DataStewardActivity.class),
    CLINICAL_REVIEWER(R.string.role_clinical_reviewer, "Clinical reviewer",
            R.string.role_clinical_reviewer_intro, R.drawable.ic_heart, ClinicalReviewerActivity.class),
    SAFETY_REVIEWER(R.string.role_safety_reviewer, "Safety reviewer",
            R.string.role_safety_reviewer_intro, R.drawable.ic_staff, SafetyReviewerActivity.class),
    CONTENT_TEAM(R.string.role_content_team, "Content team",
            R.string.role_content_team_intro, R.drawable.ic_library, ContentTeamActivity.class),
    ADMIN(R.string.role_admin, "Admin",
            R.string.role_admin_intro, R.drawable.ic_person, AdminActivity.class);

    @StringRes
    private final int labelRes;
    /** Valeur envoyée par le serveur à la connexion. */
    private final String apiCode;
    @StringRes
    public final int introRes;
    @DrawableRes
    public final int iconRes;
    private final Class<? extends StaffActivity> activity;

    StaffRole(@StringRes int labelRes, String apiCode, @StringRes int introRes,
              @DrawableRes int iconRes, Class<? extends StaffActivity> activity) {
        this.labelRes = labelRes;
        this.apiCode = apiCode;
        this.introRes = introRes;
        this.iconRes = iconRes;
        this.activity = activity;
    }

    @Override
    public int getLabelRes() {
        return labelRes;
    }

    @Override
    public String getApiCode() {
        return apiCode;
    }

    /** Ouvre l'espace de ce rôle et oublie les écrans précédents. */
    public void open(Context context) {
        context.startActivity(new Intent(context, activity)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }
}
