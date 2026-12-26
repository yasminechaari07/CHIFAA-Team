package tn.chifaa.api.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.sql.Statement;

import org.junit.jupiter.api.Test;

/** Services TEST de l'annuaire, dans data.sql. */
class FictionalServicesTest extends FictionalDataTestBase {

    private int count(String condition) throws Exception {
        return Integer.parseInt(query("select count(*) from organisations where " + condition));
    }

    @Test
    void everyServiceIsClearlyMarkedAsTest() throws Exception {
        assertEquals(12, count("1 = 1"));
        assertEquals(0, count("org_name not like 'TEST - %' or address not like 'TEST - %'"));
        assertEquals(0, count("verification_method is not null"));
    }

    @Test
    void noPhoneNumberCanBeReal() throws Exception {
        assertEquals(0, count("contact_phone <> '00000000'"));
        assertEquals(1, count("contact_phone is null"));
    }

    @Test
    void everyServiceTypeIsPresent() throws Exception {
        assertEquals("9", query("select count(distinct service_type) from organisations"));
        assertEquals(3, count("service_type = 'psychologique'"));
        assertEquals(3, count("governorate = 'TN-11'"));
        assertEquals(1, count("service_type = 'psychologique' and governorate = 'TN-11'"));
    }

    @Test
    void restartingTheServerDoesNotDuplicateOrOverwrite() throws Exception {
        String languages = query("select count(*) from organisation_languages");
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("update organisations set org_name = 'TEST - modifié' where org_id = 'ORG-901'");
        }
        run("data.sql");
        assertEquals(12, count("1 = 1"));
        assertEquals("TEST - modifié", query("select org_name from organisations where org_id = 'ORG-901'"));
        assertEquals(languages, query("select count(*) from organisation_languages"));
    }
}
