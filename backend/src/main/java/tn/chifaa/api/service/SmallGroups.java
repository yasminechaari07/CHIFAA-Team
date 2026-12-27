package tn.chifaa.api.service;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import tn.chifaa.api.repository.GroupCount;

/** B7 : règle « aucun chiffre pour un groupe de moins de 5 personnes ». */
public final class SmallGroups {

    public static final int MIN = 5;

    private SmallGroups() {
        // Classe utilitaire : pas d'instance.
    }

    /**
     * Groupes qui se partagent toutes les utilisatrices (ex. tranches d'âge) : leur somme fait le total.
     * Si les groupes masqués ne font que 1 à 4 personnes, « total - groupes visibles » donnerait
     * ce chiffre : le plus petit groupe visible est alors masqué aussi.
     */
    public static Map<String, Long> ofPartition(long total, List<GroupCount> groups) {
        Map<String, Long> visible = new TreeMap<>();
        for (GroupCount group : groups) {
            if (total >= MIN && group.people() >= MIN) {
                visible.put(group.code(), group.people());
            }
        }
        long hidden = total - visible.values().stream().mapToLong(Long::longValue).sum();
        if (isSmall(hidden)) {
            visible.entrySet().stream().min(Map.Entry.comparingByValue())
                    .ifPresent(smallest -> visible.remove(smallest.getKey()));
        }
        return visible;
    }

    /**
     * Groupes indépendants (ex. accords donnés) : une personne peut être dans plusieurs.
     * Masqué aussi si 1 à 4 personnes seulement n'en font PAS partie : elles seraient isolées.
     */
    public static Map<String, Long> ofIndependent(long total, List<GroupCount> groups) {
        Map<String, Long> visible = new TreeMap<>();
        for (GroupCount group : groups) {
            if (group.people() >= MIN && !isSmall(total - group.people())) {
                visible.put(group.code(), group.people());
            }
        }
        return visible;
    }

    private static boolean isSmall(long people) {
        return people > 0 && people < MIN;
    }
}
