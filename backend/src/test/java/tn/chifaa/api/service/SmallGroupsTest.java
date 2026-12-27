package tn.chifaa.api.service;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;

import tn.chifaa.api.repository.GroupCount;

/** B7 : aucun chiffre pour un groupe de moins de 5 personnes, ni moyen de le déduire. */
class SmallGroupsTest {

    private static GroupCount group(String code, long people) {
        return new GroupCount(code, people);
    }

    @Test
    void onlyGroupsOfFiveOrMoreAreShown() {
        assertEquals(Map.of("A", 10L, "B", 5L), SmallGroups.ofPartition(21,
                List.of(group("A", 10), group("B", 5), group("C", 4), group("D", 2))));
    }

    @Test
    void aSingleSmallGroupCannotBeFoundBySubtraction() {
        // Avec A et B affichés, 18 - 10 - 6 donnerait les 2 personnes de C.
        assertEquals(Map.of("A", 10L), SmallGroups.ofPartition(18,
                List.of(group("A", 10), group("B", 6), group("C", 2))));
    }

    @Test
    void everythingIsHiddenBelowFivePeople() {
        assertEquals(Map.of(), SmallGroups.ofPartition(4, List.of(group("A", 4))));
        assertEquals(Map.of(), SmallGroups.ofIndependent(4, List.of(group("A", 4))));
    }

    @Test
    void peopleOutsideAGroupAreProtectedToo() {
        // 17 accords sur 20 : on saurait que 3 personnes ont refusé.
        assertEquals(Map.of("A", 20L, "B", 15L), SmallGroups.ofIndependent(20,
                List.of(group("A", 20), group("B", 15), group("C", 17), group("D", 4))));
    }
}
