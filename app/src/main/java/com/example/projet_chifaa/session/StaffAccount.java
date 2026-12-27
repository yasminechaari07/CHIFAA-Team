package com.example.projet_chifaa.session;

import com.example.projet_chifaa.staff.StaffRole;

/** Membre de l'équipe connecté. Le mot de passe n'est jamais gardé, seulement le jeton. */
public class StaffAccount {

    /** Code du membre, ex. « CR-01 ». */
    public final String staffId;
    public final StaffRole role;
    public final String accessToken;

    public StaffAccount(String staffId, StaffRole role, String accessToken) {
        this.staffId = staffId;
        this.role = role;
        this.accessToken = accessToken;
    }
}
