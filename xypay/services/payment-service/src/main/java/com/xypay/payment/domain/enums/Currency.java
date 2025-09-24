package com.xypay.payment.domain.enums;

/**
 * Enumeration for supported currencies
 */
public enum Currency {
    USD("US Dollar", 2, "United States"),
    EUR("Euro", 2, "European Union"),
    GBP("British Pound", 2, "United Kingdom"),
    JPY("Japanese Yen", 0, "Japan"),
    CAD("Canadian Dollar", 2, "Canada"),
    AUD("Australian Dollar", 2, "Australia"),
    CHF("Swiss Franc", 2, "Switzerland"),
    CNY("Chinese Yuan", 2, "China"),
    SEK("Swedish Krona", 2, "Sweden"),
    NZD("New Zealand Dollar", 2, "New Zealand"),
    MXN("Mexican Peso", 2, "Mexico"),
    SGD("Singapore Dollar", 2, "Singapore"),
    HKD("Hong Kong Dollar", 2, "Hong Kong"),
    NOK("Norwegian Krone", 2, "Norway"),
    KRW("South Korean Won", 0, "South Korea"),
    TRY("Turkish Lira", 2, "Turkey"),
    RUB("Russian Ruble", 2, "Russia"),
    INR("Indian Rupee", 2, "India"),
    BRL("Brazilian Real", 2, "Brazil"),
    ZAR("South African Rand", 2, "South Africa"),
    THB("Thai Baht", 2, "Thailand"),
    PLN("Polish Zloty", 2, "Poland"),
    ILS("Israeli Shekel", 2, "Israel"),
    DKK("Danish Krone", 2, "Denmark"),
    CZK("Czech Koruna", 2, "Czech Republic"),
    HUF("Hungarian Forint", 2, "Hungary"),
    CLP("Chilean Peso", 0, "Chile"),
    PHP("Philippine Peso", 2, "Philippines"),
    AED("UAE Dirham", 2, "United Arab Emirates"),
    COP("Colombian Peso", 2, "Colombia"),
    SAR("Saudi Riyal", 2, "Saudi Arabia"),
    MYR("Malaysian Ringgit", 2, "Malaysia"),
    RON("Romanian Leu", 2, "Romania"),
    BGN("Bulgarian Lev", 2, "Bulgaria"),
    HRK("Croatian Kuna", 2, "Croatia"),
    IDR("Indonesian Rupiah", 2, "Indonesia"),
    EGP("Egyptian Pound", 2, "Egypt"),
    QAR("Qatari Riyal", 2, "Qatar"),
    KWD("Kuwaiti Dinar", 3, "Kuwait"),
    BHD("Bahraini Dinar", 3, "Bahrain"),
    OMR("Omani Rial", 3, "Oman"),
    JOD("Jordanian Dinar", 3, "Jordan"),
    LBP("Lebanese Pound", 2, "Lebanon"),
    ISK("Icelandic Krona", 0, "Iceland"),
    PKR("Pakistani Rupee", 2, "Pakistan"),
    BDT("Bangladeshi Taka", 2, "Bangladesh"),
    LKR("Sri Lankan Rupee", 2, "Sri Lanka"),
    NPR("Nepalese Rupee", 2, "Nepal"),
    AFN("Afghan Afghani", 2, "Afghanistan"),
    IRR("Iranian Rial", 2, "Iran"),
    IQD("Iraqi Dinar", 3, "Iraq"),
    SYP("Syrian Pound", 2, "Syria"),
    YER("Yemeni Rial", 2, "Yemen"),
    KZT("Kazakhstani Tenge", 2, "Kazakhstan"),
    UZS("Uzbekistani Som", 2, "Uzbekistan"),
    KGS("Kyrgyzstani Som", 2, "Kyrgyzstan"),
    TJS("Tajikistani Somoni", 2, "Tajikistan"),
    TMT("Turkmenistani Manat", 2, "Turkmenistan"),
    AMD("Armenian Dram", 2, "Armenia"),
    AZN("Azerbaijani Manat", 2, "Azerbaijan"),
    GEL("Georgian Lari", 2, "Georgia"),
    MDL("Moldovan Leu", 2, "Moldova"),
    UAH("Ukrainian Hryvnia", 2, "Ukraine"),
    BYN("Belarusian Ruble", 2, "Belarus"),
    RSD("Serbian Dinar", 2, "Serbia"),
    MKD("Macedonian Denar", 2, "North Macedonia"),
    BAM("Bosnia-Herzegovina Mark", 2, "Bosnia and Herzegovina"),
    ALL("Albanian Lek", 2, "Albania"),
    MNT("Mongolian Tugrik", 2, "Mongolia"),
    KHR("Cambodian Riel", 2, "Cambodia"),
    LAK("Lao Kip", 2, "Laos"),
    MMK("Myanmar Kyat", 2, "Myanmar"),
    VND("Vietnamese Dong", 0, "Vietnam"),
    BND("Brunei Dollar", 2, "Brunei"),
    FJD("Fijian Dollar", 2, "Fiji"),
    PGK("Papua New Guinea Kina", 2, "Papua New Guinea"),
    SBD("Solomon Islands Dollar", 2, "Solomon Islands"),
    VUV("Vanuatu Vatu", 0, "Vanuatu"),
    WST("Samoan Tala", 2, "Samoa"),
    TOP("Tongan Pa'anga", 2, "Tonga"),
    KID("Kiribati Dollar", 2, "Kiribati"),
    TVD("Tuvaluan Dollar", 2, "Tuvalu"),
    NIO("Nicaraguan Cordoba", 2, "Nicaragua"),
    HNL("Honduran Lempira", 2, "Honduras"),
    GTQ("Guatemalan Quetzal", 2, "Guatemala"),
    BZD("Belize Dollar", 2, "Belize"),
    SVC("Salvadoran Colon", 2, "El Salvador"),
    PAB("Panamanian Balboa", 2, "Panama"),
    CRC("Costa Rican Colon", 2, "Costa Rica"),
    DOP("Dominican Peso", 2, "Dominican Republic"),
    HTG("Haitian Gourde", 2, "Haiti"),
    JMD("Jamaican Dollar", 2, "Jamaica"),
    TTD("Trinidad and Tobago Dollar", 2, "Trinidad and Tobago"),
    BBD("Barbadian Dollar", 2, "Barbados"),
    XCD("East Caribbean Dollar", 2, "Eastern Caribbean"),
    AWG("Aruban Florin", 2, "Aruba"),
    ANG("Netherlands Antillean Guilder", 2, "Netherlands Antilles"),
    SRD("Surinamese Dollar", 2, "Suriname"),
    GYD("Guyanese Dollar", 2, "Guyana"),
    VES("Venezuelan Bolivar", 2, "Venezuela"),
    UYU("Uruguayan Peso", 2, "Uruguay"),
    PYG("Paraguayan Guarani", 0, "Paraguay"),
    BOB("Bolivian Boliviano", 2, "Bolivia"),
    PEN("Peruvian Sol", 2, "Peru"),
    ARS("Argentine Peso", 2, "Argentina"),
    GHS("Ghanaian Cedi", 2, "Ghana"),
    NGN("Nigerian Naira", 2, "Nigeria"),
    KES("Kenyan Shilling", 2, "Kenya"),
    UGX("Ugandan Shilling", 0, "Uganda"),
    TZS("Tanzanian Shilling", 2, "Tanzania"),
    ETB("Ethiopian Birr", 2, "Ethiopia"),
    MAD("Moroccan Dirham", 2, "Morocco"),
    TND("Tunisian Dinar", 3, "Tunisia"),
    DZD("Algerian Dinar", 2, "Algeria"),
    LYD("Libyan Dinar", 3, "Libya"),
    SDG("Sudanese Pound", 2, "Sudan"),
  
    RWF("Rwandan Franc", 0, "Rwanda"),
    BIF("Burundian Franc", 0, "Burundi"),
    DJF("Djiboutian Franc", 0, "Djibouti"),
    SOS("Somali Shilling", 2, "Somalia"),
    ERN("Eritrean Nakfa", 2, "Eritrea"),
    SLL("Sierra Leonean Leone", 2, "Sierra Leone"),
    LRD("Liberian Dollar", 2, "Liberia"),
    GMD("Gambian Dalasi", 2, "Gambia"),
    GNF("Guinean Franc", 0, "Guinea"),
    CDF("Congolese Franc", 2, "Democratic Republic of Congo"),
    AOA("Angolan Kwanza", 2, "Angola"),
    ZMW("Zambian Kwacha", 2, "Zambia"),
    BWP("Botswana Pula", 2, "Botswana"),
    SZL("Swazi Lilangeni", 2, "Eswatini"),
    LSL("Lesotho Loti", 2, "Lesotho"),
    MZN("Mozambican Metical", 2, "Mozambique"),
    MWK("Malawian Kwacha", 2, "Malawi"),
    ZWL("Zimbabwean Dollar", 2, "Zimbabwe"),
    MGA("Malagasy Ariary", 2, "Madagascar"),
    MUR("Mauritian Rupee", 2, "Mauritius"),
    SCR("Seychellois Rupee", 2, "Seychelles"),
    KMF("Comorian Franc", 0, "Comoros"),
    BTC("Bitcoin", 8, "Cryptocurrency"),
    ETH("Ethereum", 18, "Cryptocurrency"),
    LTC("Litecoin", 8, "Cryptocurrency"),
    XRP("Ripple", 6, "Cryptocurrency"),
    BCH("Bitcoin Cash", 8, "Cryptocurrency"),
    DASH("Dash", 8, "Cryptocurrency"),
    XMR("Monero", 12, "Cryptocurrency"),
    ZEC("Zcash", 8, "Cryptocurrency"),
    ADA("Cardano", 6, "Cryptocurrency"),
    DOT("Polkadot", 10, "Cryptocurrency"),
    LINK("Chainlink", 18, "Cryptocurrency"),
    UNI("Uniswap", 18, "Cryptocurrency"),
    DOGE("Dogecoin", 8, "Cryptocurrency"),
    SHIB("Shiba Inu", 18, "Cryptocurrency");
    
    private final String name;
    private final int decimalPlaces;
    private final String country;
    
    Currency(String name, int decimalPlaces, String country) {
        this.name = name;
        this.decimalPlaces = decimalPlaces;
        this.country = country;
    }
    
    public String getName() {
        return name;
    }
    
    public int getDecimalPlaces() {
        return decimalPlaces;
    }
    
    public String getCountry() {
        return country;
    }
    
    public boolean isCryptocurrency() {
        return "Cryptocurrency".equals(country);
    }
    
    public boolean isFiatCurrency() {
        return !isCryptocurrency();
    }
    
    public static Currency[] getFiatCurrencies() {
        return java.util.Arrays.stream(values())
                .filter(Currency::isFiatCurrency)
                .toArray(Currency[]::new);
    }
    
    public static Currency[] getCryptocurrencies() {
        return java.util.Arrays.stream(values())
                .filter(Currency::isCryptocurrency)
                .toArray(Currency[]::new);
    }
}
