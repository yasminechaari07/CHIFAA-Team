package tn.chifaa.api.service;

import java.util.List;

import tn.chifaa.api.service.dto.NewStaffDTO;
import tn.chifaa.api.service.dto.StaffMemberDTO;
import tn.chifaa.api.service.dto.StaffUpdateDTO;

/** Espace admin : créer, modifier, désactiver et réactiver les comptes de l'équipe. */
public interface StaffAdminService {

    List<StaffMemberDTO> findAll();

    /** Erreurs : 400 mot de passe ou rôle non valable, 409 identifiant déjà utilisé. */
    StaffMemberDTO create(NewStaffDTO account);

    /**
     * Change l'identifiant, le rôle et, s'il est donné, le mot de passe. Le code ne change jamais :
     * le journal d'accès s'en sert. 409 si l'admin change son propre rôle ou si l'identifiant est pris.
     */
    StaffMemberDTO update(String adminId, String staffId, StaffUpdateDTO update);

    /**
     * Le compte n'est pas effacé : le journal d'accès garde ainsi le nom de ses auteurs.
     * 409 si l'admin vise son propre compte : il reste donc toujours un admin actif.
     */
    StaffMemberDTO deactivate(String adminId, String staffId);

    /** Rend l'accès au compte, avec le même rôle et le même mot de passe. */
    StaffMemberDTO reactivate(String staffId);
}
