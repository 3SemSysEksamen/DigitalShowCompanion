package org.example.backend.seed;

import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;

/**
 * Fiktive personnavne, adresser og telefonnumre. Rigtige hundenavne/reg.numre kommer fra dogs.csv,
 * men alle personer (ejere, opdrættere, ringpersonale) er opdigtede.
 */
final class SeedNames {

    private SeedNames() {}

    static final Map<String, String> COUNTRY_NAMES = Map.ofEntries(
            Map.entry("DK", "Danmark"), Map.entry("SE", "Sverige"), Map.entry("NO", "Norge"),
            Map.entry("FI", "Finland"), Map.entry("DE", "Tyskland"), Map.entry("NL", "Holland"),
            Map.entry("FR", "Frankrig"), Map.entry("GB", "Storbritannien"), Map.entry("PL", "Polen"),
            Map.entry("CZ", "Tjekkiet"), Map.entry("IT", "Italien"), Map.entry("HU", "Ungarn"),
            Map.entry("ES", "Spanien"), Map.entry("RU", "Rusland"), Map.entry("IS", "Island"),
            Map.entry("HR", "Kroatien"), Map.entry("RO", "Rumænien"), Map.entry("UA", "Ukraine"),
            Map.entry("CH", "Schweiz"), Map.entry("EE", "Estland"), Map.entry("CA", "Canada"),
            Map.entry("SK", "Slovakiet"), Map.entry("BE", "Belgien"), Map.entry("AT", "Østrig"),
            Map.entry("LV", "Letland"), Map.entry("LT", "Litauen"), Map.entry("US", "USA"),
            Map.entry("PT", "Portugal"), Map.entry("JP", "Japan"), Map.entry("AU", "Australien"),
            Map.entry("IL", "Israel"), Map.entry("SI", "Slovenien"), Map.entry("BY", "Hviderusland"),
            Map.entry("IE", "Irland"), Map.entry("MK", "Nordmakedonien"));

    private static final String[] DK_MALE = {"Anders", "Bo", "Christian", "Claus", "Erik", "Frederik", "Henrik", "Jacob",
            "Jens", "Jesper", "Kasper", "Lars", "Mads", "Martin", "Michael", "Morten", "Niels", "Ole", "Peter",
            "Rasmus", "Søren", "Thomas", "Torben", "Ulrik", "Kim", "Allan", "Brian", "Flemming", "Poul", "Steen"};
    private static final String[] DK_FEMALE = {"Anne", "Annette", "Birgitte", "Camilla", "Charlotte", "Dorte", "Gitte",
            "Hanne", "Helle", "Inge", "Jette", "Julie", "Karina", "Kirsten", "Lene", "Lisbeth", "Louise", "Maria",
            "Mette", "Pia", "Rikke", "Susanne", "Tina", "Trine", "Vibeke", "Malene", "Sanne", "Ditte", "Marianne", "Bente"};
    private static final String[] DK_LAST = {"Nielsen", "Jensen", "Hansen", "Pedersen", "Andersen", "Christensen", "Larsen",
            "Sørensen", "Rasmussen", "Jørgensen", "Petersen", "Madsen", "Kristensen", "Olsen", "Thomsen", "Christiansen",
            "Poulsen", "Johansen", "Møller", "Mortensen", "Knudsen", "Lund", "Holm", "Bertelsen", "Vestergaard",
            "Kjær", "Frandsen", "Bach", "Dalgaard", "Lauridsen"};
    private static final String[] SE_FIRST = {"Anna", "Eva", "Karin", "Maria", "Sofia", "Ingrid", "Lena", "Malin",
            "Lars", "Per", "Johan", "Mikael", "Anders", "Magnus", "Fredrik", "Henrik"};
    private static final String[] SE_LAST = {"Andersson", "Johansson", "Karlsson", "Nilsson", "Eriksson", "Larsson",
            "Olsson", "Persson", "Svensson", "Gustafsson", "Lindqvist", "Bergström"};
    private static final String[] NO_FIRST = {"Kari", "Ingrid", "Hilde", "Marit", "Silje", "Tone", "Ola", "Knut",
            "Bjørn", "Tor", "Eirik", "Håkon", "Trond", "Lise", "Randi", "Geir"};
    private static final String[] NO_LAST = {"Hansen", "Johansen", "Olsen", "Larsen", "Andersen", "Pedersen", "Nilsen",
            "Kristiansen", "Berg", "Haugen", "Bakken", "Lie", "Solberg", "Strand"};
    private static final String[] FI_FIRST = {"Aino", "Leena", "Satu", "Tiina", "Mikko", "Jukka", "Timo", "Pekka"};
    private static final String[] FI_LAST = {"Korhonen", "Virtanen", "Mäkinen", "Nieminen", "Mäkelä", "Hämäläinen"};
    private static final String[] DE_FIRST = {"Anja", "Sabine", "Petra", "Claudia", "Thomas", "Michael", "Stefan", "Jürgen"};
    private static final String[] DE_LAST = {"Müller", "Schmidt", "Schneider", "Fischer", "Weber", "Meyer", "Wagner", "Becker"};

    private static final String[] DK_STREETS = {"Skovvej", "Bøgevej", "Engvej", "Kirkevej", "Møllevej", "Strandvejen",
            "Søndergade", "Nørregade", "Vestergade", "Østergade", "Ahornvej", "Birkevej", "Lærkevej", "Rosenvænget",
            "Mosevej", "Bakkevej", "Granvej", "Kastanievej", "Hybenvej", "Fasanvej"};

    /** Rigtige danske postnumre + byer, så PostalCode-tabellen giver mening. */
    static final List<String[]> DK_POSTAL = List.of(
            new String[]{"2100", "København Ø"}, new String[]{"2650", "Hvidovre"}, new String[]{"2750", "Ballerup"},
            new String[]{"2800", "Kongens Lyngby"}, new String[]{"3000", "Helsingør"}, new String[]{"3400", "Hillerød"},
            new String[]{"4000", "Roskilde"}, new String[]{"4100", "Ringsted"}, new String[]{"4200", "Slagelse"},
            new String[]{"4300", "Holbæk"}, new String[]{"4600", "Køge"}, new String[]{"4700", "Næstved"},
            new String[]{"4800", "Nykøbing F"}, new String[]{"5000", "Odense C"}, new String[]{"5700", "Svendborg"},
            new String[]{"5800", "Nyborg"}, new String[]{"6000", "Kolding"}, new String[]{"6100", "Haderslev"},
            new String[]{"6200", "Aabenraa"}, new String[]{"6400", "Sønderborg"}, new String[]{"6700", "Esbjerg"},
            new String[]{"7000", "Fredericia"}, new String[]{"7100", "Vejle"}, new String[]{"7400", "Herning"},
            new String[]{"7500", "Holstebro"}, new String[]{"7800", "Skive"}, new String[]{"8000", "Aarhus C"},
            new String[]{"8600", "Silkeborg"}, new String[]{"8700", "Horsens"}, new String[]{"8800", "Viborg"},
            new String[]{"8900", "Randers C"}, new String[]{"9000", "Aalborg"}, new String[]{"9800", "Hjørring"},
            new String[]{"9900", "Frederikshavn"}, new String[]{"3700", "Rønne"});

    private static final Map<String, List<String[]>> FOREIGN_POSTAL = Map.of(
            "SE", List.of(new String[]{"21120", "Malmö", "Storgatan"}, new String[]{"41101", "Göteborg", "Kungsgatan"},
                    new String[]{"11120", "Stockholm", "Drottninggatan"}, new String[]{"35231", "Växjö", "Linnégatan"}),
            "NO", List.of(new String[]{"0150", "Oslo", "Storgata"}, new String[]{"5003", "Bergen", "Nygårdsgaten"},
                    new String[]{"7011", "Trondheim", "Kongens gate"}),
            "FI", List.of(new String[]{"00100", "Helsinki", "Mannerheimintie"}, new String[]{"33100", "Tampere", "Hämeenkatu"}),
            "DE", List.of(new String[]{"24937", "Flensburg", "Hauptstraße"}, new String[]{"20095", "Hamburg", "Mönckebergstraße"}));

    /** Kaldenavne/stamtavlenavne til genererede hvalpe og supplerende hunde. */
    static final String[] PUPPY_NAMES = {"Aslan", "Bella", "Bonnie", "Charlie", "Dixie", "Ebony", "Figaro", "Gaia",
            "Hugo", "Ivy", "Juno", "Kira", "Loke", "Maja", "Nala", "Oskar", "Pippi", "Quinn", "Ronja", "Sky", "Tyson",
            "Ulla", "Viggo", "Wilma", "Xena", "Yoda", "Zelda", "Molly", "Balder", "Freja", "Odin", "Sif", "Tor",
            "Smilla", "Milo", "Luna", "Storm", "Frost", "Amber", "Blue Moon", "Dancing Queen", "First Lady",
            "Golden Boy", "Happy Hour", "Just Perfect", "Little Miss Sunshine", "Magic Moment", "Northern Star",
            "Pure Joy", "Red Alert", "Silver Lining", "Sweet Dreams", "Top Secret", "Wild Card"};

    /** Kaldenavne (Dog.nickname), inspireret af bydoodledog.dk/blogs/inspirationsboblen-til-hunde/hundenavne. */
    static final String[] NICKNAMES_MALE = {"Buster", "Max", "Bailey", "Oskar", "Preben", "Ikaros", "Aron", "Charlie",
            "Toffi", "Simba", "Balder", "Buddy", "Jake", "Jack", "Tom", "Sam", "Torben", "Frank", "Karl", "Nalle", "Rocky",
            "Joe", "Balou", "Basse", "Anton", "Sofus", "Buller", "Albert", "Ludvig", "Felix", "Carlo", "Thor", "Alfred",
            "Cody", "Hans", "Emil", "Bølle", "Otto", "Kato", "Bamse", "Viggo", "Victor", "Marley", "Egon", "Mogens",
            "Pongo", "Konrad", "Sigurd", "Ingolf", "Ferdinand", "Elmer", "Hugo", "Harald", "Gunnar", "Holger", "Svend",
            "Axel", "Olaf", "Ejnar", "Odin", "Atlas", "Zeus", "Ajax", "Rex", "Titan", "Brutus", "Ragnar", "Samson",
            "Winston", "Rufus", "Teddy", "Benny", "Ozzy", "Pablo", "Bowie", "Vincent", "Leonardo", "Cooper"};
    static final String[] NICKNAMES_FEMALE = {"Molly", "Søs", "Lucy", "Bailey", "Daisy", "Lady", "Sofie", "Bonnie",
            "Maggie", "Mille", "Marie", "Jessie", "Freja", "Frida", "Bella", "Fie", "Vita", "Snutte", "Nulle", "Pjuske",
            "Luna", "Coco", "Karla", "Nala", "Wilma", "Tulle", "Lulu", "Lulle", "Rosa", "Alma", "Carla", "Emma", "Sally",
            "Chili", "Kenza", "Alba", "Malle", "Julle", "Muffi", "Kara", "Klara", "Nora", "Sia", "Trille", "Jytte",
            "Tara", "Liv", "Kia", "Agnes", "Rita", "Leonora", "Edith", "Berta", "Gerda", "Margrethe", "Dagmar",
            "Ingeborg", "Bodil", "Asta", "Karen", "Ruth", "Ingrid", "Aurora", "Lyra", "Vega", "Zelda", "Freya", "Mira",
            "Stella", "Athena", "Medina", "Bjørk", "Billie", "Paprika"};
    static final String[] NICKNAMES_UNISEX = {"Ziggy", "Nimbus", "Pixel", "Echo", "Nova", "Saga", "Blitz", "Mojo",
            "Indigo", "Rune", "Cosmo", "Milo", "Fido", "Sol", "April", "Sommer", "Gin", "Bønne", "Kenya", "Paris",
            "Bali", "Fiji", "Riga", "Chester"};

    static final String[] KENNEL_WORDS = {"Lysgårdens", "Bakkehusets", "Engtoftens", "Fjordlyset", "Kildebrønd",
            "Nordstjernens", "Skovbrynets", "Solsikkens", "Vesterhavets", "Ådalens", "Havblik", "Lyngbakkens"};

    static String firstName(Random r, String country, boolean female) {
        return switch (country) {
            case "SE" -> pick(r, SE_FIRST);
            case "NO" -> pick(r, NO_FIRST);
            case "FI" -> pick(r, FI_FIRST);
            case "DE" -> pick(r, DE_FIRST);
            default -> female ? pick(r, DK_FEMALE) : pick(r, DK_MALE);
        };
    }

    static String lastName(Random r, String country) {
        return switch (country) {
            case "SE" -> pick(r, SE_LAST);
            case "NO" -> pick(r, NO_LAST);
            case "FI" -> pick(r, FI_LAST);
            case "DE" -> pick(r, DE_LAST);
            default -> pick(r, DK_LAST);
        };
    }

    static String fullName(Random r, String country) {
        return firstName(r, country, r.nextBoolean()) + " " + lastName(r, country);
    }

    /** [gade, husnr, postnr, by, landekode]. Ukendte lande falder tilbage til Danmark. */
    static String[] address(Random r, String country) {
        List<String[]> foreign = FOREIGN_POSTAL.get(country);
        if (foreign != null) {
            String[] p = foreign.get(r.nextInt(foreign.size()));
            return new String[]{p[2], String.valueOf(1 + r.nextInt(120)), p[0], p[1], country};
        }
        String[] p = DK_POSTAL.get(r.nextInt(DK_POSTAL.size()));
        return new String[]{pick(r, DK_STREETS), String.valueOf(1 + r.nextInt(80)), p[0], p[1], "DK"};
    }

    static String phone(Random r) {
        int first = 20 + r.nextInt(10);
        return String.format(Locale.ROOT, "%d%02d%02d%02d", first, r.nextInt(100), r.nextInt(100), r.nextInt(100));
    }

    static String emailSlug(String name) {
        return name.toLowerCase(Locale.ROOT)
                .replace("æ", "ae").replace("ø", "oe").replace("å", "aa")
                .replace("ä", "a").replace("ö", "o").replace("ü", "u")
                .replaceAll("[^a-z]+", ".");
    }

    static String pick(Random r, String[] values) {
        return values[r.nextInt(values.length)];
    }
}
