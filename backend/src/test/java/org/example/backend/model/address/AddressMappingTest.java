package org.example.backend.model.address;

import jakarta.persistence.PersistenceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.test.context.ActiveProfiles;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/**
 * Tester adresse-modellen: COUNTRY -> POSTAL_CODE (sammensat PK) -> ADDRESS (sammensat FK).
 *
 * Kører mod en H2 in-memory database, som @DataJpaTest selv starter. Hver test kører i en
 * transaktion, der rulles tilbage bagefter, så testene ikke påvirker hinanden.
 *
 * Profilen "ci" er sat, så den lokale "dev"-profil (MySQL-dialekt og DEV_DATABASE_URL)
 * ikke bliver brugt, når testen køres fra IntelliJ.
 */
@DataJpaTest
@ActiveProfiles("ci")
class AddressMappingTest {

    @Autowired
    private TestEntityManager em;

    @Autowired
    private DataSource dataSource;

    @BeforeEach
    void seed() {
        Country dk = em.persist(new Country("DK", "Danmark"));
        Country ch = em.persist(new Country("CH", "Schweiz"));
        em.persist(new Country("SE", "Sverige"));

        em.persist(new PostalCode(dk, "8000", "Aarhus C"));
        em.persist(new PostalCode(ch, "8000", "Zürich"));
        em.persist(new PostalCode(dk, "2100", "København Ø"));

        em.flush();
        em.clear(); // tving testene til at læse fra databasen og ikke fra Hibernates cache
    }

    private PostalCode postalCode(String countryCode, String postalCode) {
        PostalCode pc = em.find(PostalCode.class, new PostalCodeId(countryCode, postalCode));
        assertThat(pc).as("seed-data mangler %s-%s", countryCode, postalCode).isNotNull();
        return pc;
    }

    // ------------------------------------------------------------------
    // Opførsel gennem JPA
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("JPA-mapping")
    class Mapping {

        @Test
        @DisplayName("adresse gemmes og genindlæses gennem den sammensatte FK")
        void roundTrip() {
            Address saved = em.persist(new Address("Nørregade", "12B", "3", "th", postalCode("DK", "2100")));
            em.flush();
            em.clear();

            Address loaded = em.find(Address.class, saved.getId());

            assertThat(loaded.getStreetName()).isEqualTo("Nørregade");
            assertThat(loaded.getHouseNumber()).isEqualTo("12B");
            assertThat(loaded.getFloor()).isEqualTo("3");
            assertThat(loaded.getDoor()).isEqualTo("th");
            assertThat(loaded.getPostalCode().getPostalCodeName()).isEqualTo("2100");
            assertThat(loaded.getPostalCode().getCity()).isEqualTo("København Ø");
            assertThat(loaded.getPostalCode().getCountry().getName()).isEqualTo("Danmark");
        }

        @Test
        @DisplayName("samme postnummer i to lande er to forskellige rækker (8000 Aarhus vs. 8000 Zürich)")
        void samePostalCodeDifferentCountries() {
            PostalCode aarhus = postalCode("DK", "8000");
            PostalCode zurich = postalCode("CH", "8000");

            assertThat(aarhus.getCity()).isEqualTo("Aarhus C");
            assertThat(zurich.getCity()).isEqualTo("Zürich");
            assertThat(aarhus.getId()).isNotEqualTo(zurich.getId());
        }

        @Test
        @DisplayName("@MapsId holder country_code i nøglen og relationen til Country ens")
        void mapsIdIsConsistent() {
            PostalCode pc = postalCode("CH", "8000");

            assertThat(pc.getId().countryCode()).isEqualTo("CH");
            assertThat(pc.getCountry().getCountryCode()).isEqualTo(pc.getId().countryCode());
        }

        @Test
        @DisplayName("adressen peger på det rigtige land, når postnummeret findes i flere lande")
        void addressResolvesCorrectCountry() {
            Address addr = em.persist(new Address("Bahnhofstrasse", "1", null, null, postalCode("CH", "8000")));
            em.flush();
            em.clear();

            Address loaded = em.find(Address.class, addr.getId());

            assertThat(loaded.getPostalCode().getCity()).isEqualTo("Zürich");
            assertThat(loaded.getPostalCode().getCountry().getCountryCode()).isEqualTo("CH");
        }

        @Test
        @DisplayName("flere adresser deler den samme postnummer-række")
        void addressesSharePostalCode() {
            PostalCode aarhus = postalCode("DK", "8000");
            em.persist(new Address("Søndergade", "1", null, null, aarhus));
            em.persist(new Address("Vestergade", "22", "st", "tv", aarhus));
            em.flush();

            Long postalRows = em.getEntityManager()
                    .createQuery("select count(p) from PostalCode p where p.id.countryCode = 'DK' and p.id.postalCode = '8000'", Long.class)
                    .getSingleResult();
            Long addressesInAarhus = em.getEntityManager()
                    .createQuery("select count(a) from Address a where a.postalCode.id.countryCode = 'DK' and a.postalCode.id.postalCode = '8000'", Long.class)
                    .getSingleResult();

            assertThat(postalRows).isEqualTo(1L);
            assertThat(addressesInAarhus).isEqualTo(2L);
        }

        @Test
        @DisplayName("etage og dør er valgfri (enfamiliehus)")
        void floorAndDoorAreOptional() {
            Address house = em.persist(new Address("Skovvej", "7", null, null, postalCode("DK", "2100")));
            em.flush();
            em.clear();

            Address loaded = em.find(Address.class, house.getId());
            assertThat(loaded.getFloor()).isNull();
            assertThat(loaded.getDoor()).isNull();
        }

        @Test
        @DisplayName("vejnavn er påkrævet")
        void streetNameIsRequired() {
            PostalCode pc = postalCode("DK", "2100");

            assertThatThrownBy(() -> {
                em.persist(new Address(null, "1", null, null, pc));
                em.flush();
            }).isInstanceOf(PersistenceException.class);
        }

        @Test
        @DisplayName("husnummer er påkrævet")
        void houseNumberIsRequired() {
            PostalCode pc = postalCode("DK", "2100");

            assertThatThrownBy(() -> {
                em.persist(new Address("Nørregade", null, null, null, pc));
                em.flush();
            }).isInstanceOf(PersistenceException.class);
        }
    }

    // ------------------------------------------------------------------
    // Constraints håndhævet af selve databasen
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Database-constraints")
    class Constraints {

        @Test
        @DisplayName("dublet af (land, postnummer) afvises af den sammensatte PK")
        void duplicatePostalCodeRejected() {
            Country dk = em.find(Country.class, "DK");

            assertThatThrownBy(() -> {
                em.persist(new PostalCode(dk, "8000", "Aarhus igen"));
                em.flush();
            }).isInstanceOf(PersistenceException.class);
        }

        @Test
        @DisplayName("postnummer der findes, men i et andet land, afvises af den sammensatte FK")
        void postalCodeFromOtherCountryRejected() {
            em.flush();

            // Positiv kontrol: samme SQL med et gyldigt par skal lykkes. Ellers kunne den
            // negative test nedenfor bestå af den forkerte grund (fx en tastefejl i SQL'en).
            int ok = insertAddressNatively("DK", "8000");
            assertThat(ok).isEqualTo(1);

            // 8000 findes i DK og CH, men ikke i SE. Var der to separate FK'er
            // (country_code -> COUNTRY og postal_code -> ...), ville denne række slippe igennem.
            assertThatThrownBy(() -> insertAddressNatively("SE", "8000"))
                    .isInstanceOf(PersistenceException.class);
        }

        @Test
        @DisplayName("postnummer der slet ikke findes, afvises")
        void unknownPostalCodeRejected() {
            em.flush();
            assertThatThrownBy(() -> insertAddressNatively("DK", "9999"))
                    .isInstanceOf(PersistenceException.class);
        }

        private int insertAddressNatively(String countryCode, String postalCode) {
            return em.getEntityManager()
                    .createNativeQuery("INSERT INTO address (street_name, house_number, country_code, postal_code) VALUES (?1, ?2, ?3, ?4)")
                    .setParameter(1, "Testvej")
                    .setParameter(2, "1")
                    .setParameter(3, countryCode)
                    .setParameter(4, postalCode)
                    .executeUpdate();
        }
    }

    // ------------------------------------------------------------------
    // Det genererede skema svarer til ERD'et
    // ------------------------------------------------------------------

    @Nested
    @DisplayName("Skema (svarer til ERD v2.5)")
    class Schema {

        @Test
        @DisplayName("POSTAL_CODE har sammensat PK (country_code, postal_code)")
        void postalCodePrimaryKey() throws SQLException {
            assertThat(primaryKeyColumns("postal_code"))
                    .containsExactlyInAnyOrder("COUNTRY_CODE", "POSTAL_CODE");
        }

        @Test
        @DisplayName("POSTAL_CODE.country_code er FK til COUNTRY")
        void postalCodeReferencesCountry() throws SQLException {
            Map<String, List<FkColumn>> fks = foreignKeysByName("postal_code");

            assertThat(fks).hasSize(1);
            List<FkColumn> fk = fks.values().iterator().next();
            assertThat(fk).extracting(FkColumn::pkTable).containsOnly("COUNTRY");
            assertThat(fk).extracting(FkColumn::fkColumn).containsExactly("COUNTRY_CODE");
        }

        @Test
        @DisplayName("ADDRESS har én sammensat FK til POSTAL_CODE og ingen direkte FK til COUNTRY")
        void addressHasSingleCompositeForeignKey() throws SQLException {
            Map<String, List<FkColumn>> fks = foreignKeysByName("address");

            assertThat(fks)
                    .as("ADDRESS skal have præcis én FK (til POSTAL_CODE)")
                    .hasSize(1);

            List<FkColumn> fk = fks.values().iterator().next();
            assertThat(fk).extracting(FkColumn::pkTable).containsOnly("POSTAL_CODE");
            assertThat(fk)
                    .as("begge kolonner skal være i samme FK og pege på de tilsvarende PK-kolonner")
                    .extracting(c -> c.fkColumn() + "->" + c.pkColumn())
                    .containsExactlyInAnyOrder(
                            "COUNTRY_CODE->COUNTRY_CODE",
                            "POSTAL_CODE->POSTAL_CODE");
        }

        private record FkColumn(String fkName, String pkTable, String pkColumn, String fkColumn, short seq) {}

        private Map<String, List<FkColumn>> foreignKeysByName(String table) throws SQLException {
            List<FkColumn> cols = new ArrayList<>();
            try (Connection c = dataSource.getConnection()) {
                DatabaseMetaData md = c.getMetaData();
                try (ResultSet rs = md.getImportedKeys(null, null, identifier(md, table))) {
                    while (rs.next()) {
                        cols.add(new FkColumn(
                                upper(rs.getString("FK_NAME")),
                                upper(rs.getString("PKTABLE_NAME")),
                                upper(rs.getString("PKCOLUMN_NAME")),
                                upper(rs.getString("FKCOLUMN_NAME")),
                                rs.getShort("KEY_SEQ")));
                    }
                }
            }
            return cols.stream()
                    .sorted(Comparator.comparing(FkColumn::seq))
                    .collect(Collectors.groupingBy(FkColumn::fkName));
        }

        private List<String> primaryKeyColumns(String table) throws SQLException {
            List<String> cols = new ArrayList<>();
            try (Connection c = dataSource.getConnection()) {
                DatabaseMetaData md = c.getMetaData();
                try (ResultSet rs = md.getPrimaryKeys(null, null, identifier(md, table))) {
                    while (rs.next()) {
                        cols.add(upper(rs.getString("COLUMN_NAME")));
                    }
                }
            }
            return cols;
        }

        private String identifier(DatabaseMetaData md, String name) throws SQLException {
            return md.storesUpperCaseIdentifiers() ? name.toUpperCase(Locale.ROOT) : name.toLowerCase(Locale.ROOT);
        }

        private String upper(String s) {
            return s == null ? null : s.toUpperCase(Locale.ROOT);
        }
    }

    // ------------------------------------------------------------------
    // Ren Java – ingen database
    // ------------------------------------------------------------------

    @Test
    @DisplayName("PostalCodeId sammenlignes på værdi (record giver equals/hashCode)")
    void postalCodeIdValueEquality() {
        assertThat(new PostalCodeId("DK", "8000"))
                .isEqualTo(new PostalCodeId("DK", "8000"))
                .hasSameHashCodeAs(new PostalCodeId("DK", "8000"))
                .isNotEqualTo(new PostalCodeId("CH", "8000"));
    }
}
