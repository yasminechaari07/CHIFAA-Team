package com.example.projet_chifaa.staff.label;

import androidx.annotation.StringRes;

import com.example.projet_chifaa.R;
import com.example.projet_chifaa.ui.ApiChoice;

/** Action du journal (access_log.action). */
public enum AccessAction implements ApiChoice {
    READ(R.string.access_read, "Read"),
    EXPORT(R.string.access_export, "Export"),
    EDIT(R.string.access_edit, "Edit"),
    DELETE(R.string.access_delete, "Delete");

    @StringRes
    private final int labelRes;
    private final String apiCode;

    AccessAction(@StringRes int labelRes, String apiCode) {
        this.labelRes = labelRes;
        this.apiCode = apiCode;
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
