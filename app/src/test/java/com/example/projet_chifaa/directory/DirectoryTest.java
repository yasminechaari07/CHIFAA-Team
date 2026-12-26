package com.example.projet_chifaa.directory;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.projet_chifaa.library.SheetLanguage;
import com.example.projet_chifaa.profile.Governorate;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.File;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.stream.Collectors;

/** Annuaire sans réseau : copie du téléphone et filtres. Services fictifs. */
public class DirectoryTest {

    private static final String SERVICES = "["
            + service("ORG-901", "oncologie", "TN-11", "\"00000000\"", "[\"Darija\",\"French\"]") + ","
            + service("ORG-902", "fertilité", "TN-11", "null", "[]") + ","
            + service("ORG-903", "fertilité", "TN-61", "\" \"", "[]") + "]";

    @Rule
    public final TemporaryFolder phone = new TemporaryFolder();
    private final DirectoryViewModel viewModel = new DirectoryViewModel();
    private DirectoryCopy copy;

    @Before
    public void setUp() {
        copy = new DirectoryCopy(new File(phone.getRoot(), "directory.json"));
    }

    private static String service(String id, String type, String governorate, String phone,
                                  String languages) {
        return "{\"orgId\":\"" + id + "\",\"name\":\"TEST - " + id + "\",\"serviceType\":\"" + type
                + "\",\"governorate\":\"" + governorate + "\",\"address\":null,\"phone\":" + phone
                + ",\"languages\":" + languages
                + ",\"cost\":\"Free\",\"verifiedDate\":\"2026-01-15\"}";
    }

    private String filtered() {
        return viewModel.filterOffline(copy.read()).stream().map(service -> service.id)
                .collect(Collectors.joining(" "));
    }

    @Test
    public void copyKeepsEveryDetail() {
        assertNull(copy.read()); // Jamais ouvert : ce n'est pas un annuaire vide.
        copy.save(SERVICES);
        HelpService service = copy.find("ORG-901");
        assertEquals("TEST - ORG-901", service.name);
        assertEquals("00000000", service.phone);
        assertEquals(Arrays.asList(SheetLanguage.DARIJA, SheetLanguage.FRENCH), service.languages);
        assertEquals(ServiceCost.FREE, service.cost);
        assertEquals(LocalDate.of(2026, 1, 15), service.verifiedDate);
        assertNull(service.address);
        assertNull(copy.find("ORG-999"));
    }

    @Test
    public void missingOrBlankPhoneMeansNoCallButton() {
        copy.save(SERVICES);
        assertNull(copy.find("ORG-902").phone);
        assertNull(copy.find("ORG-903").phone);
        assertTrue(copy.find("ORG-902").languages.isEmpty());
    }

    @Test
    public void bothFiltersWorkOffline() {
        copy.save(SERVICES);
        assertEquals("ORG-901 ORG-902 ORG-903", filtered());
        viewModel.governorate = Governorate.TUNIS;
        assertEquals("ORG-901 ORG-902", filtered());
        viewModel.type = ServiceType.FERTILITY;
        assertEquals("ORG-902", filtered());
        viewModel.governorate = null;
        assertEquals("ORG-902 ORG-903", filtered());
        viewModel.type = ServiceType.TRANSPORT;
        assertEquals("", filtered());
    }

    @Test
    public void newCopyReplacesTheOldOne() {
        copy.save(SERVICES);
        copy.save("[]");
        assertTrue(copy.read().isEmpty());
    }
}
