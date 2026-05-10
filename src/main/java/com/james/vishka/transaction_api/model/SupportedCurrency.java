package com.james.vishka.transaction_api.model;

import com.fasterxml.jackson.annotation.JsonValue;
import com.james.vishka.transaction_api.exception.InvalidCurrencyException;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Valid Treasury Reporting Rates of Exchange currency descriptor. " +
        "Each value matches the `country_currency_desc` field in the US Treasury Fiscal Data API.")
public enum SupportedCurrency {

    AFGHANISTAN_AFGHANI("Afghanistan-Afghani"),
    ALBANIA_LEK("Albania-Lek"),
    ALGERIA_DINAR("Algeria-Dinar"),
    ANGOLA_KWANZA("Angola-Kwanza"),
    ANTIGUA_BARBUDA_E_CARIBBEAN_DOLLAR("Antigua & Barbuda-E. Caribbean Dollar"),
    ARGENTINA_PESO("Argentina-Peso"),
    ARMENIA_DRAM("Armenia-Dram"),
    AUSTRALIA_DOLLAR("Australia-Dollar"),
    AZERBAIJAN_MANAT("Azerbaijan-Manat"),
    BAHAMAS_DOLLAR("Bahamas-Dollar"),
    BAHRAIN_DINAR("Bahrain-Dinar"),
    BANGLADESH_TAKA("Bangladesh-Taka"),
    BARBADOS_DOLLAR("Barbados-Dollar"),
    BELARUS_RUBLE("Belarus-Ruble"),
    BELIZE_DOLLAR("Belize-Dollar"),
    BENIN_CFA_FRANC("Benin-CFA Franc"),
    BOLIVIA_BOLIVIANO("Bolivia-Boliviano"),
    BOSNIA_HERZEGOVINA_MARKA("Bosnia-Herzegovina-Marka"),
    BOTSWANA_PULA("Botswana-Pula"),
    BRAZIL_REAL("Brazil-Real"),
    BRUNEI_DOLLAR("Brunei-Dollar"),
    BULGARIA_LEV("Bulgaria-Lev"),
    BURKINA_FASO_CFA_FRANC("Burkina Faso-CFA Franc"),
    BURUNDI_FRANC("Burundi-Franc"),
    CAMBODIA_RIEL("Cambodia-Riel"),
    CAMEROON_CFA_FRANC("Cameroon-CFA Franc"),
    CANADA_DOLLAR("Canada-Dollar"),
    CAPE_VERDE_ESCUDO("Cape Verde-Escudo"),
    CENTRAL_AFRICAN_REP_CFA_FRANC("Central African Rep.-CFA Franc"),
    CHAD_CFA_FRANC("Chad-CFA Franc"),
    CHILE_PESO("Chile-Peso"),
    CHINA_RENMINBI("China-Renminbi"),
    COLOMBIA_PESO("Colombia-Peso"),
    COMOROS_FRANC("Comoros-Franc"),
    CONGO_CFA_FRANC("Congo-CFA Franc"),
    CONGO_KINSHASA_FRANC("Congo, Kinshasa-Franc"),
    COSTA_RICA_COLON("Costa Rica-Colon"),
    CROATIA_KUNA("Croatia-Kuna"),
    CZECH_REPUBLIC_KORUNA("Czech Republic-Koruna"),
    DENMARK_KRONE("Denmark-Krone"),
    DJIBOUTI_FRANC("Djibouti-Franc"),
    DOMINICA_E_CARIBBEAN_DOLLAR("Dominica-E. Caribbean Dollar"),
    DOMINICAN_REPUBLIC_PESO("Dominican Republic-Peso"),
    ECUADOR_DOLARES("Ecuador-Dolares"),
    EGYPT_POUND("Egypt-Pound"),
    EL_SALVADOR_COLON("El Salvador-Colon"),
    EQUATORIAL_GUINEA_CFA_FRANC("Equatorial Guinea-CFA Franc"),
    ERITREA_NAKFA("Eritrea-Nakfa"),
    ETHIOPIA_BIRR("Ethiopia-Birr"),
    EURO_ZONE_EURO("Euro Zone-Euro"),
    FIJI_DOLLAR("Fiji-Dollar"),
    GABON_CFA_FRANC("Gabon-CFA Franc"),
    GAMBIA_DALASI("Gambia-Dalasi"),
    GEORGIA_LARI("Georgia-Lari"),
    GHANA_CEDI("Ghana-Cedi"),
    GRENADA_E_CARIBBEAN_DOLLAR("Grenada-E. Caribbean Dollar"),
    GUATEMALA_QUETZAL("Guatemala-Quetzal"),
    GUINEA_FRANC("Guinea-Franc"),
    GUYANA_DOLLAR("Guyana-Dollar"),
    HAITI_GOURDE("Haiti-Gourde"),
    HONDURAS_LEMPIRA("Honduras-Lempira"),
    HONG_KONG_DOLLAR("Hong Kong-Dollar"),
    HUNGARY_FORINT("Hungary-Forint"),
    ICELAND_KRONA("Iceland-Krona"),
    INDIA_RUPEE("India-Rupee"),
    INDONESIA_RUPIAH("Indonesia-Rupiah"),
    IRAN_RIAL("Iran-Rial"),
    IRAQ_DINAR("Iraq-Dinar"),
    ISRAEL_SHEKEL("Israel-Shekel"),
    JAMAICA_DOLLAR("Jamaica-Dollar"),
    JAPAN_YEN("Japan-Yen"),
    JORDAN_DINAR("Jordan-Dinar"),
    KAZAKHSTAN_TENGE("Kazakhstan-Tenge"),
    KENYA_SHILLING("Kenya-Shilling"),
    KOREA_WON("Korea-Won"),
    KUWAIT_DINAR("Kuwait-Dinar"),
    KYRGYZSTAN_SOM("Kyrgyzstan-Som"),
    LAOS_KIP("Laos-Kip"),
    LATVIA_LATS("Latvia-Lats"),
    LEBANON_POUND("Lebanon-Pound"),
    LESOTHO_MALOTI("Lesotho-Maloti"),
    LIBERIA_DOLLAR("Liberia-Dollar"),
    LIBYA_DINAR("Libya-Dinar"),
    LITHUANIA_LITAS("Lithuania-Litas"),
    MACAU_PATACA("Macau-Pataca"),
    MADAGASCAR_ARIARY("Madagascar-Ariary"),
    MALAWI_KWACHA("Malawi-Kwacha"),
    MALAYSIA_RINGGIT("Malaysia-Ringgit"),
    MALDIVES_RUFIYAA("Maldives-Rufiyaa"),
    MALI_CFA_FRANC("Mali-CFA Franc"),
    MAURITANIA_OUGUIYA("Mauritania-Ouguiya"),
    MAURITIUS_RUPEE("Mauritius-Rupee"),
    MEXICO_PESO("Mexico-Peso"),
    MOLDOVA_LEU("Moldova-Leu"),
    MONGOLIA_TUGRIK("Mongolia-Tugrik"),
    MOROCCO_DIRHAM("Morocco-Dirham"),
    MOZAMBIQUE_METICAL("Mozambique-Metical"),
    MYANMAR_KYAT("Myanmar-Kyat"),
    NAMIBIA_DOLLAR("Namibia-Dollar"),
    NEPAL_RUPEE("Nepal-Rupee"),
    NETHERLANDS_ANTILLES_GUILDER("Netherlands Antilles-Guilder"),
    NEW_ZEALAND_DOLLAR("New Zealand-Dollar"),
    NICARAGUA_CORDOBA("Nicaragua-Cordoba"),
    NIGER_CFA_FRANC("Niger-CFA Franc"),
    NIGERIA_NAIRA("Nigeria-Naira"),
    NORTH_MACEDONIA_DENAR("North Macedonia-Denar"),
    NORWAY_KRONE("Norway-Krone"),
    OMAN_RIAL("Oman-Rial"),
    PAKISTAN_RUPEE("Pakistan-Rupee"),
    PANAMA_BALBOA("Panama-Balboa"),
    PAPUA_NEW_GUINEA_KINA("Papua New Guinea-Kina"),
    PARAGUAY_GUARANI("Paraguay-Guarani"),
    PERU_SOL("Peru-Sol"),
    PHILIPPINES_PESO("Philippines-Peso"),
    POLAND_ZLOTY("Poland-Zloty"),
    QATAR_RIYAL("Qatar-Riyal"),
    ROMANIA_LEU("Romania-Leu"),
    RUSSIA_RUBLE("Russia-Ruble"),
    RWANDA_FRANC("Rwanda-Franc"),
    ST_KITTS_NEVIS_E_CARIBBEAN_DOLLAR("St. Kitts & Nevis-E. Caribbean Dollar"),
    ST_LUCIA_E_CARIBBEAN_DOLLAR("St. Lucia-E. Caribbean Dollar"),
    ST_VINCENT_E_CARIBBEAN_DOLLAR("St. Vincent-E. Caribbean Dollar"),
    SAUDI_ARABIA_RIYAL("Saudi Arabia-Riyal"),
    SENEGAL_CFA_FRANC("Senegal-CFA Franc"),
    SERBIA_DINAR("Serbia-Dinar"),
    SEYCHELLES_RUPEE("Seychelles-Rupee"),
    SIERRA_LEONE_LEONE("Sierra Leone-Leone"),
    SINGAPORE_DOLLAR("Singapore-Dollar"),
    SOLOMON_ISLANDS_DOLLAR("Solomon Islands-Dollar"),
    SOMALIA_SHILLING("Somalia-Shilling"),
    SOUTH_AFRICA_RAND("South Africa-Rand"),
    SOUTH_SUDAN_POUND("South Sudan-Pound"),
    SRI_LANKA_RUPEE("Sri Lanka-Rupee"),
    SUDAN_POUND("Sudan-Pound"),
    SURINAME_DOLLAR("Suriname-Dollar"),
    SWEDEN_KRONA("Sweden-Krona"),
    SWITZERLAND_FRANC("Switzerland-Franc"),
    TAIWAN_DOLLAR("Taiwan-Dollar"),
    TAJIKISTAN_SOMONI("Tajikistan-Somoni"),
    TANZANIA_SHILLING("Tanzania-Shilling"),
    THAILAND_BAHT("Thailand-Baht"),
    TOGO_CFA_FRANC("Togo-CFA Franc"),
    TONGA_PAANGA("Tonga-Pa'anga"),
    TRINIDAD_TOBAGO_DOLLAR("Trinidad & Tobago-Dollar"),
    TUNISIA_DINAR("Tunisia-Dinar"),
    TURKEY_LIRA("Turkey-Lira"),
    TURKMENISTAN_MANAT("Turkmenistan-Manat"),
    UGANDA_SHILLING("Uganda-Shilling"),
    UKRAINE_HRYVNIA("Ukraine-Hryvnia"),
    UNITED_ARAB_EMIRATES_DIRHAM("United Arab Emirates-Dirham"),
    UNITED_KINGDOM_POUND("United Kingdom-Pound"),
    URUGUAY_PESO("Uruguay-Peso"),
    UZBEKISTAN_SUM("Uzbekistan-Sum"),
    VANUATU_VATU("Vanuatu-Vatu"),
    VENEZUELA_BOLIVAR("Venezuela-Bolivar"),
    VIETNAM_DONG("Vietnam-Dong"),
    YEMEN_RIAL("Yemen-Rial"),
    ZAMBIA_KWACHA("Zambia-Kwacha"),
    ZIMBABWE_DOLLAR("Zimbabwe-Dollar");

    private final String treasuryValue;

    SupportedCurrency(String treasuryValue) {
        this.treasuryValue = treasuryValue;
    }

    @JsonValue
    public String getTreasuryValue() {
        return treasuryValue;
    }

    /**
     * Looks up a SupportedCurrency by its Treasury API string value.
     * Case-insensitive for usability.
     *
     * @param value e.g. "Canada-Dollar"
     * @return the matching enum constant
     * @throws InvalidCurrencyException if the value is not a supported currency
     */
    public static SupportedCurrency fromTreasuryValue(String value) {
        if (value == null || value.isBlank()) {
            throw new InvalidCurrencyException(
                    "Currency must not be blank. Provide a valid Treasury currency descriptor " +
                            "such as 'Canada-Dollar' or 'Euro Zone-Euro'.");
        }
        for (SupportedCurrency currency : values()) {
            if (currency.treasuryValue.equalsIgnoreCase(value)) {
                return currency;
            }
        }
        throw new InvalidCurrencyException(
                "'" + value + "' is not a supported currency. " +
                        "Value must match a Treasury Reporting Rates of Exchange descriptor " +
                        "e.g. 'Canada-Dollar', 'Japan-Yen', 'Euro Zone-Euro'. " +
                        "Full list: https://api.fiscaldata.treasury.gov/services/api/fiscal_service/v1/accounting/od/rates_of_exchange");
    }
}
