package com.example.projet_chifaa.profile;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Les 24 gouvernorats, dans l'ordre des codes ISO 3166-2:TN. */
public enum Governorate implements ApiChoice {
    TUNIS(R.string.governorate_tunis, "TN-11"),
    ARIANA(R.string.governorate_ariana, "TN-12"),
    BEN_AROUS(R.string.governorate_ben_arous, "TN-13"),
    MANOUBA(R.string.governorate_manouba, "TN-14"),
    NABEUL(R.string.governorate_nabeul, "TN-21"),
    ZAGHOUAN(R.string.governorate_zaghouan, "TN-22"),
    BIZERTE(R.string.governorate_bizerte, "TN-23"),
    BEJA(R.string.governorate_beja, "TN-31"),
    JENDOUBA(R.string.governorate_jendouba, "TN-32"),
    KEF(R.string.governorate_kef, "TN-33"),
    SILIANA(R.string.governorate_siliana, "TN-34"),
    KAIROUAN(R.string.governorate_kairouan, "TN-41"),
    KASSERINE(R.string.governorate_kasserine, "TN-42"),
    SIDI_BOUZID(R.string.governorate_sidi_bouzid, "TN-43"),
    SOUSSE(R.string.governorate_sousse, "TN-51"),
    MONASTIR(R.string.governorate_monastir, "TN-52"),
    MAHDIA(R.string.governorate_mahdia, "TN-53"),
    SFAX(R.string.governorate_sfax, "TN-61"),
    GAFSA(R.string.governorate_gafsa, "TN-71"),
    TOZEUR(R.string.governorate_tozeur, "TN-72"),
    KEBILI(R.string.governorate_kebili, "TN-73"),
    GABES(R.string.governorate_gabes, "TN-81"),
    MEDENINE(R.string.governorate_medenine, "TN-82"),
    TATAOUINE(R.string.governorate_tataouine, "TN-83");

    @StringRes
    private final int labelRes;

    /** Code ISO 3166-2:TN enregistré dans la base (colonne users.governorate). */
    public final String apiCode;

    Governorate(@StringRes int labelRes, String apiCode) {
        this.apiCode = apiCode;
        this.labelRes = labelRes;
    }

    @Override
    public int getLabelRes() {
        return labelRes;
    }

    @Override
    public String getApiCode() {
        return apiCode;
    }
}
