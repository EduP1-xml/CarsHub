package carshub.com.br.backend.models.enums.carros;

/**
 * Modelos de carro do CarsHub, cada um ligado a sua Marca (lista FECHADA, como
 * no filtro da OLX). A constante leva o prefixo da marca (VOLKSWAGEN_GOL) para
 * nao haver colisao entre marcas; o rotulo e o nome exibido ("Gol").
 *
 * O banco e o JSON guardam o NOME da constante (ate 30 caracteres, o tamanho
 * da coluna). Espelho no frontend: Frontend/src/utils/catalogoCarro.ts — o
 * teste CatalogoCarroEspelhoTest falha se os dois lados divergirem.
 *
 * Novo modelo: acrescente a constante no bloco da marca (ordem alfabetica) e
 * no espelho. Nunca renomeie nem remova uma constante em uso.
 *
 * OUTRO: modelo fora da lista; vale para QUALQUER marca (inclusive OUTRA).
 */
public enum Modelo {
    // ---------- Acura ----------
    ACURA_INTEGRA("Integra", Marca.ACURA),
    ACURA_LEGEND("Legend", Marca.ACURA),
    ACURA_NSX("NSX", Marca.ACURA),

    // ---------- Agrale ----------
    AGRALE_MARRUA("Marruá", Marca.AGRALE),

    // ---------- Alfa Romeo ----------
    ALFA_ROMEO_145("145", Marca.ALFA_ROMEO),
    ALFA_ROMEO_147("147", Marca.ALFA_ROMEO),
    ALFA_ROMEO_155("155", Marca.ALFA_ROMEO),
    ALFA_ROMEO_156("156", Marca.ALFA_ROMEO),
    ALFA_ROMEO_164("164", Marca.ALFA_ROMEO),
    ALFA_ROMEO_166("166", Marca.ALFA_ROMEO),
    ALFA_ROMEO_2300("2300", Marca.ALFA_ROMEO),
    ALFA_ROMEO_BRERA("Brera", Marca.ALFA_ROMEO),
    ALFA_ROMEO_GIULIA("Giulia", Marca.ALFA_ROMEO),
    ALFA_ROMEO_GIULIETTA("Giulietta", Marca.ALFA_ROMEO),
    ALFA_ROMEO_GTV("GTV", Marca.ALFA_ROMEO),
    ALFA_ROMEO_SPIDER("Spider", Marca.ALFA_ROMEO),
    ALFA_ROMEO_STELVIO("Stelvio", Marca.ALFA_ROMEO),
    ALFA_ROMEO_TONALE("Tonale", Marca.ALFA_ROMEO),

    // ---------- AM General ----------
    AM_GENERAL_HUMMER("Hummer", Marca.AM_GENERAL),

    // ---------- Arrow ----------
    ARROW_2("2", Marca.ARROW),

    // ---------- Asia Motors ----------
    ASIA_MOTORS_AM_825("AM-825", Marca.ASIA_MOTORS),
    ASIA_MOTORS_HI_TOPIC("Hi-Topic", Marca.ASIA_MOTORS),
    ASIA_MOTORS_JIPE("Jipe", Marca.ASIA_MOTORS),
    ASIA_MOTORS_TOPIC("Topic", Marca.ASIA_MOTORS),
    ASIA_MOTORS_TOWNER("Towner", Marca.ASIA_MOTORS),

    // ---------- Aston Martin ----------
    ASTON_MARTIN_DB9("DB9", Marca.ASTON_MARTIN),
    ASTON_MARTIN_DB11("DB11", Marca.ASTON_MARTIN),
    ASTON_MARTIN_DB12("DB12", Marca.ASTON_MARTIN),
    ASTON_MARTIN_DBS("DBS", Marca.ASTON_MARTIN),
    ASTON_MARTIN_DBX("DBX", Marca.ASTON_MARTIN),
    ASTON_MARTIN_DBX707("DBX707", Marca.ASTON_MARTIN),
    ASTON_MARTIN_RAPIDE("Rapide", Marca.ASTON_MARTIN),
    ASTON_MARTIN_VANQUISH("Vanquish", Marca.ASTON_MARTIN),
    ASTON_MARTIN_VANTAGE("Vantage", Marca.ASTON_MARTIN),
    ASTON_MARTIN_VIRAGE("Virage", Marca.ASTON_MARTIN),

    // ---------- Audi ----------
    AUDI_80("80", Marca.AUDI),
    AUDI_100("100", Marca.AUDI),
    AUDI_A1("A1", Marca.AUDI),
    AUDI_A3("A3", Marca.AUDI),
    AUDI_A4("A4", Marca.AUDI),
    AUDI_A5("A5", Marca.AUDI),
    AUDI_A6("A6", Marca.AUDI),
    AUDI_A7("A7", Marca.AUDI),
    AUDI_A8("A8", Marca.AUDI),
    AUDI_ALLROAD("Allroad", Marca.AUDI),
    AUDI_E_TRON("e-tron", Marca.AUDI),
    AUDI_E_TRON_GT("e-tron GT", Marca.AUDI),
    AUDI_Q3("Q3", Marca.AUDI),
    AUDI_Q5("Q5", Marca.AUDI),
    AUDI_Q6_E_TRON("Q6 e-tron", Marca.AUDI),
    AUDI_Q7("Q7", Marca.AUDI),
    AUDI_Q8("Q8", Marca.AUDI),
    AUDI_R8("R8", Marca.AUDI),
    AUDI_RS2("RS2", Marca.AUDI),
    AUDI_RS3("RS3", Marca.AUDI),
    AUDI_RS4("RS4", Marca.AUDI),
    AUDI_RS5("RS5", Marca.AUDI),
    AUDI_RS6("RS6", Marca.AUDI),
    AUDI_RS7("RS7", Marca.AUDI),
    AUDI_RS_Q3("RS Q3", Marca.AUDI),
    AUDI_S3("S3", Marca.AUDI),
    AUDI_S4("S4", Marca.AUDI),
    AUDI_S5("S5", Marca.AUDI),
    AUDI_S6("S6", Marca.AUDI),
    AUDI_S7("S7", Marca.AUDI),
    AUDI_S8("S8", Marca.AUDI),
    AUDI_SQ5("SQ5", Marca.AUDI),
    AUDI_SQ6("SQ6", Marca.AUDI),
    AUDI_SQ8("SQ8", Marca.AUDI),
    AUDI_TT("TT", Marca.AUDI),
    AUDI_TT_RS("TT RS", Marca.AUDI),
    AUDI_TTS("TTS", Marca.AUDI),

    // ---------- Baby ----------
    BABY_BUGGY("Buggy", Marca.BABY),

    // ---------- BAIC ----------
    BAIC_ARCFOX_T1("Arcfox T1", Marca.BAIC),

    // ---------- Bentley ----------
    BENTLEY_BENTAYGA("Bentayga", Marca.BENTLEY),
    BENTLEY_CONTINENTAL_GT("Continental GT", Marca.BENTLEY),
    BENTLEY_FLYING_SPUR("Flying Spur", Marca.BENTLEY),
    BENTLEY_MULSANNE("Mulsanne", Marca.BENTLEY),

    // ---------- BMW ----------
    BMW_I3("i3", Marca.BMW),
    BMW_I4("i4", Marca.BMW),
    BMW_I5("i5", Marca.BMW),
    BMW_I7("i7", Marca.BMW),
    BMW_I8("i8", Marca.BMW),
    BMW_IX("iX", Marca.BMW),
    BMW_IX1("iX1", Marca.BMW),
    BMW_IX3("iX3", Marca.BMW),
    BMW_M1("M1", Marca.BMW),
    BMW_M2("M2", Marca.BMW),
    BMW_M3("M3", Marca.BMW),
    BMW_M4("M4", Marca.BMW),
    BMW_M5("M5", Marca.BMW),
    BMW_M6("M6", Marca.BMW),
    BMW_M8("M8", Marca.BMW),
    BMW_SERIE_1("Série 1", Marca.BMW),
    BMW_SERIE_2("Série 2", Marca.BMW),
    BMW_SERIE_3("Série 3", Marca.BMW),
    BMW_SERIE_4("Série 4", Marca.BMW),
    BMW_SERIE_5("Série 5", Marca.BMW),
    BMW_SERIE_6("Série 6", Marca.BMW),
    BMW_SERIE_7("Série 7", Marca.BMW),
    BMW_SERIE_8("Série 8", Marca.BMW),
    BMW_X1("X1", Marca.BMW),
    BMW_X2("X2", Marca.BMW),
    BMW_X3("X3", Marca.BMW),
    BMW_X4("X4", Marca.BMW),
    BMW_X5("X5", Marca.BMW),
    BMW_X6("X6", Marca.BMW),
    BMW_X7("X7", Marca.BMW),
    BMW_Z3("Z3", Marca.BMW),
    BMW_Z4("Z4", Marca.BMW),
    BMW_Z8("Z8", Marca.BMW),

    // ---------- BRM ----------
    BRM_BUGGY("Buggy", Marca.BRM),

    // ---------- Bugatti ----------
    BUGATTI_CHIRON("Chiron", Marca.BUGATTI),
    BUGATTI_VEYRON("Veyron", Marca.BUGATTI),

    // ---------- Bugre ----------
    BUGRE_BUGGY("Buggy", Marca.BUGRE),

    // ---------- BYD ----------
    BYD_ATTO_2("Atto 2", Marca.BYD),
    BYD_D1("D1", Marca.BYD),
    BYD_DOLPHIN("Dolphin", Marca.BYD),
    BYD_DOLPHIN_MINI("Dolphin Mini", Marca.BYD),
    BYD_ET3("eT3", Marca.BYD),
    BYD_HAN("Han", Marca.BYD),
    BYD_KING("King", Marca.BYD),
    BYD_SEAL("Seal", Marca.BYD),
    BYD_SEALION_7("Sealion 7", Marca.BYD),
    BYD_SHARK("Shark", Marca.BYD),
    BYD_SONG_PLUS("Song Plus", Marca.BYD),
    BYD_SONG_PRO("Song Pro", Marca.BYD),
    BYD_TAN("Tan", Marca.BYD),
    BYD_YUAN_PLUS("Yuan Plus", Marca.BYD),
    BYD_YUAN_PRO("Yuan Pro", Marca.BYD),

    // ---------- CAB Motors ----------
    CAB_MOTORS_STARK("Stark", Marca.CAB_MOTORS),

    // ---------- Cadillac ----------
    CADILLAC_DEVILLE("DeVille", Marca.CADILLAC),
    CADILLAC_ELDORADO("Eldorado", Marca.CADILLAC),
    CADILLAC_ESCALADE("Escalade", Marca.CADILLAC),
    CADILLAC_FLEETWOOD("Fleetwood", Marca.CADILLAC),
    CADILLAC_LYRIQ("Lyriq", Marca.CADILLAC),
    CADILLAC_SEVILLE("Seville", Marca.CADILLAC),
    CADILLAC_VISTIQ("Vistiq", Marca.CADILLAC),

    // ---------- Caoa Chery ----------
    CAOA_CHERY_ARRIZO_5("Arrizo 5", Marca.CAOA_CHERY),
    CAOA_CHERY_ARRIZO_6("Arrizo 6", Marca.CAOA_CHERY),
    CAOA_CHERY_CELER("Celer", Marca.CAOA_CHERY),
    CAOA_CHERY_CIELO("Cielo", Marca.CAOA_CHERY),
    CAOA_CHERY_FACE("Face", Marca.CAOA_CHERY),
    CAOA_CHERY_ICAR("iCar", Marca.CAOA_CHERY),
    CAOA_CHERY_QQ("QQ", Marca.CAOA_CHERY),
    CAOA_CHERY_S_18("S-18", Marca.CAOA_CHERY),
    CAOA_CHERY_TIGGO_2("Tiggo 2", Marca.CAOA_CHERY),
    CAOA_CHERY_TIGGO_3X("Tiggo 3X", Marca.CAOA_CHERY),
    CAOA_CHERY_TIGGO_5X("Tiggo 5X", Marca.CAOA_CHERY),
    CAOA_CHERY_TIGGO_7("Tiggo 7", Marca.CAOA_CHERY),
    CAOA_CHERY_TIGGO_8("Tiggo 8", Marca.CAOA_CHERY),

    // ---------- CBT ----------
    CBT_JAVALI("Javali", Marca.CBT),

    // ---------- Changan ----------
    CHANGAN_AVATR_11("Avatr 11", Marca.CHANGAN),
    CHANGAN_CARGO("Cargo", Marca.CHANGAN),
    CHANGAN_CS55("CS55", Marca.CHANGAN),
    CHANGAN_CS75("CS75", Marca.CHANGAN),
    CHANGAN_FAMILY("Family", Marca.CHANGAN),
    CHANGAN_MINI_STAR("Mini Star", Marca.CHANGAN),
    CHANGAN_UNI_T("Uni-T", Marca.CHANGAN),
    CHANGAN_UTILITY("Utility", Marca.CHANGAN),

    // ---------- Chevrolet ----------
    CHEVROLET_A10("A10", Marca.CHEVROLET),
    CHEVROLET_A20("A20", Marca.CHEVROLET),
    CHEVROLET_AGILE("Agile", Marca.CHEVROLET),
    CHEVROLET_ASTRA("Astra", Marca.CHEVROLET),
    CHEVROLET_BEL_AIR("Bel Air", Marca.CHEVROLET),
    CHEVROLET_BLAZER("Blazer", Marca.CHEVROLET),
    CHEVROLET_BOLT("Bolt", Marca.CHEVROLET),
    CHEVROLET_BONANZA("Bonanza", Marca.CHEVROLET),
    CHEVROLET_BRASINCA("Brasinca", Marca.CHEVROLET),
    CHEVROLET_C10("C10", Marca.CHEVROLET),
    CHEVROLET_C20("C20", Marca.CHEVROLET),
    CHEVROLET_CALIBRA("Calibra", Marca.CHEVROLET),
    CHEVROLET_CAMARO("Camaro", Marca.CHEVROLET),
    CHEVROLET_CAPRICE("Caprice", Marca.CHEVROLET),
    CHEVROLET_CAPTIVA("Captiva", Marca.CHEVROLET),
    CHEVROLET_CARAVAN("Caravan", Marca.CHEVROLET),
    CHEVROLET_CAVALIER("Cavalier", Marca.CHEVROLET),
    CHEVROLET_CELTA("Celta", Marca.CHEVROLET),
    CHEVROLET_CHEVETTE("Chevette", Marca.CHEVROLET),
    CHEVROLET_CHEVY_500("Chevy 500", Marca.CHEVROLET),
    CHEVROLET_CHEYENNE("Cheyenne", Marca.CHEVROLET),
    CHEVROLET_CLASSIC("Classic", Marca.CHEVROLET),
    CHEVROLET_COBALT("Cobalt", Marca.CHEVROLET),
    CHEVROLET_CORSA("Corsa", Marca.CHEVROLET),
    CHEVROLET_CORVETTE("Corvette", Marca.CHEVROLET),
    CHEVROLET_CRUZE("Cruze", Marca.CHEVROLET),
    CHEVROLET_D10("D10", Marca.CHEVROLET),
    CHEVROLET_D20("D20", Marca.CHEVROLET),
    CHEVROLET_EQUINOX("Equinox", Marca.CHEVROLET),
    CHEVROLET_IMPALA("Impala", Marca.CHEVROLET),
    CHEVROLET_IPANEMA("Ipanema", Marca.CHEVROLET),
    CHEVROLET_JOY("Joy", Marca.CHEVROLET),
    CHEVROLET_KADETT("Kadett", Marca.CHEVROLET),
    CHEVROLET_LUMINA("Lumina", Marca.CHEVROLET),
    CHEVROLET_MALIBU("Malibu", Marca.CHEVROLET),
    CHEVROLET_MARAJO("Marajó", Marca.CHEVROLET),
    CHEVROLET_MERIVA("Meriva", Marca.CHEVROLET),
    CHEVROLET_MONTANA("Montana", Marca.CHEVROLET),
    CHEVROLET_MONZA("Monza", Marca.CHEVROLET),
    CHEVROLET_OMEGA("Omega", Marca.CHEVROLET),
    CHEVROLET_ONIX("Onix", Marca.CHEVROLET),
    CHEVROLET_ONIX_PLUS("Onix Plus", Marca.CHEVROLET),
    CHEVROLET_OPALA("Opala", Marca.CHEVROLET),
    CHEVROLET_PRISMA("Prisma", Marca.CHEVROLET),
    CHEVROLET_S10("S10", Marca.CHEVROLET),
    CHEVROLET_SATURN("Saturn", Marca.CHEVROLET),
    CHEVROLET_SIERRA("Sierra", Marca.CHEVROLET),
    CHEVROLET_SILVERADO("Silverado", Marca.CHEVROLET),
    CHEVROLET_SONIC("Sonic", Marca.CHEVROLET),
    CHEVROLET_SONOMA("Sonoma", Marca.CHEVROLET),
    CHEVROLET_SPACEVAN("SpaceVan", Marca.CHEVROLET),
    CHEVROLET_SPARK("Spark", Marca.CHEVROLET),
    CHEVROLET_SPIN("Spin", Marca.CHEVROLET),
    CHEVROLET_SS10("SS10", Marca.CHEVROLET),
    CHEVROLET_SUBURBAN("Suburban", Marca.CHEVROLET),
    CHEVROLET_SUPREMA("Suprema", Marca.CHEVROLET),
    CHEVROLET_SYCLONE("Syclone", Marca.CHEVROLET),
    CHEVROLET_TIGRA("Tigra", Marca.CHEVROLET),
    CHEVROLET_TRACKER("Tracker", Marca.CHEVROLET),
    CHEVROLET_TRAFIC("Trafic", Marca.CHEVROLET),
    CHEVROLET_TRAILBLAZER("Trailblazer", Marca.CHEVROLET),
    CHEVROLET_VECTRA("Vectra", Marca.CHEVROLET),
    CHEVROLET_VERANEIO("Veraneio", Marca.CHEVROLET),
    CHEVROLET_ZAFIRA("Zafira", Marca.CHEVROLET),

    // ---------- Chrysler ----------
    CHRYSLER_300C("300C", Marca.CHRYSLER),
    CHRYSLER_CARAVAN("Caravan", Marca.CHRYSLER),
    CHRYSLER_CIRRUS("Cirrus", Marca.CHRYSLER),
    CHRYSLER_GRAND_CARAVAN("Grand Caravan", Marca.CHRYSLER),
    CHRYSLER_LE_BARON("Le Baron", Marca.CHRYSLER),
    CHRYSLER_NEON("Neon", Marca.CHRYSLER),
    CHRYSLER_PT_CRUISER("PT Cruiser", Marca.CHRYSLER),
    CHRYSLER_SEBRING("Sebring", Marca.CHRYSLER),
    CHRYSLER_STRATUS("Stratus", Marca.CHRYSLER),
    CHRYSLER_TOWN_COUNTRY("Town & Country", Marca.CHRYSLER),
    CHRYSLER_VISION("Vision", Marca.CHRYSLER),

    // ---------- Citroën ----------
    CITROEN_AIRCROSS("Aircross", Marca.CITROEN),
    CITROEN_AX("AX", Marca.CITROEN),
    CITROEN_BASALT("Basalt", Marca.CITROEN),
    CITROEN_BERLINGO("Berlingo", Marca.CITROEN),
    CITROEN_BX("BX", Marca.CITROEN),
    CITROEN_C3("C3", Marca.CITROEN),
    CITROEN_C3_AIRCROSS("C3 Aircross", Marca.CITROEN),
    CITROEN_C3_PICASSO("C3 Picasso", Marca.CITROEN),
    CITROEN_C4("C4", Marca.CITROEN),
    CITROEN_C4_CACTUS("C4 Cactus", Marca.CITROEN),
    CITROEN_C4_LOUNGE("C4 Lounge", Marca.CITROEN),
    CITROEN_C4_PALLAS("C4 Pallas", Marca.CITROEN),
    CITROEN_C4_PICASSO("C4 Picasso", Marca.CITROEN),
    CITROEN_C5("C5", Marca.CITROEN),
    CITROEN_C5_AIRCROSS("C5 Aircross", Marca.CITROEN),
    CITROEN_C6("C6", Marca.CITROEN),
    CITROEN_C8("C8", Marca.CITROEN),
    CITROEN_DS3("DS3", Marca.CITROEN),
    CITROEN_DS4("DS4", Marca.CITROEN),
    CITROEN_DS5("DS5", Marca.CITROEN),
    CITROEN_E_JUMPY("ë-Jumpy", Marca.CITROEN),
    CITROEN_EVASION("Evasion", Marca.CITROEN),
    CITROEN_GRAND_C4_PICASSO("Grand C4 Picasso", Marca.CITROEN),
    CITROEN_JUMPER("Jumper", Marca.CITROEN),
    CITROEN_JUMPY("Jumpy", Marca.CITROEN),
    CITROEN_XANTIA("Xantia", Marca.CITROEN),
    CITROEN_XM("XM", Marca.CITROEN),
    CITROEN_XSARA("Xsara", Marca.CITROEN),
    CITROEN_XSARA_PICASSO("Xsara Picasso", Marca.CITROEN),
    CITROEN_ZX("ZX", Marca.CITROEN),

    // ---------- Cross Lander ----------
    CROSS_LANDER_CL_244("CL-244", Marca.CROSS_LANDER),
    CROSS_LANDER_CL_330("CL-330", Marca.CROSS_LANDER),

    // ---------- D2D Motors ----------
    D2D_MOTORS_BUGGY("Buggy", Marca.D2D_MOTORS),

    // ---------- Daewoo ----------
    DAEWOO_ESPERO("Espero", Marca.DAEWOO),
    DAEWOO_LANOS("Lanos", Marca.DAEWOO),
    DAEWOO_LEGANZA("Leganza", Marca.DAEWOO),
    DAEWOO_NUBIRA("Nubira", Marca.DAEWOO),
    DAEWOO_PRINCE("Prince", Marca.DAEWOO),
    DAEWOO_RACER("Racer", Marca.DAEWOO),
    DAEWOO_SUPER_SALON("Super Salon", Marca.DAEWOO),
    DAEWOO_TICO("Tico", Marca.DAEWOO),

    // ---------- Daihatsu ----------
    DAIHATSU_APPLAUSE("Applause", Marca.DAIHATSU),
    DAIHATSU_CHARADE("Charade", Marca.DAIHATSU),
    DAIHATSU_CUORE("Cuore", Marca.DAIHATSU),
    DAIHATSU_FEROZA("Feroza", Marca.DAIHATSU),
    DAIHATSU_GRAN_MOVE("Gran Move", Marca.DAIHATSU),
    DAIHATSU_MOVE("Move", Marca.DAIHATSU),
    DAIHATSU_TERIOS("Terios", Marca.DAIHATSU),

    // ---------- Denza ----------
    DENZA_B5("B5", Marca.DENZA),
    DENZA_D9("D9", Marca.DENZA),
    DENZA_Z9("Z9", Marca.DENZA),

    // ---------- DFSK ----------
    DFSK_EC31("EC31", Marca.DFSK),
    DFSK_EC35("EC35", Marca.DFSK),

    // ---------- DKW-Vemag ----------
    DKW_VEMAG_BELCAR("Belcar", Marca.DKW_VEMAG),
    DKW_VEMAG_CANDANGO("Candango", Marca.DKW_VEMAG),
    DKW_VEMAG_FISSORE("Fissore", Marca.DKW_VEMAG),
    DKW_VEMAG_VEMAGUET("Vemaguet", Marca.DKW_VEMAG),

    // ---------- Dodge ----------
    DODGE_AVENGER("Avenger", Marca.DODGE),
    DODGE_CHALLENGER("Challenger", Marca.DODGE),
    DODGE_CHARGER("Charger", Marca.DODGE),
    DODGE_DAKOTA("Dakota", Marca.DODGE),
    DODGE_DART("Dart", Marca.DODGE),
    DODGE_DURANGO("Durango", Marca.DODGE),
    DODGE_INTREPID("Intrepid", Marca.DODGE),
    DODGE_JOURNEY("Journey", Marca.DODGE),
    DODGE_MAGNUM("Magnum", Marca.DODGE),
    DODGE_POLARA("Polara", Marca.DODGE),
    DODGE_RAM("Ram", Marca.DODGE),
    DODGE_STEALTH("Stealth", Marca.DODGE),
    DODGE_VIPER("Viper", Marca.DODGE),

    // ---------- Effa ----------
    EFFA_K01("K01", Marca.EFFA),
    EFFA_K02("K02", Marca.EFFA),
    EFFA_M_100("M-100", Marca.EFFA),
    EFFA_PLUTUS("Plutus", Marca.EFFA),
    EFFA_START("Start", Marca.EFFA),
    EFFA_ULC("ULC", Marca.EFFA),
    EFFA_V21("V21", Marca.EFFA),
    EFFA_V22("V22", Marca.EFFA),
    EFFA_V25("V25", Marca.EFFA),

    // ---------- Engesa ----------
    ENGESA_ENGESA_4X4("Engesa 4x4", Marca.ENGESA),

    // ---------- Envemo ----------
    ENVEMO_CAMPER("Camper", Marca.ENVEMO),
    ENVEMO_MASTER("Master", Marca.ENVEMO),

    // ---------- Ferrari ----------
    FERRARI_12CILINDRI("12Cilindri", Marca.FERRARI),
    FERRARI_296_GTB("296 GTB", Marca.FERRARI),
    FERRARI_348("348", Marca.FERRARI),
    FERRARI_360("360", Marca.FERRARI),
    FERRARI_456("456", Marca.FERRARI),
    FERRARI_458("458", Marca.FERRARI),
    FERRARI_488("488", Marca.FERRARI),
    FERRARI_550("550", Marca.FERRARI),
    FERRARI_575M("575M", Marca.FERRARI),
    FERRARI_599("599", Marca.FERRARI),
    FERRARI_612("612", Marca.FERRARI),
    FERRARI_812("812", Marca.FERRARI),
    FERRARI_849_TESTAROSSA("849 Testarossa", Marca.FERRARI),
    FERRARI_AMALFI("Amalfi", Marca.FERRARI),
    FERRARI_CALIFORNIA("California", Marca.FERRARI),
    FERRARI_F8("F8", Marca.FERRARI),
    FERRARI_F12("F12", Marca.FERRARI),
    FERRARI_F40("F40", Marca.FERRARI),
    FERRARI_F355("F355", Marca.FERRARI),
    FERRARI_F430("F430", Marca.FERRARI),
    FERRARI_FF("FF", Marca.FERRARI),
    FERRARI_GTC4LUSSO("GTC4Lusso", Marca.FERRARI),
    FERRARI_PORTOFINO("Portofino", Marca.FERRARI),
    FERRARI_PUROSANGUE("Purosangue", Marca.FERRARI),
    FERRARI_ROMA("Roma", Marca.FERRARI),
    FERRARI_SF90("SF90", Marca.FERRARI),
    FERRARI_TESTAROSSA("Testarossa", Marca.FERRARI),

    // ---------- Fever ----------
    FEVER_NEXTEM("Nextem", Marca.FEVER),

    // ---------- Fiat ----------
    FIAT_147("147", Marca.FIAT),
    FIAT_500("500", Marca.FIAT),
    FIAT_500E("500e", Marca.FIAT),
    FIAT_ARGO("Argo", Marca.FIAT),
    FIAT_BRAVA("Brava", Marca.FIAT),
    FIAT_BRAVO("Bravo", Marca.FIAT),
    FIAT_CINQUECENTO("Cinquecento", Marca.FIAT),
    FIAT_COUPE("Coupé", Marca.FIAT),
    FIAT_CRONOS("Cronos", Marca.FIAT),
    FIAT_DOBLO("Doblò", Marca.FIAT),
    FIAT_DUCATO("Ducato", Marca.FIAT),
    FIAT_DUNA("Duna", Marca.FIAT),
    FIAT_E_SCUDO("E-Scudo", Marca.FIAT),
    FIAT_ELBA("Elba", Marca.FIAT),
    FIAT_FASTBACK("Fastback", Marca.FIAT),
    FIAT_FIORINO("Fiorino", Marca.FIAT),
    FIAT_FREEMONT("Freemont", Marca.FIAT),
    FIAT_GRAND_SIENA("Grand Siena", Marca.FIAT),
    FIAT_IDEA("Idea", Marca.FIAT),
    FIAT_LINEA("Linea", Marca.FIAT),
    FIAT_MAREA("Marea", Marca.FIAT),
    FIAT_MOBI("Mobi", Marca.FIAT),
    FIAT_OGGI("Oggi", Marca.FIAT),
    FIAT_PALIO("Palio", Marca.FIAT),
    FIAT_PALIO_WEEKEND("Palio Weekend", Marca.FIAT),
    FIAT_PANORAMA("Panorama", Marca.FIAT),
    FIAT_PREMIO("Prêmio", Marca.FIAT),
    FIAT_PULSE("Pulse", Marca.FIAT),
    FIAT_PUNTO("Punto", Marca.FIAT),
    FIAT_SCUDO("Scudo", Marca.FIAT),
    FIAT_SIENA("Siena", Marca.FIAT),
    FIAT_SPAZIO("Spazio", Marca.FIAT),
    FIAT_STILO("Stilo", Marca.FIAT),
    FIAT_STRADA("Strada", Marca.FIAT),
    FIAT_TEMPRA("Tempra", Marca.FIAT),
    FIAT_TIPO("Tipo", Marca.FIAT),
    FIAT_TITANO("Titano", Marca.FIAT),
    FIAT_TORO("Toro", Marca.FIAT),
    FIAT_UNO("Uno", Marca.FIAT),

    // ---------- Fibravan ----------
    FIBRAVAN_BUGGY("Buggy", Marca.FIBRAVAN),

    // ---------- Ford ----------
    FORD_AEROSTAR("Aerostar", Marca.FORD),
    FORD_ASPIRE("Aspire", Marca.FORD),
    FORD_BELINA("Belina", Marca.FORD),
    FORD_BRONCO("Bronco", Marca.FORD),
    FORD_BRONCO_SPORT("Bronco Sport", Marca.FORD),
    FORD_CLUB_WAGON("Club Wagon", Marca.FORD),
    FORD_CONTOUR("Contour", Marca.FORD),
    FORD_CORCEL("Corcel", Marca.FORD),
    FORD_CORCEL_II("Corcel II", Marca.FORD),
    FORD_COURIER("Courier", Marca.FORD),
    FORD_CROWN_VICTORIA("Crown Victoria", Marca.FORD),
    FORD_DEL_REY("Del Rey", Marca.FORD),
    FORD_E_TRANSIT("E-Transit", Marca.FORD),
    FORD_ECOSPORT("EcoSport", Marca.FORD),
    FORD_EDGE("Edge", Marca.FORD),
    FORD_ESCORT("Escort", Marca.FORD),
    FORD_EXPEDITION("Expedition", Marca.FORD),
    FORD_EXPLORER("Explorer", Marca.FORD),
    FORD_F_100("F-100", Marca.FORD),
    FORD_F_150("F-150", Marca.FORD),
    FORD_F_250("F-250", Marca.FORD),
    FORD_F_1000("F-1000", Marca.FORD),
    FORD_FIESTA("Fiesta", Marca.FORD),
    FORD_FOCUS("Focus", Marca.FORD),
    FORD_FURGLAINE("Furglaine", Marca.FORD),
    FORD_FUSION("Fusion", Marca.FORD),
    FORD_GALAXIE("Galaxie", Marca.FORD),
    FORD_IBIZA("Ibiza", Marca.FORD),
    FORD_KA("Ka", Marca.FORD),
    FORD_LANDAU("Landau", Marca.FORD),
    FORD_MAVERICK("Maverick", Marca.FORD),
    FORD_MODELO_A("Modelo A", Marca.FORD),
    FORD_MODELO_T("Modelo T", Marca.FORD),
    FORD_MONDEO("Mondeo", Marca.FORD),
    FORD_MUSTANG("Mustang", Marca.FORD),
    FORD_MUSTANG_MACH_E("Mustang Mach-E", Marca.FORD),
    FORD_PAMPA("Pampa", Marca.FORD),
    FORD_PROBE("Probe", Marca.FORD),
    FORD_RANGER("Ranger", Marca.FORD),
    FORD_ROYALE("Royale", Marca.FORD),
    FORD_TAURUS("Taurus", Marca.FORD),
    FORD_TERRITORY("Territory", Marca.FORD),
    FORD_THUNDERBIRD("Thunderbird", Marca.FORD),
    FORD_TRANSIT("Transit", Marca.FORD),
    FORD_VERONA("Verona", Marca.FORD),
    FORD_VERSAILLES("Versailles", Marca.FORD),
    FORD_WINDSTAR("Windstar", Marca.FORD),

    // ---------- Foton ----------
    FOTON_AUMARK("Aumark", Marca.FOTON),
    FOTON_ETOANO("eToano", Marca.FOTON),
    FOTON_EVIEW("eView", Marca.FOTON),
    FOTON_EWONDER("eWonder", Marca.FOTON),
    FOTON_MINITRUCK("Minitruck", Marca.FOTON),
    FOTON_TUNLAND("Tunland", Marca.FOTON),
    FOTON_WONDER("Wonder", Marca.FOTON),

    // ---------- Fyber ----------
    FYBER_BUGGY("Buggy", Marca.FYBER),

    // ---------- GAC ----------
    GAC_AION("Aion", Marca.GAC),
    GAC_GS3("GS3", Marca.GAC),
    GAC_GS4("GS4", Marca.GAC),
    GAC_GS9("GS9", Marca.GAC),
    GAC_HYPTEC("Hyptec", Marca.GAC),

    // ---------- Geely ----------
    GEELY_EC7("EC7", Marca.GEELY),
    GEELY_EX2("EX2", Marca.GEELY),
    GEELY_EX5("EX5", Marca.GEELY),
    GEELY_GC2("GC2", Marca.GEELY),

    // ---------- Gurgel ----------
    GURGEL_BR_800("BR-800", Marca.GURGEL),
    GURGEL_CARAJAS("Carajás", Marca.GURGEL),
    GURGEL_ITAIPU("Itaipu", Marca.GURGEL),
    GURGEL_SUPERMINI("Supermini", Marca.GURGEL),
    GURGEL_X_12("X-12", Marca.GURGEL),
    GURGEL_X_15("X-15", Marca.GURGEL),
    GURGEL_XAVANTE("Xavante", Marca.GURGEL),

    // ---------- GWM ----------
    GWM_HAVAL_H6("Haval H6", Marca.GWM),
    GWM_HAVAL_H9("Haval H9", Marca.GWM),
    GWM_HAVAL_JOLION("Haval Jolion", Marca.GWM),
    GWM_HOVER("Hover", Marca.GWM),
    GWM_ORA_03("Ora 03", Marca.GWM),
    GWM_POER("Poer", Marca.GWM),
    GWM_TANK_300("Tank 300", Marca.GWM),
    GWM_WEY("Wey", Marca.GWM),

    // ---------- Hafei ----------
    HAFEI_TOWNER("Towner", Marca.HAFEI),

    // ---------- Hitech Electric ----------
    HITECH_ELECTRIC_DELIVERY("Delivery", Marca.HITECH_ELECTRIC),
    HITECH_ELECTRIC_E_WORK("E-Work", Marca.HITECH_ELECTRIC),
    HITECH_ELECTRIC_E_CO("e.co", Marca.HITECH_ELECTRIC),
    HITECH_ELECTRIC_E_CO_CARGO("e.co Cargo", Marca.HITECH_ELECTRIC),
    HITECH_ELECTRIC_E_CO_TRUCK("e.co Truck", Marca.HITECH_ELECTRIC),

    // ---------- Honda ----------
    HONDA_ACCORD("Accord", Marca.HONDA),
    HONDA_CITY("City", Marca.HONDA),
    HONDA_CIVIC("Civic", Marca.HONDA),
    HONDA_CR_V("CR-V", Marca.HONDA),
    HONDA_FIT("Fit", Marca.HONDA),
    HONDA_HR_V("HR-V", Marca.HONDA),
    HONDA_INTEGRA("Integra", Marca.HONDA),
    HONDA_NSX("NSX", Marca.HONDA),
    HONDA_ODYSSEY("Odyssey", Marca.HONDA),
    HONDA_PASSPORT("Passport", Marca.HONDA),
    HONDA_PRELUDE("Prelude", Marca.HONDA),
    HONDA_S2000("S2000", Marca.HONDA),
    HONDA_WR_V("WR-V", Marca.HONDA),
    HONDA_ZR_V("ZR-V", Marca.HONDA),

    // ---------- Hyundai ----------
    HYUNDAI_ACCENT("Accent", Marca.HYUNDAI),
    HYUNDAI_ATOS("Atos", Marca.HYUNDAI),
    HYUNDAI_AZERA("Azera", Marca.HYUNDAI),
    HYUNDAI_COUPE("Coupe", Marca.HYUNDAI),
    HYUNDAI_CRETA("Creta", Marca.HYUNDAI),
    HYUNDAI_ELANTRA("Elantra", Marca.HYUNDAI),
    HYUNDAI_EQUUS("Equus", Marca.HYUNDAI),
    HYUNDAI_EXCEL("Excel", Marca.HYUNDAI),
    HYUNDAI_GALLOPER("Galloper", Marca.HYUNDAI),
    HYUNDAI_GENESIS("Genesis", Marca.HYUNDAI),
    HYUNDAI_GRAND_SANTA_FE("Grand Santa Fe", Marca.HYUNDAI),
    HYUNDAI_H1("H1", Marca.HYUNDAI),
    HYUNDAI_H100("H100", Marca.HYUNDAI),
    HYUNDAI_HB20("HB20", Marca.HYUNDAI),
    HYUNDAI_HB20S("HB20S", Marca.HYUNDAI),
    HYUNDAI_HB20X("HB20X", Marca.HYUNDAI),
    HYUNDAI_HR("HR", Marca.HYUNDAI),
    HYUNDAI_I20("i20", Marca.HYUNDAI),
    HYUNDAI_I30("i30", Marca.HYUNDAI),
    HYUNDAI_IONIQ("Ioniq", Marca.HYUNDAI),
    HYUNDAI_IONIQ_5("Ioniq 5", Marca.HYUNDAI),
    HYUNDAI_IX35("ix35", Marca.HYUNDAI),
    HYUNDAI_KONA("Kona", Marca.HYUNDAI),
    HYUNDAI_MATRIX("Matrix", Marca.HYUNDAI),
    HYUNDAI_PALISADE("Palisade", Marca.HYUNDAI),
    HYUNDAI_PORTER("Porter", Marca.HYUNDAI),
    HYUNDAI_SANTA_FE("Santa Fe", Marca.HYUNDAI),
    HYUNDAI_SCOUPE("Scoupe", Marca.HYUNDAI),
    HYUNDAI_SONATA("Sonata", Marca.HYUNDAI),
    HYUNDAI_TERRACAN("Terracan", Marca.HYUNDAI),
    HYUNDAI_TRAJET("Trajet", Marca.HYUNDAI),
    HYUNDAI_TUCSON("Tucson", Marca.HYUNDAI),
    HYUNDAI_VELOSTER("Veloster", Marca.HYUNDAI),
    HYUNDAI_VERA_CRUZ("Vera Cruz", Marca.HYUNDAI),

    // ---------- Isuzu ----------
    ISUZU_AMIGO("Amigo", Marca.ISUZU),
    ISUZU_HOMBRE("Hombre", Marca.ISUZU),
    ISUZU_RODEO("Rodeo", Marca.ISUZU),

    // ---------- Iveco ----------
    IVECO_DAILY("Daily", Marca.IVECO),

    // ---------- JAC ----------
    JAC_E_J7("E-J7", Marca.JAC),
    JAC_E_JS1("E-JS1", Marca.JAC),
    JAC_E_JS4("E-JS4", Marca.JAC),
    JAC_E_JT3_5("E-JT3.5", Marca.JAC),
    JAC_E_JV5_5("E-JV5.5", Marca.JAC),
    JAC_E_JV7L("E-JV7L", Marca.JAC),
    JAC_E_JV12("E-JV12", Marca.JAC),
    JAC_HUNTER("Hunter", Marca.JAC),
    JAC_IEV("iEV", Marca.JAC),
    JAC_J2("J2", Marca.JAC),
    JAC_J3("J3", Marca.JAC),
    JAC_J5("J5", Marca.JAC),
    JAC_J6("J6", Marca.JAC),
    JAC_T5("T5", Marca.JAC),
    JAC_T6("T6", Marca.JAC),
    JAC_T8("T8", Marca.JAC),
    JAC_T40("T40", Marca.JAC),
    JAC_T50("T50", Marca.JAC),
    JAC_T60("T60", Marca.JAC),
    JAC_T80("T80", Marca.JAC),
    JAC_V260("V260", Marca.JAC),

    // ---------- Jaecoo ----------
    JAECOO_5("5", Marca.JAECOO),
    JAECOO_7("7", Marca.JAECOO),

    // ---------- Jaguar ----------
    JAGUAR_DAIMLER("Daimler", Marca.JAGUAR),
    JAGUAR_E_PACE("E-Pace", Marca.JAGUAR),
    JAGUAR_E_TYPE("E-Type", Marca.JAGUAR),
    JAGUAR_F_PACE("F-Pace", Marca.JAGUAR),
    JAGUAR_F_TYPE("F-Type", Marca.JAGUAR),
    JAGUAR_I_PACE("I-Pace", Marca.JAGUAR),
    JAGUAR_S_TYPE("S-Type", Marca.JAGUAR),
    JAGUAR_X_TYPE("X-Type", Marca.JAGUAR),
    JAGUAR_XE("XE", Marca.JAGUAR),
    JAGUAR_XF("XF", Marca.JAGUAR),
    JAGUAR_XFR("XFR", Marca.JAGUAR),
    JAGUAR_XJ("XJ", Marca.JAGUAR),
    JAGUAR_XJR("XJR", Marca.JAGUAR),
    JAGUAR_XJS("XJS", Marca.JAGUAR),
    JAGUAR_XK("XK", Marca.JAGUAR),
    JAGUAR_XKR("XKR", Marca.JAGUAR),

    // ---------- Jeep ----------
    JEEP_AVENGER("Avenger", Marca.JEEP),
    JEEP_CHEROKEE("Cherokee", Marca.JEEP),
    JEEP_COMMANDER("Commander", Marca.JEEP),
    JEEP_COMPASS("Compass", Marca.JEEP),
    JEEP_GLADIATOR("Gladiator", Marca.JEEP),
    JEEP_GRAND_CHEROKEE("Grand Cherokee", Marca.JEEP),
    JEEP_RENEGADE("Renegade", Marca.JEEP),
    JEEP_WRANGLER("Wrangler", Marca.JEEP),

    // ---------- Jetour ----------
    JETOUR_S06("S06", Marca.JETOUR),
    JETOUR_S08("S08", Marca.JETOUR),
    JETOUR_T1("T1", Marca.JETOUR),
    JETOUR_T2("T2", Marca.JETOUR),

    // ---------- Jinbei ----------
    JINBEI_TOPIC("Topic", Marca.JINBEI),
    JINBEI_VKN("VKN", Marca.JINBEI),

    // ---------- JPX ----------
    JPX_JIPE("Jipe", Marca.JPX),
    JPX_PICAPE("Picape", Marca.JPX),

    // ---------- Kia ----------
    KIA_BESTA("Besta", Marca.KIA),
    KIA_BONGO("Bongo", Marca.KIA),
    KIA_CADENZA("Cadenza", Marca.KIA),
    KIA_CARENS("Carens", Marca.KIA),
    KIA_CARNIVAL("Carnival", Marca.KIA),
    KIA_CERATO("Cerato", Marca.KIA),
    KIA_CERES("Ceres", Marca.KIA),
    KIA_CLARUS("Clarus", Marca.KIA),
    KIA_EV5("EV5", Marca.KIA),
    KIA_EV9("EV9", Marca.KIA),
    KIA_GRAND_CARNIVAL("Grand Carnival", Marca.KIA),
    KIA_MAGENTIS("Magentis", Marca.KIA),
    KIA_MOHAVE("Mohave", Marca.KIA),
    KIA_NIRO("Niro", Marca.KIA),
    KIA_OPIRUS("Opirus", Marca.KIA),
    KIA_OPTIMA("Optima", Marca.KIA),
    KIA_PICANTO("Picanto", Marca.KIA),
    KIA_QUORIS("Quoris", Marca.KIA),
    KIA_RIO("Rio", Marca.KIA),
    KIA_SEPHIA("Sephia", Marca.KIA),
    KIA_SHUMA("Shuma", Marca.KIA),
    KIA_SORENTO("Sorento", Marca.KIA),
    KIA_SOUL("Soul", Marca.KIA),
    KIA_SPORTAGE("Sportage", Marca.KIA),
    KIA_STINGER("Stinger", Marca.KIA),
    KIA_STONIC("Stonic", Marca.KIA),
    KIA_TASMAN("Tasman", Marca.KIA),

    // ---------- Lada ----------
    LADA_LAIKA("Laika", Marca.LADA),
    LADA_NIVA("Niva", Marca.LADA),
    LADA_SAMARA("Samara", Marca.LADA),

    // ---------- Lamborghini ----------
    LAMBORGHINI_AVENTADOR("Aventador", Marca.LAMBORGHINI),
    LAMBORGHINI_COUNTACH("Countach", Marca.LAMBORGHINI),
    LAMBORGHINI_DIABLO("Diablo", Marca.LAMBORGHINI),
    LAMBORGHINI_GALLARDO("Gallardo", Marca.LAMBORGHINI),
    LAMBORGHINI_HURACAN("Huracán", Marca.LAMBORGHINI),
    LAMBORGHINI_MURCIELAGO("Murciélago", Marca.LAMBORGHINI),
    LAMBORGHINI_REVUELTO("Revuelto", Marca.LAMBORGHINI),
    LAMBORGHINI_TEMERARIO("Temerario", Marca.LAMBORGHINI),
    LAMBORGHINI_URUS("Urus", Marca.LAMBORGHINI),

    // ---------- Land Rover ----------
    LAND_ROVER_DEFENDER("Defender", Marca.LAND_ROVER),
    LAND_ROVER_DISCOVERY("Discovery", Marca.LAND_ROVER),
    LAND_ROVER_DISCOVERY_SPORT("Discovery Sport", Marca.LAND_ROVER),
    LAND_ROVER_FREELANDER("Freelander", Marca.LAND_ROVER),
    LAND_ROVER_RANGE_ROVER("Range Rover", Marca.LAND_ROVER),
    LAND_ROVER_RANGE_ROVER_EVOQUE("Range Rover Evoque", Marca.LAND_ROVER),
    LAND_ROVER_RANGE_ROVER_SPORT("Range Rover Sport", Marca.LAND_ROVER),
    LAND_ROVER_RANGE_ROVER_VELAR("Range Rover Velar", Marca.LAND_ROVER),

    // ---------- Leapmotor ----------
    LEAPMOTOR_B10("B10", Marca.LEAPMOTOR),
    LEAPMOTOR_C10("C10", Marca.LEAPMOTOR),

    // ---------- Lexus ----------
    LEXUS_CT("CT", Marca.LEXUS),
    LEXUS_ES("ES", Marca.LEXUS),
    LEXUS_GS("GS", Marca.LEXUS),
    LEXUS_IS("IS", Marca.LEXUS),
    LEXUS_LC("LC", Marca.LEXUS),
    LEXUS_LS("LS", Marca.LEXUS),
    LEXUS_NX("NX", Marca.LEXUS),
    LEXUS_RX("RX", Marca.LEXUS),
    LEXUS_RZ("RZ", Marca.LEXUS),
    LEXUS_SC("SC", Marca.LEXUS),
    LEXUS_UX("UX", Marca.LEXUS),

    // ---------- Lifan ----------
    LIFAN_320("320", Marca.LIFAN),
    LIFAN_530("530", Marca.LIFAN),
    LIFAN_620("620", Marca.LIFAN),
    LIFAN_FOISON("Foison", Marca.LIFAN),
    LIFAN_X60("X60", Marca.LIFAN),
    LIFAN_X80("X80", Marca.LIFAN),

    // ---------- Lobini ----------
    LOBINI_H1("H1", Marca.LOBINI),

    // ---------- Lotus ----------
    LOTUS_ELAN("Elan", Marca.LOTUS),
    LOTUS_ELISE("Elise", Marca.LOTUS),
    LOTUS_EMIRA("Emira", Marca.LOTUS),
    LOTUS_ESPRIT("Esprit", Marca.LOTUS),
    LOTUS_EVORA("Evora", Marca.LOTUS),
    LOTUS_EXIGE("Exige", Marca.LOTUS),

    // ---------- Mahindra ----------
    MAHINDRA_PIK_UP("Pik-Up", Marca.MAHINDRA),
    MAHINDRA_SCORPIO("Scorpio", Marca.MAHINDRA),
    MAHINDRA_SUV("SUV", Marca.MAHINDRA),

    // ---------- Maserati ----------
    MASERATI_222("222", Marca.MASERATI),
    MASERATI_228("228", Marca.MASERATI),
    MASERATI_430("430", Marca.MASERATI),
    MASERATI_3200_GT("3200 GT", Marca.MASERATI),
    MASERATI_COUPE("Coupé", Marca.MASERATI),
    MASERATI_GHIBLI("Ghibli", Marca.MASERATI),
    MASERATI_GRANCABRIO("GranCabrio", Marca.MASERATI),
    MASERATI_GRANSPORT("GranSport", Marca.MASERATI),
    MASERATI_GRANTURISMO("GranTurismo", Marca.MASERATI),
    MASERATI_GRECALE("Grecale", Marca.MASERATI),
    MASERATI_LEVANTE("Levante", Marca.MASERATI),
    MASERATI_MC20("MC20", Marca.MASERATI),
    MASERATI_QUATTROPORTE("Quattroporte", Marca.MASERATI),
    MASERATI_SHAMAL("Shamal", Marca.MASERATI),
    MASERATI_SPYDER("Spyder", Marca.MASERATI),

    // ---------- Matra ----------
    MATRA_PICK_UP("Pick-Up", Marca.MATRA),

    // ---------- Mazda ----------
    MAZDA_323("323", Marca.MAZDA),
    MAZDA_626("626", Marca.MAZDA),
    MAZDA_929("929", Marca.MAZDA),
    MAZDA_B2200("B2200", Marca.MAZDA),
    MAZDA_B2500("B2500", Marca.MAZDA),
    MAZDA_CX_5("CX-5", Marca.MAZDA),
    MAZDA_MAZDA3("Mazda3", Marca.MAZDA),
    MAZDA_MILLENIA("Millenia", Marca.MAZDA),
    MAZDA_MPV("MPV", Marca.MAZDA),
    MAZDA_MX_3("MX-3", Marca.MAZDA),
    MAZDA_MX_5("MX-5", Marca.MAZDA),
    MAZDA_NAVAJO("Navajo", Marca.MAZDA),
    MAZDA_PROTEGE("Protegé", Marca.MAZDA),
    MAZDA_RX_7("RX-7", Marca.MAZDA),
    MAZDA_RX_8("RX-8", Marca.MAZDA),

    // ---------- McLaren ----------
    MCLAREN_540C("540C", Marca.MCLAREN),
    MCLAREN_570S("570S", Marca.MCLAREN),
    MCLAREN_600LT("600LT", Marca.MCLAREN),
    MCLAREN_720S("720S", Marca.MCLAREN),
    MCLAREN_750S("750S", Marca.MCLAREN),
    MCLAREN_765LT("765LT", Marca.MCLAREN),
    MCLAREN_ARTURA("Artura", Marca.MCLAREN),
    MCLAREN_GT("GT", Marca.MCLAREN),
    MCLAREN_GTS("GTS", Marca.MCLAREN),
    MCLAREN_P1("P1", Marca.MCLAREN),
    MCLAREN_SENNA("Senna", Marca.MCLAREN),

    // ---------- Mercedes-Benz ----------
    MERCEDES_BENZ_180D("180D", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_190E("190E", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_230E("230E", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_260E("260E", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_300_SL("300 SL", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_300D("300D", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_300E("300E", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_300SE("300SE", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_300TE("300TE", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_500E("500E", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_500SEC("500SEC", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_500SEL("500SEL", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_560SEL("560SEL", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_AMG_GT("AMG GT", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_A("Classe A", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_B("Classe B", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_C("Classe C", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_CL("Classe CL", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_CLA("Classe CLA", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_CLK("Classe CLK", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_CLS("Classe CLS", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_E("Classe E", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_G("Classe G", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_GL("Classe GL", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_GLA("Classe GLA", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_GLB("Classe GLB", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_GLC("Classe GLC", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_GLE("Classe GLE", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_GLK("Classe GLK", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_GLS("Classe GLS", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_ML("Classe ML", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_R("Classe R", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_S("Classe S", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_SL("Classe SL", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLASSE_SLK("Classe SLK", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_CLC("CLC", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_EQA("EQA", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_EQB("EQB", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_EQC("EQC", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_EQE("EQE", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_EQS("EQS", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_ESPRINTER("eSprinter", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_SLC("SLC", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_SLS_AMG("SLS AMG", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_SPRINTER("Sprinter", Marca.MERCEDES_BENZ),
    MERCEDES_BENZ_VITO("Vito", Marca.MERCEDES_BENZ),

    // ---------- Mercury ----------
    MERCURY_MYSTIQUE("Mystique", Marca.MERCURY),
    MERCURY_SABLE("Sable", Marca.MERCURY),

    // ---------- MG ----------
    MG_4("4", Marca.MG),
    MG_550("550", Marca.MG),
    MG_CYBERSTER("Cyberster", Marca.MG),
    MG_IM6("IM6", Marca.MG),
    MG_MG6("MG6", Marca.MG),
    MG_S5("S5", Marca.MG),

    // ---------- Mini ----------
    MINI_ACEMAN("Aceman", Marca.MINI),
    MINI_CABRIO("Cabrio", Marca.MINI),
    MINI_CLUBMAN("Clubman", Marca.MINI),
    MINI_COOPER("Cooper", Marca.MINI),
    MINI_COUNTRYMAN("Countryman", Marca.MINI),
    MINI_ONE("One", Marca.MINI),
    MINI_PACEMAN("Paceman", Marca.MINI),

    // ---------- Mitsubishi ----------
    MITSUBISHI_3000GT("3000GT", Marca.MITSUBISHI),
    MITSUBISHI_AIRTREK("Airtrek", Marca.MITSUBISHI),
    MITSUBISHI_ASX("ASX", Marca.MITSUBISHI),
    MITSUBISHI_COLT("Colt", Marca.MITSUBISHI),
    MITSUBISHI_DIAMANTE("Diamante", Marca.MITSUBISHI),
    MITSUBISHI_ECLIPSE("Eclipse", Marca.MITSUBISHI),
    MITSUBISHI_ECLIPSE_CROSS("Eclipse Cross", Marca.MITSUBISHI),
    MITSUBISHI_EXPO("Expo", Marca.MITSUBISHI),
    MITSUBISHI_GALANT("Galant", Marca.MITSUBISHI),
    MITSUBISHI_GRANDIS("Grandis", Marca.MITSUBISHI),
    MITSUBISHI_L200("L200", Marca.MITSUBISHI),
    MITSUBISHI_L300("L300", Marca.MITSUBISHI),
    MITSUBISHI_LANCER("Lancer", Marca.MITSUBISHI),
    MITSUBISHI_MIRAGE("Mirage", Marca.MITSUBISHI),
    MITSUBISHI_MONTERO("Montero", Marca.MITSUBISHI),
    MITSUBISHI_OUTLANDER("Outlander", Marca.MITSUBISHI),
    MITSUBISHI_PAJERO("Pajero", Marca.MITSUBISHI),
    MITSUBISHI_PAJERO_DAKAR("Pajero Dakar", Marca.MITSUBISHI),
    MITSUBISHI_PAJERO_FULL("Pajero Full", Marca.MITSUBISHI),
    MITSUBISHI_PAJERO_SPORT("Pajero Sport", Marca.MITSUBISHI),
    MITSUBISHI_PAJERO_TR4("Pajero TR4", Marca.MITSUBISHI),
    MITSUBISHI_SPACE_WAGON("Space Wagon", Marca.MITSUBISHI),
    MITSUBISHI_TRITON("Triton", Marca.MITSUBISHI),

    // ---------- Miura ----------
    MIURA_KABRIO("Kabrio", Marca.MIURA),
    MIURA_SAGA("Saga", Marca.MIURA),
    MIURA_SPORT("Sport", Marca.MIURA),
    MIURA_TARGA("Targa", Marca.MIURA),
    MIURA_X8("X8", Marca.MIURA),

    // ---------- Neta ----------
    NETA_AYA("Aya", Marca.NETA),
    NETA_X("X", Marca.NETA),

    // ---------- Nissan ----------
    NISSAN_240SX("240SX", Marca.NISSAN),
    NISSAN_300ZX("300ZX", Marca.NISSAN),
    NISSAN_350Z("350Z", Marca.NISSAN),
    NISSAN_370Z("370Z", Marca.NISSAN),
    NISSAN_ALTIMA("Altima", Marca.NISSAN),
    NISSAN_D_21("D-21", Marca.NISSAN),
    NISSAN_FRONTIER("Frontier", Marca.NISSAN),
    NISSAN_GT_R("GT-R", Marca.NISSAN),
    NISSAN_KAIT("Kait", Marca.NISSAN),
    NISSAN_KICKS("Kicks", Marca.NISSAN),
    NISSAN_KING_CAB("King Cab", Marca.NISSAN),
    NISSAN_LEAF("Leaf", Marca.NISSAN),
    NISSAN_LIVINA("Livina", Marca.NISSAN),
    NISSAN_MARCH("March", Marca.NISSAN),
    NISSAN_MAXIMA("Maxima", Marca.NISSAN),
    NISSAN_MICRA("Micra", Marca.NISSAN),
    NISSAN_MURANO("Murano", Marca.NISSAN),
    NISSAN_NX("NX", Marca.NISSAN),
    NISSAN_PATHFINDER("Pathfinder", Marca.NISSAN),
    NISSAN_PATROL("Patrol", Marca.NISSAN),
    NISSAN_PRIMERA("Primera", Marca.NISSAN),
    NISSAN_QUEST("Quest", Marca.NISSAN),
    NISSAN_SENTRA("Sentra", Marca.NISSAN),
    NISSAN_SILVIA("Silvia", Marca.NISSAN),
    NISSAN_SKYLINE("Skyline", Marca.NISSAN),
    NISSAN_STANZA("Stanza", Marca.NISSAN),
    NISSAN_TERRANO("Terrano", Marca.NISSAN),
    NISSAN_TIIDA("Tiida", Marca.NISSAN),
    NISSAN_VERSA("Versa", Marca.NISSAN),
    NISSAN_X_TRAIL("X-Trail", Marca.NISSAN),
    NISSAN_XTERRA("Xterra", Marca.NISSAN),

    // ---------- Omoda ----------
    OMODA_5("5", Marca.OMODA),
    OMODA_7("7", Marca.OMODA),
    OMODA_E5("E5", Marca.OMODA),

    // ---------- Peugeot ----------
    PEUGEOT_106("106", Marca.PEUGEOT),
    PEUGEOT_205("205", Marca.PEUGEOT),
    PEUGEOT_206("206", Marca.PEUGEOT),
    PEUGEOT_207("207", Marca.PEUGEOT),
    PEUGEOT_208("208", Marca.PEUGEOT),
    PEUGEOT_306("306", Marca.PEUGEOT),
    PEUGEOT_307("307", Marca.PEUGEOT),
    PEUGEOT_308("308", Marca.PEUGEOT),
    PEUGEOT_405("405", Marca.PEUGEOT),
    PEUGEOT_406("406", Marca.PEUGEOT),
    PEUGEOT_407("407", Marca.PEUGEOT),
    PEUGEOT_408("408", Marca.PEUGEOT),
    PEUGEOT_504("504", Marca.PEUGEOT),
    PEUGEOT_505("505", Marca.PEUGEOT),
    PEUGEOT_508("508", Marca.PEUGEOT),
    PEUGEOT_605("605", Marca.PEUGEOT),
    PEUGEOT_607("607", Marca.PEUGEOT),
    PEUGEOT_806("806", Marca.PEUGEOT),
    PEUGEOT_807("807", Marca.PEUGEOT),
    PEUGEOT_2008("2008", Marca.PEUGEOT),
    PEUGEOT_3008("3008", Marca.PEUGEOT),
    PEUGEOT_5008("5008", Marca.PEUGEOT),
    PEUGEOT_BOXER("Boxer", Marca.PEUGEOT),
    PEUGEOT_E_208("e-208", Marca.PEUGEOT),
    PEUGEOT_E_2008("e-2008", Marca.PEUGEOT),
    PEUGEOT_E_EXPERT("e-Expert", Marca.PEUGEOT),
    PEUGEOT_EXPERT("Expert", Marca.PEUGEOT),
    PEUGEOT_HOGGAR("Hoggar", Marca.PEUGEOT),
    PEUGEOT_PARTNER("Partner", Marca.PEUGEOT),
    PEUGEOT_RCZ("RCZ", Marca.PEUGEOT),

    // ---------- Plymouth ----------
    PLYMOUTH_GRAND_VOYAGER("Grand Voyager", Marca.PLYMOUTH),
    PLYMOUTH_SUNDANCE("Sundance", Marca.PLYMOUTH),

    // ---------- Pontiac ----------
    PONTIAC_FIREBIRD("Firebird", Marca.PONTIAC),
    PONTIAC_GTO("GTO", Marca.PONTIAC),
    PONTIAC_TRANS_AM("Trans Am", Marca.PONTIAC),
    PONTIAC_TRANS_SPORT("Trans Sport", Marca.PONTIAC),

    // ---------- Porsche ----------
    PORSCHE_356("356", Marca.PORSCHE),
    PORSCHE_718("718", Marca.PORSCHE),
    PORSCHE_911("911", Marca.PORSCHE),
    PORSCHE_918_SPYDER("918 Spyder", Marca.PORSCHE),
    PORSCHE_928("928", Marca.PORSCHE),
    PORSCHE_944("944", Marca.PORSCHE),
    PORSCHE_968("968", Marca.PORSCHE),
    PORSCHE_BOXSTER("Boxster", Marca.PORSCHE),
    PORSCHE_CAYENNE("Cayenne", Marca.PORSCHE),
    PORSCHE_CAYMAN("Cayman", Marca.PORSCHE),
    PORSCHE_MACAN("Macan", Marca.PORSCHE),
    PORSCHE_PANAMERA("Panamera", Marca.PORSCHE),
    PORSCHE_TAYCAN("Taycan", Marca.PORSCHE),

    // ---------- Puma ----------
    PUMA_AMV("AMV", Marca.PUMA),
    PUMA_GTB("GTB", Marca.PUMA),
    PUMA_GTC("GTC", Marca.PUMA),
    PUMA_GTE("GTE", Marca.PUMA),
    PUMA_GTS("GTS", Marca.PUMA),

    // ---------- RAM ----------
    RAM_1500("1500", Marca.RAM),
    RAM_2500("2500", Marca.RAM),
    RAM_3500("3500", Marca.RAM),
    RAM_CLASSIC("Classic", Marca.RAM),
    RAM_DAKOTA("Dakota", Marca.RAM),
    RAM_RAMPAGE("Rampage", Marca.RAM),

    // ---------- Rely ----------
    RELY_LINK("Link", Marca.RELY),
    RELY_PICK_UP("Pick-Up", Marca.RELY),
    RELY_VAN("Van", Marca.RELY),

    // ---------- Renault ----------
    RENAULT_19("19", Marca.RENAULT),
    RENAULT_21("21", Marca.RENAULT),
    RENAULT_BOREAL("Boreal", Marca.RENAULT),
    RENAULT_CAPTUR("Captur", Marca.RENAULT),
    RENAULT_CLIO("Clio", Marca.RENAULT),
    RENAULT_DUSTER("Duster", Marca.RENAULT),
    RENAULT_EXPRESS("Express", Marca.RENAULT),
    RENAULT_FLUENCE("Fluence", Marca.RENAULT),
    RENAULT_KANGOO("Kangoo", Marca.RENAULT),
    RENAULT_KARDIAN("Kardian", Marca.RENAULT),
    RENAULT_KOLEOS("Koleos", Marca.RENAULT),
    RENAULT_KWID("Kwid", Marca.RENAULT),
    RENAULT_LAGUNA("Laguna", Marca.RENAULT),
    RENAULT_LOGAN("Logan", Marca.RENAULT),
    RENAULT_MASTER("Master", Marca.RENAULT),
    RENAULT_MEGANE("Mégane", Marca.RENAULT),
    RENAULT_OROCH("Oroch", Marca.RENAULT),
    RENAULT_SAFRANE("Safrane", Marca.RENAULT),
    RENAULT_SANDERO("Sandero", Marca.RENAULT),
    RENAULT_SCENIC("Scénic", Marca.RENAULT),
    RENAULT_STEPWAY("Stepway", Marca.RENAULT),
    RENAULT_SYMBOL("Symbol", Marca.RENAULT),
    RENAULT_TRAFIC("Trafic", Marca.RENAULT),
    RENAULT_TWINGO("Twingo", Marca.RENAULT),
    RENAULT_ZOE("Zoe", Marca.RENAULT),

    // ---------- Rolls-Royce ----------
    ROLLS_ROYCE_CULLINAN("Cullinan", Marca.ROLLS_ROYCE),
    ROLLS_ROYCE_DAWN("Dawn", Marca.ROLLS_ROYCE),
    ROLLS_ROYCE_GHOST("Ghost", Marca.ROLLS_ROYCE),
    ROLLS_ROYCE_PHANTOM("Phantom", Marca.ROLLS_ROYCE),
    ROLLS_ROYCE_SPECTRE("Spectre", Marca.ROLLS_ROYCE),
    ROLLS_ROYCE_WRAITH("Wraith", Marca.ROLLS_ROYCE),

    // ---------- Rover ----------
    ROVER_MINI("Mini", Marca.ROVER),

    // ---------- Saab ----------
    SAAB_9000("9000", Marca.SAAB),

    // ---------- Saturn ----------
    SATURN_SL_2("SL-2", Marca.SATURN),

    // ---------- Seat ----------
    SEAT_CORDOBA("Córdoba", Marca.SEAT),
    SEAT_IBIZA("Ibiza", Marca.SEAT),
    SEAT_INCA("Inca", Marca.SEAT),

    // ---------- Seres ----------
    SERES_3("3", Marca.SERES),
    SERES_5("5", Marca.SERES),

    // ---------- Shineray ----------
    SHINERAY_DTRUCK("DTruck", Marca.SHINERAY),
    SHINERAY_SY1020("SY1020", Marca.SHINERAY),
    SHINERAY_SY6370("SY6370", Marca.SHINERAY),
    SHINERAY_SY6390("SY6390", Marca.SHINERAY),
    SHINERAY_T_LUX("T-Lux", Marca.SHINERAY),
    SHINERAY_X30("X30", Marca.SHINERAY),

    // ---------- Simca ----------
    SIMCA_CHAMBORD("Chambord", Marca.SIMCA),
    SIMCA_ESPLANADA("Esplanada", Marca.SIMCA),
    SIMCA_JANGADA("Jangada", Marca.SIMCA),
    SIMCA_RALLYE("Rallye", Marca.SIMCA),
    SIMCA_TUFAO("Tufão", Marca.SIMCA),

    // ---------- Smart ----------
    SMART_FORFOUR("ForFour", Marca.SMART),
    SMART_FORTWO("ForTwo", Marca.SMART),

    // ---------- SsangYong ----------
    SSANGYONG_ACTYON("Actyon", Marca.SSANGYONG),
    SSANGYONG_CHAIRMAN("Chairman", Marca.SSANGYONG),
    SSANGYONG_ISTANA("Istana", Marca.SSANGYONG),
    SSANGYONG_KORANDO("Korando", Marca.SSANGYONG),
    SSANGYONG_KYRON("Kyron", Marca.SSANGYONG),
    SSANGYONG_MUSSO("Musso", Marca.SSANGYONG),
    SSANGYONG_REXTON("Rexton", Marca.SSANGYONG),
    SSANGYONG_TIVOLI("Tivoli", Marca.SSANGYONG),
    SSANGYONG_XLV("XLV", Marca.SSANGYONG),

    // ---------- Subaru ----------
    SUBARU_BRZ("BRZ", Marca.SUBARU),
    SUBARU_FORESTER("Forester", Marca.SUBARU),
    SUBARU_IMPREZA("Impreza", Marca.SUBARU),
    SUBARU_LEGACY("Legacy", Marca.SUBARU),
    SUBARU_OUTBACK("Outback", Marca.SUBARU),
    SUBARU_SVX("SVX", Marca.SUBARU),
    SUBARU_TRIBECA("Tribeca", Marca.SUBARU),
    SUBARU_VIVIO("Vivio", Marca.SUBARU),
    SUBARU_WRX("WRX", Marca.SUBARU),
    SUBARU_XV("XV", Marca.SUBARU),

    // ---------- Suzuki ----------
    SUZUKI_BALENO("Baleno", Marca.SUZUKI),
    SUZUKI_E_VITARA("e-Vitara", Marca.SUZUKI),
    SUZUKI_GRAND_VITARA("Grand Vitara", Marca.SUZUKI),
    SUZUKI_IGNIS("Ignis", Marca.SUZUKI),
    SUZUKI_JIMNY("Jimny", Marca.SUZUKI),
    SUZUKI_S_CROSS("S-Cross", Marca.SUZUKI),
    SUZUKI_SAMURAI("Samurai", Marca.SUZUKI),
    SUZUKI_SIDEKICK("Sidekick", Marca.SUZUKI),
    SUZUKI_SUPER_CARRY("Super Carry", Marca.SUZUKI),
    SUZUKI_SWIFT("Swift", Marca.SUZUKI),
    SUZUKI_SX4("SX4", Marca.SUZUKI),
    SUZUKI_VITARA("Vitara", Marca.SUZUKI),
    SUZUKI_WAGON_R("Wagon R", Marca.SUZUKI),

    // ---------- TAC ----------
    TAC_STARK("Stark", Marca.TAC),

    // ---------- Tesla ----------
    TESLA_CYBERTRUCK("Cybertruck", Marca.TESLA),
    TESLA_MODEL_3("Model 3", Marca.TESLA),
    TESLA_MODEL_S("Model S", Marca.TESLA),
    TESLA_MODEL_X("Model X", Marca.TESLA),
    TESLA_MODEL_Y("Model Y", Marca.TESLA),

    // ---------- Toyota ----------
    TOYOTA_AVALON("Avalon", Marca.TOYOTA),
    TOYOTA_BANDEIRANTE("Bandeirante", Marca.TOYOTA),
    TOYOTA_BZ4X("bZ4X", Marca.TOYOTA),
    TOYOTA_CAMRY("Camry", Marca.TOYOTA),
    TOYOTA_CELICA("Celica", Marca.TOYOTA),
    TOYOTA_COROLLA("Corolla", Marca.TOYOTA),
    TOYOTA_COROLLA_CROSS("Corolla Cross", Marca.TOYOTA),
    TOYOTA_COROLLA_FIELDER("Corolla Fielder", Marca.TOYOTA),
    TOYOTA_CORONA("Corona", Marca.TOYOTA),
    TOYOTA_ETIOS("Etios", Marca.TOYOTA),
    TOYOTA_GR86("GR86", Marca.TOYOTA),
    TOYOTA_GR_COROLLA("GR Corolla", Marca.TOYOTA),
    TOYOTA_GR_YARIS("GR Yaris", Marca.TOYOTA),
    TOYOTA_HIACE("Hiace", Marca.TOYOTA),
    TOYOTA_HILUX("Hilux", Marca.TOYOTA),
    TOYOTA_HILUX_SW4("Hilux SW4", Marca.TOYOTA),
    TOYOTA_LAND_CRUISER("Land Cruiser", Marca.TOYOTA),
    TOYOTA_MR2("MR2", Marca.TOYOTA),
    TOYOTA_PASEO("Paseo", Marca.TOYOTA),
    TOYOTA_PREVIA("Previa", Marca.TOYOTA),
    TOYOTA_PRIUS("Prius", Marca.TOYOTA),
    TOYOTA_RAV4("RAV4", Marca.TOYOTA),
    TOYOTA_SUPRA("Supra", Marca.TOYOTA),
    TOYOTA_T100("T100", Marca.TOYOTA),
    TOYOTA_YARIS("Yaris", Marca.TOYOTA),
    TOYOTA_YARIS_CROSS("Yaris Cross", Marca.TOYOTA),

    // ---------- Troller ----------
    TROLLER_PANTANAL("Pantanal", Marca.TROLLER),
    TROLLER_RF("RF", Marca.TROLLER),
    TROLLER_T4("T4", Marca.TROLLER),

    // ---------- Volkswagen ----------
    VOLKSWAGEN_1600("1600", Marca.VOLKSWAGEN),
    VOLKSWAGEN_AMAROK("Amarok", Marca.VOLKSWAGEN),
    VOLKSWAGEN_APOLLO("Apollo", Marca.VOLKSWAGEN),
    VOLKSWAGEN_BORA("Bora", Marca.VOLKSWAGEN),
    VOLKSWAGEN_BRASILIA("Brasília", Marca.VOLKSWAGEN),
    VOLKSWAGEN_CARAVELLE("Caravelle", Marca.VOLKSWAGEN),
    VOLKSWAGEN_CORRADO("Corrado", Marca.VOLKSWAGEN),
    VOLKSWAGEN_CROSSFOX("CrossFox", Marca.VOLKSWAGEN),
    VOLKSWAGEN_DELIVERY("Delivery", Marca.VOLKSWAGEN),
    VOLKSWAGEN_EOS("Eos", Marca.VOLKSWAGEN),
    VOLKSWAGEN_EUROVAN("Eurovan", Marca.VOLKSWAGEN),
    VOLKSWAGEN_FOX("Fox", Marca.VOLKSWAGEN),
    VOLKSWAGEN_FUSCA("Fusca", Marca.VOLKSWAGEN),
    VOLKSWAGEN_GOL("Gol", Marca.VOLKSWAGEN),
    VOLKSWAGEN_GOLF("Golf", Marca.VOLKSWAGEN),
    VOLKSWAGEN_ID_4("ID.4", Marca.VOLKSWAGEN),
    VOLKSWAGEN_ID_BUZZ("ID.Buzz", Marca.VOLKSWAGEN),
    VOLKSWAGEN_JETTA("Jetta", Marca.VOLKSWAGEN),
    VOLKSWAGEN_KARMANN_GHIA("Karmann-Ghia", Marca.VOLKSWAGEN),
    VOLKSWAGEN_KOMBI("Kombi", Marca.VOLKSWAGEN),
    VOLKSWAGEN_LOGUS("Logus", Marca.VOLKSWAGEN),
    VOLKSWAGEN_NEW_BEETLE("New Beetle", Marca.VOLKSWAGEN),
    VOLKSWAGEN_NIVUS("Nivus", Marca.VOLKSWAGEN),
    VOLKSWAGEN_PARATI("Parati", Marca.VOLKSWAGEN),
    VOLKSWAGEN_PASSAT("Passat", Marca.VOLKSWAGEN),
    VOLKSWAGEN_PASSAT_VARIANT("Passat Variant", Marca.VOLKSWAGEN),
    VOLKSWAGEN_POINTER("Pointer", Marca.VOLKSWAGEN),
    VOLKSWAGEN_POLO("Polo", Marca.VOLKSWAGEN),
    VOLKSWAGEN_QUANTUM("Quantum", Marca.VOLKSWAGEN),
    VOLKSWAGEN_SANTANA("Santana", Marca.VOLKSWAGEN),
    VOLKSWAGEN_SAVEIRO("Saveiro", Marca.VOLKSWAGEN),
    VOLKSWAGEN_SCIROCCO("Scirocco", Marca.VOLKSWAGEN),
    VOLKSWAGEN_SP2("SP2", Marca.VOLKSWAGEN),
    VOLKSWAGEN_SPACECROSS("SpaceCross", Marca.VOLKSWAGEN),
    VOLKSWAGEN_SPACEFOX("SpaceFox", Marca.VOLKSWAGEN),
    VOLKSWAGEN_T_CROSS("T-Cross", Marca.VOLKSWAGEN),
    VOLKSWAGEN_TAOS("Taos", Marca.VOLKSWAGEN),
    VOLKSWAGEN_TERA("Tera", Marca.VOLKSWAGEN),
    VOLKSWAGEN_TIGUAN("Tiguan", Marca.VOLKSWAGEN),
    VOLKSWAGEN_TL("TL", Marca.VOLKSWAGEN),
    VOLKSWAGEN_TOUAREG("Touareg", Marca.VOLKSWAGEN),
    VOLKSWAGEN_UP("Up!", Marca.VOLKSWAGEN),
    VOLKSWAGEN_VARIANT("Variant", Marca.VOLKSWAGEN),
    VOLKSWAGEN_VARIANT_II("Variant II", Marca.VOLKSWAGEN),
    VOLKSWAGEN_VIRTUS("Virtus", Marca.VOLKSWAGEN),
    VOLKSWAGEN_VOYAGE("Voyage", Marca.VOLKSWAGEN),

    // ---------- Volvo ----------
    VOLVO_440("440", Marca.VOLVO),
    VOLVO_460("460", Marca.VOLVO),
    VOLVO_850("850", Marca.VOLVO),
    VOLVO_940("940", Marca.VOLVO),
    VOLVO_960("960", Marca.VOLVO),
    VOLVO_C30("C30", Marca.VOLVO),
    VOLVO_C40("C40", Marca.VOLVO),
    VOLVO_C70("C70", Marca.VOLVO),
    VOLVO_EC40("EC40", Marca.VOLVO),
    VOLVO_ES90("ES90", Marca.VOLVO),
    VOLVO_EX30("EX30", Marca.VOLVO),
    VOLVO_EX40("EX40", Marca.VOLVO),
    VOLVO_EX90("EX90", Marca.VOLVO),
    VOLVO_S40("S40", Marca.VOLVO),
    VOLVO_S60("S60", Marca.VOLVO),
    VOLVO_S70("S70", Marca.VOLVO),
    VOLVO_S80("S80", Marca.VOLVO),
    VOLVO_S90("S90", Marca.VOLVO),
    VOLVO_V40("V40", Marca.VOLVO),
    VOLVO_V50("V50", Marca.VOLVO),
    VOLVO_V60("V60", Marca.VOLVO),
    VOLVO_V70("V70", Marca.VOLVO),
    VOLVO_XC40("XC40", Marca.VOLVO),
    VOLVO_XC60("XC60", Marca.VOLVO),
    VOLVO_XC90("XC90", Marca.VOLVO),

    // ---------- Wake ----------
    WAKE_CROSS("Cross", Marca.WAKE),
    WAKE_STREET("Street", Marca.WAKE),
    WAKE_WAY("Way", Marca.WAKE),

    // ---------- Walk ----------
    WALK_BUGGY("Buggy", Marca.WALK),

    // ---------- Willys ----------
    WILLYS_AERO_WILLYS("Aero Willys", Marca.WILLYS),
    WILLYS_DAUPHINE("Dauphine", Marca.WILLYS),
    WILLYS_GORDINI("Gordini", Marca.WILLYS),
    WILLYS_INTERLAGOS("Interlagos", Marca.WILLYS),
    WILLYS_ITAMARATY("Itamaraty", Marca.WILLYS),
    WILLYS_JEEP("Jeep", Marca.WILLYS),
    WILLYS_PICK_UP("Pick-up", Marca.WILLYS),
    WILLYS_RURAL("Rural", Marca.WILLYS),

    // ---------- Zeekr ----------
    ZEEKR_001("001", Marca.ZEEKR),
    ZEEKR_7X("7X", Marca.ZEEKR),
    ZEEKR_X("X", Marca.ZEEKR),

    /** Modelo fora da lista: vale para qualquer marca. */
    OUTRO("Outro modelo", null);

    private final String rotulo;
    private final Marca marca;

    Modelo(String rotulo, Marca marca) {
        this.rotulo = rotulo;
        this.marca = marca;
    }

    /** Texto exibido ao usuario ("Gol", "Classe C"). */
    public String getRotulo() {
        return rotulo;
    }

    /** Marca do modelo; null no OUTRO (vale para qualquer marca). */
    public Marca getMarca() {
        return marca;
    }

    /** true quando o modelo pode ser escolhido para a marca (o OUTRO serve para todas). */
    public boolean pertenceA(Marca marcaEscolhida) {
        return marca == null || marca == marcaEscolhida;
    }

    /**
     * Nome do carro para textos ao usuario: "Volkswagen Gol". Com o modelo
     * OUTRO: "Volkswagen (outro modelo)"; com marca e modelo fora da lista:
     * "Carro de outra marca". Mesmo texto do descreverCarro do frontend.
     */
    public static String descreverCarro(Marca marca, Modelo modelo) {
        if (marca == null || modelo == null) {
            return "Carro";
        }
        if (modelo == OUTRO) {
            return marca == Marca.OUTRA ? "Carro de outra marca" : marca.getRotulo() + " (outro modelo)";
        }
        return marca.getRotulo() + " " + modelo.getRotulo();
    }
}
