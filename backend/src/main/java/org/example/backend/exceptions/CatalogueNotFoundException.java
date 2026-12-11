package org.example.backend.exceptions;

/** Udstillingsdagen findes, men der er endnu ikke offentliggjort ringe (intet katalog). */
public class CatalogueNotFoundException extends ResourceNotFoundException {

    /** Frontenden (GroupsPage) viser en venlig tekst i stedet for en fejl, når den ser denne kode. */
    public static final String CODE = "CATALOGUE_NOT_PUBLISHED";

    public CatalogueNotFoundException(int showDayId) {
        super("Kataloget for udstillingsdagen med id " + showDayId + " er ikke offentliggjort endnu.");
    }

    @Override
    public String getCode() {
        return CODE;
    }
}
