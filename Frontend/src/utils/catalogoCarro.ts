// ============================================================================
// Catálogo de carros: espelho EXATO dos enums Java Marca, Modelo e Cor
// (models/enums/carros). O JSON trafega SEMPRE o valor da constante; os
// rótulos daqui são só exibição. O teste CatalogoCarroEspelhoTest do backend
// falha se este arquivo divergir dos enums — ao acrescentar uma marca, um
// modelo ou uma cor, altere os dois lados.
// ============================================================================

export type Marca =
  | 'ACURA'
  | 'AGRALE'
  | 'ALFA_ROMEO'
  | 'AM_GENERAL'
  | 'ARROW'
  | 'ASIA_MOTORS'
  | 'ASTON_MARTIN'
  | 'AUDI'
  | 'BABY'
  | 'BAIC'
  | 'BENTLEY'
  | 'BMW'
  | 'BRM'
  | 'BUGATTI'
  | 'BUGRE'
  | 'BYD'
  | 'CAB_MOTORS'
  | 'CADILLAC'
  | 'CAOA_CHERY'
  | 'CBT'
  | 'CHANGAN'
  | 'CHEVROLET'
  | 'CHRYSLER'
  | 'CITROEN'
  | 'CROSS_LANDER'
  | 'D2D_MOTORS'
  | 'DAEWOO'
  | 'DAIHATSU'
  | 'DENZA'
  | 'DFSK'
  | 'DKW_VEMAG'
  | 'DODGE'
  | 'EFFA'
  | 'ENGESA'
  | 'ENVEMO'
  | 'FERRARI'
  | 'FEVER'
  | 'FIAT'
  | 'FIBRAVAN'
  | 'FORD'
  | 'FOTON'
  | 'FYBER'
  | 'GAC'
  | 'GEELY'
  | 'GURGEL'
  | 'GWM'
  | 'HAFEI'
  | 'HITECH_ELECTRIC'
  | 'HONDA'
  | 'HYUNDAI'
  | 'ISUZU'
  | 'IVECO'
  | 'JAC'
  | 'JAECOO'
  | 'JAGUAR'
  | 'JEEP'
  | 'JETOUR'
  | 'JINBEI'
  | 'JPX'
  | 'KIA'
  | 'LADA'
  | 'LAMBORGHINI'
  | 'LAND_ROVER'
  | 'LEAPMOTOR'
  | 'LEXUS'
  | 'LIFAN'
  | 'LOBINI'
  | 'LOTUS'
  | 'MAHINDRA'
  | 'MASERATI'
  | 'MATRA'
  | 'MAZDA'
  | 'MCLAREN'
  | 'MERCEDES_BENZ'
  | 'MERCURY'
  | 'MG'
  | 'MINI'
  | 'MITSUBISHI'
  | 'MIURA'
  | 'NETA'
  | 'NISSAN'
  | 'OMODA'
  | 'PEUGEOT'
  | 'PLYMOUTH'
  | 'PONTIAC'
  | 'PORSCHE'
  | 'PUMA'
  | 'RAM'
  | 'RELY'
  | 'RENAULT'
  | 'ROLLS_ROYCE'
  | 'ROVER'
  | 'SAAB'
  | 'SATURN'
  | 'SEAT'
  | 'SERES'
  | 'SHINERAY'
  | 'SIMCA'
  | 'SMART'
  | 'SSANGYONG'
  | 'SUBARU'
  | 'SUZUKI'
  | 'TAC'
  | 'TESLA'
  | 'TOYOTA'
  | 'TROLLER'
  | 'VOLKSWAGEN'
  | 'VOLVO'
  | 'WAKE'
  | 'WALK'
  | 'WILLYS'
  | 'ZEEKR'
  | 'OUTRA'

export type Cor =
  | 'AMARELO'
  | 'AZUL'
  | 'BEGE'
  | 'BRANCO'
  | 'BRONZE'
  | 'CINZA'
  | 'DOURADO'
  | 'GRAFITE'
  | 'LARANJA'
  | 'MARROM'
  | 'PRATA'
  | 'PRETO'
  | 'ROSA'
  | 'ROXO'
  | 'VERDE'
  | 'VERMELHO'
  | 'VINHO'
  | 'OUTRA'

export const LABEL_MARCA: Record<Marca, string> = {
  ACURA: 'Acura',
  AGRALE: 'Agrale',
  ALFA_ROMEO: 'Alfa Romeo',
  AM_GENERAL: 'AM General',
  ARROW: 'Arrow',
  ASIA_MOTORS: 'Asia Motors',
  ASTON_MARTIN: 'Aston Martin',
  AUDI: 'Audi',
  BABY: 'Baby',
  BAIC: 'BAIC',
  BENTLEY: 'Bentley',
  BMW: 'BMW',
  BRM: 'BRM',
  BUGATTI: 'Bugatti',
  BUGRE: 'Bugre',
  BYD: 'BYD',
  CAB_MOTORS: 'CAB Motors',
  CADILLAC: 'Cadillac',
  CAOA_CHERY: 'Caoa Chery',
  CBT: 'CBT',
  CHANGAN: 'Changan',
  CHEVROLET: 'Chevrolet',
  CHRYSLER: 'Chrysler',
  CITROEN: 'Citroën',
  CROSS_LANDER: 'Cross Lander',
  D2D_MOTORS: 'D2D Motors',
  DAEWOO: 'Daewoo',
  DAIHATSU: 'Daihatsu',
  DENZA: 'Denza',
  DFSK: 'DFSK',
  DKW_VEMAG: 'DKW-Vemag',
  DODGE: 'Dodge',
  EFFA: 'Effa',
  ENGESA: 'Engesa',
  ENVEMO: 'Envemo',
  FERRARI: 'Ferrari',
  FEVER: 'Fever',
  FIAT: 'Fiat',
  FIBRAVAN: 'Fibravan',
  FORD: 'Ford',
  FOTON: 'Foton',
  FYBER: 'Fyber',
  GAC: 'GAC',
  GEELY: 'Geely',
  GURGEL: 'Gurgel',
  GWM: 'GWM',
  HAFEI: 'Hafei',
  HITECH_ELECTRIC: 'Hitech Electric',
  HONDA: 'Honda',
  HYUNDAI: 'Hyundai',
  ISUZU: 'Isuzu',
  IVECO: 'Iveco',
  JAC: 'JAC',
  JAECOO: 'Jaecoo',
  JAGUAR: 'Jaguar',
  JEEP: 'Jeep',
  JETOUR: 'Jetour',
  JINBEI: 'Jinbei',
  JPX: 'JPX',
  KIA: 'Kia',
  LADA: 'Lada',
  LAMBORGHINI: 'Lamborghini',
  LAND_ROVER: 'Land Rover',
  LEAPMOTOR: 'Leapmotor',
  LEXUS: 'Lexus',
  LIFAN: 'Lifan',
  LOBINI: 'Lobini',
  LOTUS: 'Lotus',
  MAHINDRA: 'Mahindra',
  MASERATI: 'Maserati',
  MATRA: 'Matra',
  MAZDA: 'Mazda',
  MCLAREN: 'McLaren',
  MERCEDES_BENZ: 'Mercedes-Benz',
  MERCURY: 'Mercury',
  MG: 'MG',
  MINI: 'Mini',
  MITSUBISHI: 'Mitsubishi',
  MIURA: 'Miura',
  NETA: 'Neta',
  NISSAN: 'Nissan',
  OMODA: 'Omoda',
  PEUGEOT: 'Peugeot',
  PLYMOUTH: 'Plymouth',
  PONTIAC: 'Pontiac',
  PORSCHE: 'Porsche',
  PUMA: 'Puma',
  RAM: 'RAM',
  RELY: 'Rely',
  RENAULT: 'Renault',
  ROLLS_ROYCE: 'Rolls-Royce',
  ROVER: 'Rover',
  SAAB: 'Saab',
  SATURN: 'Saturn',
  SEAT: 'Seat',
  SERES: 'Seres',
  SHINERAY: 'Shineray',
  SIMCA: 'Simca',
  SMART: 'Smart',
  SSANGYONG: 'SsangYong',
  SUBARU: 'Subaru',
  SUZUKI: 'Suzuki',
  TAC: 'TAC',
  TESLA: 'Tesla',
  TOYOTA: 'Toyota',
  TROLLER: 'Troller',
  VOLKSWAGEN: 'Volkswagen',
  VOLVO: 'Volvo',
  WAKE: 'Wake',
  WALK: 'Walk',
  WILLYS: 'Willys',
  ZEEKR: 'Zeekr',
  OUTRA: 'Outra marca',
}

export const LABEL_COR: Record<Cor, string> = {
  AMARELO: 'Amarelo',
  AZUL: 'Azul',
  BEGE: 'Bege',
  BRANCO: 'Branco',
  BRONZE: 'Bronze',
  CINZA: 'Cinza',
  DOURADO: 'Dourado',
  GRAFITE: 'Grafite',
  LARANJA: 'Laranja',
  MARROM: 'Marrom',
  PRATA: 'Prata',
  PRETO: 'Preto',
  ROSA: 'Rosa',
  ROXO: 'Roxo',
  VERDE: 'Verde',
  VERMELHO: 'Vermelho',
  VINHO: 'Vinho',
  OUTRA: 'Outra cor',
}

/** Modelos na ordem do enum; marca null = OUTRO (vale para qualquer marca). */
export const MODELOS = {
  // Acura
  ACURA_INTEGRA: { rotulo: 'Integra', marca: 'ACURA' },
  ACURA_LEGEND: { rotulo: 'Legend', marca: 'ACURA' },
  ACURA_NSX: { rotulo: 'NSX', marca: 'ACURA' },
  // Agrale
  AGRALE_MARRUA: { rotulo: 'Marruá', marca: 'AGRALE' },
  // Alfa Romeo
  ALFA_ROMEO_145: { rotulo: '145', marca: 'ALFA_ROMEO' },
  ALFA_ROMEO_147: { rotulo: '147', marca: 'ALFA_ROMEO' },
  ALFA_ROMEO_155: { rotulo: '155', marca: 'ALFA_ROMEO' },
  ALFA_ROMEO_156: { rotulo: '156', marca: 'ALFA_ROMEO' },
  ALFA_ROMEO_164: { rotulo: '164', marca: 'ALFA_ROMEO' },
  ALFA_ROMEO_166: { rotulo: '166', marca: 'ALFA_ROMEO' },
  ALFA_ROMEO_2300: { rotulo: '2300', marca: 'ALFA_ROMEO' },
  ALFA_ROMEO_BRERA: { rotulo: 'Brera', marca: 'ALFA_ROMEO' },
  ALFA_ROMEO_GIULIA: { rotulo: 'Giulia', marca: 'ALFA_ROMEO' },
  ALFA_ROMEO_GIULIETTA: { rotulo: 'Giulietta', marca: 'ALFA_ROMEO' },
  ALFA_ROMEO_GTV: { rotulo: 'GTV', marca: 'ALFA_ROMEO' },
  ALFA_ROMEO_SPIDER: { rotulo: 'Spider', marca: 'ALFA_ROMEO' },
  ALFA_ROMEO_STELVIO: { rotulo: 'Stelvio', marca: 'ALFA_ROMEO' },
  ALFA_ROMEO_TONALE: { rotulo: 'Tonale', marca: 'ALFA_ROMEO' },
  // AM General
  AM_GENERAL_HUMMER: { rotulo: 'Hummer', marca: 'AM_GENERAL' },
  // Arrow
  ARROW_2: { rotulo: '2', marca: 'ARROW' },
  // Asia Motors
  ASIA_MOTORS_AM_825: { rotulo: 'AM-825', marca: 'ASIA_MOTORS' },
  ASIA_MOTORS_HI_TOPIC: { rotulo: 'Hi-Topic', marca: 'ASIA_MOTORS' },
  ASIA_MOTORS_JIPE: { rotulo: 'Jipe', marca: 'ASIA_MOTORS' },
  ASIA_MOTORS_TOPIC: { rotulo: 'Topic', marca: 'ASIA_MOTORS' },
  ASIA_MOTORS_TOWNER: { rotulo: 'Towner', marca: 'ASIA_MOTORS' },
  // Aston Martin
  ASTON_MARTIN_DB9: { rotulo: 'DB9', marca: 'ASTON_MARTIN' },
  ASTON_MARTIN_DB11: { rotulo: 'DB11', marca: 'ASTON_MARTIN' },
  ASTON_MARTIN_DB12: { rotulo: 'DB12', marca: 'ASTON_MARTIN' },
  ASTON_MARTIN_DBS: { rotulo: 'DBS', marca: 'ASTON_MARTIN' },
  ASTON_MARTIN_DBX: { rotulo: 'DBX', marca: 'ASTON_MARTIN' },
  ASTON_MARTIN_DBX707: { rotulo: 'DBX707', marca: 'ASTON_MARTIN' },
  ASTON_MARTIN_RAPIDE: { rotulo: 'Rapide', marca: 'ASTON_MARTIN' },
  ASTON_MARTIN_VANQUISH: { rotulo: 'Vanquish', marca: 'ASTON_MARTIN' },
  ASTON_MARTIN_VANTAGE: { rotulo: 'Vantage', marca: 'ASTON_MARTIN' },
  ASTON_MARTIN_VIRAGE: { rotulo: 'Virage', marca: 'ASTON_MARTIN' },
  // Audi
  AUDI_80: { rotulo: '80', marca: 'AUDI' },
  AUDI_100: { rotulo: '100', marca: 'AUDI' },
  AUDI_A1: { rotulo: 'A1', marca: 'AUDI' },
  AUDI_A3: { rotulo: 'A3', marca: 'AUDI' },
  AUDI_A4: { rotulo: 'A4', marca: 'AUDI' },
  AUDI_A5: { rotulo: 'A5', marca: 'AUDI' },
  AUDI_A6: { rotulo: 'A6', marca: 'AUDI' },
  AUDI_A7: { rotulo: 'A7', marca: 'AUDI' },
  AUDI_A8: { rotulo: 'A8', marca: 'AUDI' },
  AUDI_ALLROAD: { rotulo: 'Allroad', marca: 'AUDI' },
  AUDI_E_TRON: { rotulo: 'e-tron', marca: 'AUDI' },
  AUDI_E_TRON_GT: { rotulo: 'e-tron GT', marca: 'AUDI' },
  AUDI_Q3: { rotulo: 'Q3', marca: 'AUDI' },
  AUDI_Q5: { rotulo: 'Q5', marca: 'AUDI' },
  AUDI_Q6_E_TRON: { rotulo: 'Q6 e-tron', marca: 'AUDI' },
  AUDI_Q7: { rotulo: 'Q7', marca: 'AUDI' },
  AUDI_Q8: { rotulo: 'Q8', marca: 'AUDI' },
  AUDI_R8: { rotulo: 'R8', marca: 'AUDI' },
  AUDI_RS2: { rotulo: 'RS2', marca: 'AUDI' },
  AUDI_RS3: { rotulo: 'RS3', marca: 'AUDI' },
  AUDI_RS4: { rotulo: 'RS4', marca: 'AUDI' },
  AUDI_RS5: { rotulo: 'RS5', marca: 'AUDI' },
  AUDI_RS6: { rotulo: 'RS6', marca: 'AUDI' },
  AUDI_RS7: { rotulo: 'RS7', marca: 'AUDI' },
  AUDI_RS_Q3: { rotulo: 'RS Q3', marca: 'AUDI' },
  AUDI_S3: { rotulo: 'S3', marca: 'AUDI' },
  AUDI_S4: { rotulo: 'S4', marca: 'AUDI' },
  AUDI_S5: { rotulo: 'S5', marca: 'AUDI' },
  AUDI_S6: { rotulo: 'S6', marca: 'AUDI' },
  AUDI_S7: { rotulo: 'S7', marca: 'AUDI' },
  AUDI_S8: { rotulo: 'S8', marca: 'AUDI' },
  AUDI_SQ5: { rotulo: 'SQ5', marca: 'AUDI' },
  AUDI_SQ6: { rotulo: 'SQ6', marca: 'AUDI' },
  AUDI_SQ8: { rotulo: 'SQ8', marca: 'AUDI' },
  AUDI_TT: { rotulo: 'TT', marca: 'AUDI' },
  AUDI_TT_RS: { rotulo: 'TT RS', marca: 'AUDI' },
  AUDI_TTS: { rotulo: 'TTS', marca: 'AUDI' },
  // Baby
  BABY_BUGGY: { rotulo: 'Buggy', marca: 'BABY' },
  // BAIC
  BAIC_ARCFOX_T1: { rotulo: 'Arcfox T1', marca: 'BAIC' },
  // Bentley
  BENTLEY_BENTAYGA: { rotulo: 'Bentayga', marca: 'BENTLEY' },
  BENTLEY_CONTINENTAL_GT: { rotulo: 'Continental GT', marca: 'BENTLEY' },
  BENTLEY_FLYING_SPUR: { rotulo: 'Flying Spur', marca: 'BENTLEY' },
  BENTLEY_MULSANNE: { rotulo: 'Mulsanne', marca: 'BENTLEY' },
  // BMW
  BMW_I3: { rotulo: 'i3', marca: 'BMW' },
  BMW_I4: { rotulo: 'i4', marca: 'BMW' },
  BMW_I5: { rotulo: 'i5', marca: 'BMW' },
  BMW_I7: { rotulo: 'i7', marca: 'BMW' },
  BMW_I8: { rotulo: 'i8', marca: 'BMW' },
  BMW_IX: { rotulo: 'iX', marca: 'BMW' },
  BMW_IX1: { rotulo: 'iX1', marca: 'BMW' },
  BMW_IX3: { rotulo: 'iX3', marca: 'BMW' },
  BMW_M1: { rotulo: 'M1', marca: 'BMW' },
  BMW_M2: { rotulo: 'M2', marca: 'BMW' },
  BMW_M3: { rotulo: 'M3', marca: 'BMW' },
  BMW_M4: { rotulo: 'M4', marca: 'BMW' },
  BMW_M5: { rotulo: 'M5', marca: 'BMW' },
  BMW_M6: { rotulo: 'M6', marca: 'BMW' },
  BMW_M8: { rotulo: 'M8', marca: 'BMW' },
  BMW_SERIE_1: { rotulo: 'Série 1', marca: 'BMW' },
  BMW_SERIE_2: { rotulo: 'Série 2', marca: 'BMW' },
  BMW_SERIE_3: { rotulo: 'Série 3', marca: 'BMW' },
  BMW_SERIE_4: { rotulo: 'Série 4', marca: 'BMW' },
  BMW_SERIE_5: { rotulo: 'Série 5', marca: 'BMW' },
  BMW_SERIE_6: { rotulo: 'Série 6', marca: 'BMW' },
  BMW_SERIE_7: { rotulo: 'Série 7', marca: 'BMW' },
  BMW_SERIE_8: { rotulo: 'Série 8', marca: 'BMW' },
  BMW_X1: { rotulo: 'X1', marca: 'BMW' },
  BMW_X2: { rotulo: 'X2', marca: 'BMW' },
  BMW_X3: { rotulo: 'X3', marca: 'BMW' },
  BMW_X4: { rotulo: 'X4', marca: 'BMW' },
  BMW_X5: { rotulo: 'X5', marca: 'BMW' },
  BMW_X6: { rotulo: 'X6', marca: 'BMW' },
  BMW_X7: { rotulo: 'X7', marca: 'BMW' },
  BMW_Z3: { rotulo: 'Z3', marca: 'BMW' },
  BMW_Z4: { rotulo: 'Z4', marca: 'BMW' },
  BMW_Z8: { rotulo: 'Z8', marca: 'BMW' },
  // BRM
  BRM_BUGGY: { rotulo: 'Buggy', marca: 'BRM' },
  // Bugatti
  BUGATTI_CHIRON: { rotulo: 'Chiron', marca: 'BUGATTI' },
  BUGATTI_VEYRON: { rotulo: 'Veyron', marca: 'BUGATTI' },
  // Bugre
  BUGRE_BUGGY: { rotulo: 'Buggy', marca: 'BUGRE' },
  // BYD
  BYD_ATTO_2: { rotulo: 'Atto 2', marca: 'BYD' },
  BYD_D1: { rotulo: 'D1', marca: 'BYD' },
  BYD_DOLPHIN: { rotulo: 'Dolphin', marca: 'BYD' },
  BYD_DOLPHIN_MINI: { rotulo: 'Dolphin Mini', marca: 'BYD' },
  BYD_ET3: { rotulo: 'eT3', marca: 'BYD' },
  BYD_HAN: { rotulo: 'Han', marca: 'BYD' },
  BYD_KING: { rotulo: 'King', marca: 'BYD' },
  BYD_SEAL: { rotulo: 'Seal', marca: 'BYD' },
  BYD_SEALION_7: { rotulo: 'Sealion 7', marca: 'BYD' },
  BYD_SHARK: { rotulo: 'Shark', marca: 'BYD' },
  BYD_SONG_PLUS: { rotulo: 'Song Plus', marca: 'BYD' },
  BYD_SONG_PRO: { rotulo: 'Song Pro', marca: 'BYD' },
  BYD_TAN: { rotulo: 'Tan', marca: 'BYD' },
  BYD_YUAN_PLUS: { rotulo: 'Yuan Plus', marca: 'BYD' },
  BYD_YUAN_PRO: { rotulo: 'Yuan Pro', marca: 'BYD' },
  // CAB Motors
  CAB_MOTORS_STARK: { rotulo: 'Stark', marca: 'CAB_MOTORS' },
  // Cadillac
  CADILLAC_DEVILLE: { rotulo: 'DeVille', marca: 'CADILLAC' },
  CADILLAC_ELDORADO: { rotulo: 'Eldorado', marca: 'CADILLAC' },
  CADILLAC_ESCALADE: { rotulo: 'Escalade', marca: 'CADILLAC' },
  CADILLAC_FLEETWOOD: { rotulo: 'Fleetwood', marca: 'CADILLAC' },
  CADILLAC_LYRIQ: { rotulo: 'Lyriq', marca: 'CADILLAC' },
  CADILLAC_SEVILLE: { rotulo: 'Seville', marca: 'CADILLAC' },
  CADILLAC_VISTIQ: { rotulo: 'Vistiq', marca: 'CADILLAC' },
  // Caoa Chery
  CAOA_CHERY_ARRIZO_5: { rotulo: 'Arrizo 5', marca: 'CAOA_CHERY' },
  CAOA_CHERY_ARRIZO_6: { rotulo: 'Arrizo 6', marca: 'CAOA_CHERY' },
  CAOA_CHERY_CELER: { rotulo: 'Celer', marca: 'CAOA_CHERY' },
  CAOA_CHERY_CIELO: { rotulo: 'Cielo', marca: 'CAOA_CHERY' },
  CAOA_CHERY_FACE: { rotulo: 'Face', marca: 'CAOA_CHERY' },
  CAOA_CHERY_ICAR: { rotulo: 'iCar', marca: 'CAOA_CHERY' },
  CAOA_CHERY_QQ: { rotulo: 'QQ', marca: 'CAOA_CHERY' },
  CAOA_CHERY_S_18: { rotulo: 'S-18', marca: 'CAOA_CHERY' },
  CAOA_CHERY_TIGGO_2: { rotulo: 'Tiggo 2', marca: 'CAOA_CHERY' },
  CAOA_CHERY_TIGGO_3X: { rotulo: 'Tiggo 3X', marca: 'CAOA_CHERY' },
  CAOA_CHERY_TIGGO_5X: { rotulo: 'Tiggo 5X', marca: 'CAOA_CHERY' },
  CAOA_CHERY_TIGGO_7: { rotulo: 'Tiggo 7', marca: 'CAOA_CHERY' },
  CAOA_CHERY_TIGGO_8: { rotulo: 'Tiggo 8', marca: 'CAOA_CHERY' },
  // CBT
  CBT_JAVALI: { rotulo: 'Javali', marca: 'CBT' },
  // Changan
  CHANGAN_AVATR_11: { rotulo: 'Avatr 11', marca: 'CHANGAN' },
  CHANGAN_CARGO: { rotulo: 'Cargo', marca: 'CHANGAN' },
  CHANGAN_CS55: { rotulo: 'CS55', marca: 'CHANGAN' },
  CHANGAN_CS75: { rotulo: 'CS75', marca: 'CHANGAN' },
  CHANGAN_FAMILY: { rotulo: 'Family', marca: 'CHANGAN' },
  CHANGAN_MINI_STAR: { rotulo: 'Mini Star', marca: 'CHANGAN' },
  CHANGAN_UNI_T: { rotulo: 'Uni-T', marca: 'CHANGAN' },
  CHANGAN_UTILITY: { rotulo: 'Utility', marca: 'CHANGAN' },
  // Chevrolet
  CHEVROLET_A10: { rotulo: 'A10', marca: 'CHEVROLET' },
  CHEVROLET_A20: { rotulo: 'A20', marca: 'CHEVROLET' },
  CHEVROLET_AGILE: { rotulo: 'Agile', marca: 'CHEVROLET' },
  CHEVROLET_ASTRA: { rotulo: 'Astra', marca: 'CHEVROLET' },
  CHEVROLET_BEL_AIR: { rotulo: 'Bel Air', marca: 'CHEVROLET' },
  CHEVROLET_BLAZER: { rotulo: 'Blazer', marca: 'CHEVROLET' },
  CHEVROLET_BOLT: { rotulo: 'Bolt', marca: 'CHEVROLET' },
  CHEVROLET_BONANZA: { rotulo: 'Bonanza', marca: 'CHEVROLET' },
  CHEVROLET_BRASINCA: { rotulo: 'Brasinca', marca: 'CHEVROLET' },
  CHEVROLET_C10: { rotulo: 'C10', marca: 'CHEVROLET' },
  CHEVROLET_C20: { rotulo: 'C20', marca: 'CHEVROLET' },
  CHEVROLET_CALIBRA: { rotulo: 'Calibra', marca: 'CHEVROLET' },
  CHEVROLET_CAMARO: { rotulo: 'Camaro', marca: 'CHEVROLET' },
  CHEVROLET_CAPRICE: { rotulo: 'Caprice', marca: 'CHEVROLET' },
  CHEVROLET_CAPTIVA: { rotulo: 'Captiva', marca: 'CHEVROLET' },
  CHEVROLET_CARAVAN: { rotulo: 'Caravan', marca: 'CHEVROLET' },
  CHEVROLET_CAVALIER: { rotulo: 'Cavalier', marca: 'CHEVROLET' },
  CHEVROLET_CELTA: { rotulo: 'Celta', marca: 'CHEVROLET' },
  CHEVROLET_CHEVETTE: { rotulo: 'Chevette', marca: 'CHEVROLET' },
  CHEVROLET_CHEVY_500: { rotulo: 'Chevy 500', marca: 'CHEVROLET' },
  CHEVROLET_CHEYENNE: { rotulo: 'Cheyenne', marca: 'CHEVROLET' },
  CHEVROLET_CLASSIC: { rotulo: 'Classic', marca: 'CHEVROLET' },
  CHEVROLET_COBALT: { rotulo: 'Cobalt', marca: 'CHEVROLET' },
  CHEVROLET_CORSA: { rotulo: 'Corsa', marca: 'CHEVROLET' },
  CHEVROLET_CORVETTE: { rotulo: 'Corvette', marca: 'CHEVROLET' },
  CHEVROLET_CRUZE: { rotulo: 'Cruze', marca: 'CHEVROLET' },
  CHEVROLET_D10: { rotulo: 'D10', marca: 'CHEVROLET' },
  CHEVROLET_D20: { rotulo: 'D20', marca: 'CHEVROLET' },
  CHEVROLET_EQUINOX: { rotulo: 'Equinox', marca: 'CHEVROLET' },
  CHEVROLET_IMPALA: { rotulo: 'Impala', marca: 'CHEVROLET' },
  CHEVROLET_IPANEMA: { rotulo: 'Ipanema', marca: 'CHEVROLET' },
  CHEVROLET_JOY: { rotulo: 'Joy', marca: 'CHEVROLET' },
  CHEVROLET_KADETT: { rotulo: 'Kadett', marca: 'CHEVROLET' },
  CHEVROLET_LUMINA: { rotulo: 'Lumina', marca: 'CHEVROLET' },
  CHEVROLET_MALIBU: { rotulo: 'Malibu', marca: 'CHEVROLET' },
  CHEVROLET_MARAJO: { rotulo: 'Marajó', marca: 'CHEVROLET' },
  CHEVROLET_MERIVA: { rotulo: 'Meriva', marca: 'CHEVROLET' },
  CHEVROLET_MONTANA: { rotulo: 'Montana', marca: 'CHEVROLET' },
  CHEVROLET_MONZA: { rotulo: 'Monza', marca: 'CHEVROLET' },
  CHEVROLET_OMEGA: { rotulo: 'Omega', marca: 'CHEVROLET' },
  CHEVROLET_ONIX: { rotulo: 'Onix', marca: 'CHEVROLET' },
  CHEVROLET_ONIX_PLUS: { rotulo: 'Onix Plus', marca: 'CHEVROLET' },
  CHEVROLET_OPALA: { rotulo: 'Opala', marca: 'CHEVROLET' },
  CHEVROLET_PRISMA: { rotulo: 'Prisma', marca: 'CHEVROLET' },
  CHEVROLET_S10: { rotulo: 'S10', marca: 'CHEVROLET' },
  CHEVROLET_SATURN: { rotulo: 'Saturn', marca: 'CHEVROLET' },
  CHEVROLET_SIERRA: { rotulo: 'Sierra', marca: 'CHEVROLET' },
  CHEVROLET_SILVERADO: { rotulo: 'Silverado', marca: 'CHEVROLET' },
  CHEVROLET_SONIC: { rotulo: 'Sonic', marca: 'CHEVROLET' },
  CHEVROLET_SONOMA: { rotulo: 'Sonoma', marca: 'CHEVROLET' },
  CHEVROLET_SPACEVAN: { rotulo: 'SpaceVan', marca: 'CHEVROLET' },
  CHEVROLET_SPARK: { rotulo: 'Spark', marca: 'CHEVROLET' },
  CHEVROLET_SPIN: { rotulo: 'Spin', marca: 'CHEVROLET' },
  CHEVROLET_SS10: { rotulo: 'SS10', marca: 'CHEVROLET' },
  CHEVROLET_SUBURBAN: { rotulo: 'Suburban', marca: 'CHEVROLET' },
  CHEVROLET_SUPREMA: { rotulo: 'Suprema', marca: 'CHEVROLET' },
  CHEVROLET_SYCLONE: { rotulo: 'Syclone', marca: 'CHEVROLET' },
  CHEVROLET_TIGRA: { rotulo: 'Tigra', marca: 'CHEVROLET' },
  CHEVROLET_TRACKER: { rotulo: 'Tracker', marca: 'CHEVROLET' },
  CHEVROLET_TRAFIC: { rotulo: 'Trafic', marca: 'CHEVROLET' },
  CHEVROLET_TRAILBLAZER: { rotulo: 'Trailblazer', marca: 'CHEVROLET' },
  CHEVROLET_VECTRA: { rotulo: 'Vectra', marca: 'CHEVROLET' },
  CHEVROLET_VERANEIO: { rotulo: 'Veraneio', marca: 'CHEVROLET' },
  CHEVROLET_ZAFIRA: { rotulo: 'Zafira', marca: 'CHEVROLET' },
  // Chrysler
  CHRYSLER_300C: { rotulo: '300C', marca: 'CHRYSLER' },
  CHRYSLER_CARAVAN: { rotulo: 'Caravan', marca: 'CHRYSLER' },
  CHRYSLER_CIRRUS: { rotulo: 'Cirrus', marca: 'CHRYSLER' },
  CHRYSLER_GRAND_CARAVAN: { rotulo: 'Grand Caravan', marca: 'CHRYSLER' },
  CHRYSLER_LE_BARON: { rotulo: 'Le Baron', marca: 'CHRYSLER' },
  CHRYSLER_NEON: { rotulo: 'Neon', marca: 'CHRYSLER' },
  CHRYSLER_PT_CRUISER: { rotulo: 'PT Cruiser', marca: 'CHRYSLER' },
  CHRYSLER_SEBRING: { rotulo: 'Sebring', marca: 'CHRYSLER' },
  CHRYSLER_STRATUS: { rotulo: 'Stratus', marca: 'CHRYSLER' },
  CHRYSLER_TOWN_COUNTRY: { rotulo: 'Town & Country', marca: 'CHRYSLER' },
  CHRYSLER_VISION: { rotulo: 'Vision', marca: 'CHRYSLER' },
  // Citroën
  CITROEN_AIRCROSS: { rotulo: 'Aircross', marca: 'CITROEN' },
  CITROEN_AX: { rotulo: 'AX', marca: 'CITROEN' },
  CITROEN_BASALT: { rotulo: 'Basalt', marca: 'CITROEN' },
  CITROEN_BERLINGO: { rotulo: 'Berlingo', marca: 'CITROEN' },
  CITROEN_BX: { rotulo: 'BX', marca: 'CITROEN' },
  CITROEN_C3: { rotulo: 'C3', marca: 'CITROEN' },
  CITROEN_C3_AIRCROSS: { rotulo: 'C3 Aircross', marca: 'CITROEN' },
  CITROEN_C3_PICASSO: { rotulo: 'C3 Picasso', marca: 'CITROEN' },
  CITROEN_C4: { rotulo: 'C4', marca: 'CITROEN' },
  CITROEN_C4_CACTUS: { rotulo: 'C4 Cactus', marca: 'CITROEN' },
  CITROEN_C4_LOUNGE: { rotulo: 'C4 Lounge', marca: 'CITROEN' },
  CITROEN_C4_PALLAS: { rotulo: 'C4 Pallas', marca: 'CITROEN' },
  CITROEN_C4_PICASSO: { rotulo: 'C4 Picasso', marca: 'CITROEN' },
  CITROEN_C5: { rotulo: 'C5', marca: 'CITROEN' },
  CITROEN_C5_AIRCROSS: { rotulo: 'C5 Aircross', marca: 'CITROEN' },
  CITROEN_C6: { rotulo: 'C6', marca: 'CITROEN' },
  CITROEN_C8: { rotulo: 'C8', marca: 'CITROEN' },
  CITROEN_DS3: { rotulo: 'DS3', marca: 'CITROEN' },
  CITROEN_DS4: { rotulo: 'DS4', marca: 'CITROEN' },
  CITROEN_DS5: { rotulo: 'DS5', marca: 'CITROEN' },
  CITROEN_E_JUMPY: { rotulo: 'ë-Jumpy', marca: 'CITROEN' },
  CITROEN_EVASION: { rotulo: 'Evasion', marca: 'CITROEN' },
  CITROEN_GRAND_C4_PICASSO: { rotulo: 'Grand C4 Picasso', marca: 'CITROEN' },
  CITROEN_JUMPER: { rotulo: 'Jumper', marca: 'CITROEN' },
  CITROEN_JUMPY: { rotulo: 'Jumpy', marca: 'CITROEN' },
  CITROEN_XANTIA: { rotulo: 'Xantia', marca: 'CITROEN' },
  CITROEN_XM: { rotulo: 'XM', marca: 'CITROEN' },
  CITROEN_XSARA: { rotulo: 'Xsara', marca: 'CITROEN' },
  CITROEN_XSARA_PICASSO: { rotulo: 'Xsara Picasso', marca: 'CITROEN' },
  CITROEN_ZX: { rotulo: 'ZX', marca: 'CITROEN' },
  // Cross Lander
  CROSS_LANDER_CL_244: { rotulo: 'CL-244', marca: 'CROSS_LANDER' },
  CROSS_LANDER_CL_330: { rotulo: 'CL-330', marca: 'CROSS_LANDER' },
  // D2D Motors
  D2D_MOTORS_BUGGY: { rotulo: 'Buggy', marca: 'D2D_MOTORS' },
  // Daewoo
  DAEWOO_ESPERO: { rotulo: 'Espero', marca: 'DAEWOO' },
  DAEWOO_LANOS: { rotulo: 'Lanos', marca: 'DAEWOO' },
  DAEWOO_LEGANZA: { rotulo: 'Leganza', marca: 'DAEWOO' },
  DAEWOO_NUBIRA: { rotulo: 'Nubira', marca: 'DAEWOO' },
  DAEWOO_PRINCE: { rotulo: 'Prince', marca: 'DAEWOO' },
  DAEWOO_RACER: { rotulo: 'Racer', marca: 'DAEWOO' },
  DAEWOO_SUPER_SALON: { rotulo: 'Super Salon', marca: 'DAEWOO' },
  DAEWOO_TICO: { rotulo: 'Tico', marca: 'DAEWOO' },
  // Daihatsu
  DAIHATSU_APPLAUSE: { rotulo: 'Applause', marca: 'DAIHATSU' },
  DAIHATSU_CHARADE: { rotulo: 'Charade', marca: 'DAIHATSU' },
  DAIHATSU_CUORE: { rotulo: 'Cuore', marca: 'DAIHATSU' },
  DAIHATSU_FEROZA: { rotulo: 'Feroza', marca: 'DAIHATSU' },
  DAIHATSU_GRAN_MOVE: { rotulo: 'Gran Move', marca: 'DAIHATSU' },
  DAIHATSU_MOVE: { rotulo: 'Move', marca: 'DAIHATSU' },
  DAIHATSU_TERIOS: { rotulo: 'Terios', marca: 'DAIHATSU' },
  // Denza
  DENZA_B5: { rotulo: 'B5', marca: 'DENZA' },
  DENZA_D9: { rotulo: 'D9', marca: 'DENZA' },
  DENZA_Z9: { rotulo: 'Z9', marca: 'DENZA' },
  // DFSK
  DFSK_EC31: { rotulo: 'EC31', marca: 'DFSK' },
  DFSK_EC35: { rotulo: 'EC35', marca: 'DFSK' },
  // DKW-Vemag
  DKW_VEMAG_BELCAR: { rotulo: 'Belcar', marca: 'DKW_VEMAG' },
  DKW_VEMAG_CANDANGO: { rotulo: 'Candango', marca: 'DKW_VEMAG' },
  DKW_VEMAG_FISSORE: { rotulo: 'Fissore', marca: 'DKW_VEMAG' },
  DKW_VEMAG_VEMAGUET: { rotulo: 'Vemaguet', marca: 'DKW_VEMAG' },
  // Dodge
  DODGE_AVENGER: { rotulo: 'Avenger', marca: 'DODGE' },
  DODGE_CHALLENGER: { rotulo: 'Challenger', marca: 'DODGE' },
  DODGE_CHARGER: { rotulo: 'Charger', marca: 'DODGE' },
  DODGE_DAKOTA: { rotulo: 'Dakota', marca: 'DODGE' },
  DODGE_DART: { rotulo: 'Dart', marca: 'DODGE' },
  DODGE_DURANGO: { rotulo: 'Durango', marca: 'DODGE' },
  DODGE_INTREPID: { rotulo: 'Intrepid', marca: 'DODGE' },
  DODGE_JOURNEY: { rotulo: 'Journey', marca: 'DODGE' },
  DODGE_MAGNUM: { rotulo: 'Magnum', marca: 'DODGE' },
  DODGE_POLARA: { rotulo: 'Polara', marca: 'DODGE' },
  DODGE_RAM: { rotulo: 'Ram', marca: 'DODGE' },
  DODGE_STEALTH: { rotulo: 'Stealth', marca: 'DODGE' },
  DODGE_VIPER: { rotulo: 'Viper', marca: 'DODGE' },
  // Effa
  EFFA_K01: { rotulo: 'K01', marca: 'EFFA' },
  EFFA_K02: { rotulo: 'K02', marca: 'EFFA' },
  EFFA_M_100: { rotulo: 'M-100', marca: 'EFFA' },
  EFFA_PLUTUS: { rotulo: 'Plutus', marca: 'EFFA' },
  EFFA_START: { rotulo: 'Start', marca: 'EFFA' },
  EFFA_ULC: { rotulo: 'ULC', marca: 'EFFA' },
  EFFA_V21: { rotulo: 'V21', marca: 'EFFA' },
  EFFA_V22: { rotulo: 'V22', marca: 'EFFA' },
  EFFA_V25: { rotulo: 'V25', marca: 'EFFA' },
  // Engesa
  ENGESA_ENGESA_4X4: { rotulo: 'Engesa 4x4', marca: 'ENGESA' },
  // Envemo
  ENVEMO_CAMPER: { rotulo: 'Camper', marca: 'ENVEMO' },
  ENVEMO_MASTER: { rotulo: 'Master', marca: 'ENVEMO' },
  // Ferrari
  FERRARI_12CILINDRI: { rotulo: '12Cilindri', marca: 'FERRARI' },
  FERRARI_296_GTB: { rotulo: '296 GTB', marca: 'FERRARI' },
  FERRARI_348: { rotulo: '348', marca: 'FERRARI' },
  FERRARI_360: { rotulo: '360', marca: 'FERRARI' },
  FERRARI_456: { rotulo: '456', marca: 'FERRARI' },
  FERRARI_458: { rotulo: '458', marca: 'FERRARI' },
  FERRARI_488: { rotulo: '488', marca: 'FERRARI' },
  FERRARI_550: { rotulo: '550', marca: 'FERRARI' },
  FERRARI_575M: { rotulo: '575M', marca: 'FERRARI' },
  FERRARI_599: { rotulo: '599', marca: 'FERRARI' },
  FERRARI_612: { rotulo: '612', marca: 'FERRARI' },
  FERRARI_812: { rotulo: '812', marca: 'FERRARI' },
  FERRARI_849_TESTAROSSA: { rotulo: '849 Testarossa', marca: 'FERRARI' },
  FERRARI_AMALFI: { rotulo: 'Amalfi', marca: 'FERRARI' },
  FERRARI_CALIFORNIA: { rotulo: 'California', marca: 'FERRARI' },
  FERRARI_F8: { rotulo: 'F8', marca: 'FERRARI' },
  FERRARI_F12: { rotulo: 'F12', marca: 'FERRARI' },
  FERRARI_F40: { rotulo: 'F40', marca: 'FERRARI' },
  FERRARI_F355: { rotulo: 'F355', marca: 'FERRARI' },
  FERRARI_F430: { rotulo: 'F430', marca: 'FERRARI' },
  FERRARI_FF: { rotulo: 'FF', marca: 'FERRARI' },
  FERRARI_GTC4LUSSO: { rotulo: 'GTC4Lusso', marca: 'FERRARI' },
  FERRARI_PORTOFINO: { rotulo: 'Portofino', marca: 'FERRARI' },
  FERRARI_PUROSANGUE: { rotulo: 'Purosangue', marca: 'FERRARI' },
  FERRARI_ROMA: { rotulo: 'Roma', marca: 'FERRARI' },
  FERRARI_SF90: { rotulo: 'SF90', marca: 'FERRARI' },
  FERRARI_TESTAROSSA: { rotulo: 'Testarossa', marca: 'FERRARI' },
  // Fever
  FEVER_NEXTEM: { rotulo: 'Nextem', marca: 'FEVER' },
  // Fiat
  FIAT_147: { rotulo: '147', marca: 'FIAT' },
  FIAT_500: { rotulo: '500', marca: 'FIAT' },
  FIAT_500E: { rotulo: '500e', marca: 'FIAT' },
  FIAT_ARGO: { rotulo: 'Argo', marca: 'FIAT' },
  FIAT_BRAVA: { rotulo: 'Brava', marca: 'FIAT' },
  FIAT_BRAVO: { rotulo: 'Bravo', marca: 'FIAT' },
  FIAT_CINQUECENTO: { rotulo: 'Cinquecento', marca: 'FIAT' },
  FIAT_COUPE: { rotulo: 'Coupé', marca: 'FIAT' },
  FIAT_CRONOS: { rotulo: 'Cronos', marca: 'FIAT' },
  FIAT_DOBLO: { rotulo: 'Doblò', marca: 'FIAT' },
  FIAT_DUCATO: { rotulo: 'Ducato', marca: 'FIAT' },
  FIAT_DUNA: { rotulo: 'Duna', marca: 'FIAT' },
  FIAT_E_SCUDO: { rotulo: 'E-Scudo', marca: 'FIAT' },
  FIAT_ELBA: { rotulo: 'Elba', marca: 'FIAT' },
  FIAT_FASTBACK: { rotulo: 'Fastback', marca: 'FIAT' },
  FIAT_FIORINO: { rotulo: 'Fiorino', marca: 'FIAT' },
  FIAT_FREEMONT: { rotulo: 'Freemont', marca: 'FIAT' },
  FIAT_GRAND_SIENA: { rotulo: 'Grand Siena', marca: 'FIAT' },
  FIAT_IDEA: { rotulo: 'Idea', marca: 'FIAT' },
  FIAT_LINEA: { rotulo: 'Linea', marca: 'FIAT' },
  FIAT_MAREA: { rotulo: 'Marea', marca: 'FIAT' },
  FIAT_MOBI: { rotulo: 'Mobi', marca: 'FIAT' },
  FIAT_OGGI: { rotulo: 'Oggi', marca: 'FIAT' },
  FIAT_PALIO: { rotulo: 'Palio', marca: 'FIAT' },
  FIAT_PALIO_WEEKEND: { rotulo: 'Palio Weekend', marca: 'FIAT' },
  FIAT_PANORAMA: { rotulo: 'Panorama', marca: 'FIAT' },
  FIAT_PREMIO: { rotulo: 'Prêmio', marca: 'FIAT' },
  FIAT_PULSE: { rotulo: 'Pulse', marca: 'FIAT' },
  FIAT_PUNTO: { rotulo: 'Punto', marca: 'FIAT' },
  FIAT_SCUDO: { rotulo: 'Scudo', marca: 'FIAT' },
  FIAT_SIENA: { rotulo: 'Siena', marca: 'FIAT' },
  FIAT_SPAZIO: { rotulo: 'Spazio', marca: 'FIAT' },
  FIAT_STILO: { rotulo: 'Stilo', marca: 'FIAT' },
  FIAT_STRADA: { rotulo: 'Strada', marca: 'FIAT' },
  FIAT_TEMPRA: { rotulo: 'Tempra', marca: 'FIAT' },
  FIAT_TIPO: { rotulo: 'Tipo', marca: 'FIAT' },
  FIAT_TITANO: { rotulo: 'Titano', marca: 'FIAT' },
  FIAT_TORO: { rotulo: 'Toro', marca: 'FIAT' },
  FIAT_UNO: { rotulo: 'Uno', marca: 'FIAT' },
  // Fibravan
  FIBRAVAN_BUGGY: { rotulo: 'Buggy', marca: 'FIBRAVAN' },
  // Ford
  FORD_AEROSTAR: { rotulo: 'Aerostar', marca: 'FORD' },
  FORD_ASPIRE: { rotulo: 'Aspire', marca: 'FORD' },
  FORD_BELINA: { rotulo: 'Belina', marca: 'FORD' },
  FORD_BRONCO: { rotulo: 'Bronco', marca: 'FORD' },
  FORD_BRONCO_SPORT: { rotulo: 'Bronco Sport', marca: 'FORD' },
  FORD_CLUB_WAGON: { rotulo: 'Club Wagon', marca: 'FORD' },
  FORD_CONTOUR: { rotulo: 'Contour', marca: 'FORD' },
  FORD_CORCEL: { rotulo: 'Corcel', marca: 'FORD' },
  FORD_CORCEL_II: { rotulo: 'Corcel II', marca: 'FORD' },
  FORD_COURIER: { rotulo: 'Courier', marca: 'FORD' },
  FORD_CROWN_VICTORIA: { rotulo: 'Crown Victoria', marca: 'FORD' },
  FORD_DEL_REY: { rotulo: 'Del Rey', marca: 'FORD' },
  FORD_E_TRANSIT: { rotulo: 'E-Transit', marca: 'FORD' },
  FORD_ECOSPORT: { rotulo: 'EcoSport', marca: 'FORD' },
  FORD_EDGE: { rotulo: 'Edge', marca: 'FORD' },
  FORD_ESCORT: { rotulo: 'Escort', marca: 'FORD' },
  FORD_EXPEDITION: { rotulo: 'Expedition', marca: 'FORD' },
  FORD_EXPLORER: { rotulo: 'Explorer', marca: 'FORD' },
  FORD_F_100: { rotulo: 'F-100', marca: 'FORD' },
  FORD_F_150: { rotulo: 'F-150', marca: 'FORD' },
  FORD_F_250: { rotulo: 'F-250', marca: 'FORD' },
  FORD_F_1000: { rotulo: 'F-1000', marca: 'FORD' },
  FORD_FIESTA: { rotulo: 'Fiesta', marca: 'FORD' },
  FORD_FOCUS: { rotulo: 'Focus', marca: 'FORD' },
  FORD_FURGLAINE: { rotulo: 'Furglaine', marca: 'FORD' },
  FORD_FUSION: { rotulo: 'Fusion', marca: 'FORD' },
  FORD_GALAXIE: { rotulo: 'Galaxie', marca: 'FORD' },
  FORD_IBIZA: { rotulo: 'Ibiza', marca: 'FORD' },
  FORD_KA: { rotulo: 'Ka', marca: 'FORD' },
  FORD_LANDAU: { rotulo: 'Landau', marca: 'FORD' },
  FORD_MAVERICK: { rotulo: 'Maverick', marca: 'FORD' },
  FORD_MODELO_A: { rotulo: 'Modelo A', marca: 'FORD' },
  FORD_MODELO_T: { rotulo: 'Modelo T', marca: 'FORD' },
  FORD_MONDEO: { rotulo: 'Mondeo', marca: 'FORD' },
  FORD_MUSTANG: { rotulo: 'Mustang', marca: 'FORD' },
  FORD_MUSTANG_MACH_E: { rotulo: 'Mustang Mach-E', marca: 'FORD' },
  FORD_PAMPA: { rotulo: 'Pampa', marca: 'FORD' },
  FORD_PROBE: { rotulo: 'Probe', marca: 'FORD' },
  FORD_RANGER: { rotulo: 'Ranger', marca: 'FORD' },
  FORD_ROYALE: { rotulo: 'Royale', marca: 'FORD' },
  FORD_TAURUS: { rotulo: 'Taurus', marca: 'FORD' },
  FORD_TERRITORY: { rotulo: 'Territory', marca: 'FORD' },
  FORD_THUNDERBIRD: { rotulo: 'Thunderbird', marca: 'FORD' },
  FORD_TRANSIT: { rotulo: 'Transit', marca: 'FORD' },
  FORD_VERONA: { rotulo: 'Verona', marca: 'FORD' },
  FORD_VERSAILLES: { rotulo: 'Versailles', marca: 'FORD' },
  FORD_WINDSTAR: { rotulo: 'Windstar', marca: 'FORD' },
  // Foton
  FOTON_AUMARK: { rotulo: 'Aumark', marca: 'FOTON' },
  FOTON_ETOANO: { rotulo: 'eToano', marca: 'FOTON' },
  FOTON_EVIEW: { rotulo: 'eView', marca: 'FOTON' },
  FOTON_EWONDER: { rotulo: 'eWonder', marca: 'FOTON' },
  FOTON_MINITRUCK: { rotulo: 'Minitruck', marca: 'FOTON' },
  FOTON_TUNLAND: { rotulo: 'Tunland', marca: 'FOTON' },
  FOTON_WONDER: { rotulo: 'Wonder', marca: 'FOTON' },
  // Fyber
  FYBER_BUGGY: { rotulo: 'Buggy', marca: 'FYBER' },
  // GAC
  GAC_AION: { rotulo: 'Aion', marca: 'GAC' },
  GAC_GS3: { rotulo: 'GS3', marca: 'GAC' },
  GAC_GS4: { rotulo: 'GS4', marca: 'GAC' },
  GAC_GS9: { rotulo: 'GS9', marca: 'GAC' },
  GAC_HYPTEC: { rotulo: 'Hyptec', marca: 'GAC' },
  // Geely
  GEELY_EC7: { rotulo: 'EC7', marca: 'GEELY' },
  GEELY_EX2: { rotulo: 'EX2', marca: 'GEELY' },
  GEELY_EX5: { rotulo: 'EX5', marca: 'GEELY' },
  GEELY_GC2: { rotulo: 'GC2', marca: 'GEELY' },
  // Gurgel
  GURGEL_BR_800: { rotulo: 'BR-800', marca: 'GURGEL' },
  GURGEL_CARAJAS: { rotulo: 'Carajás', marca: 'GURGEL' },
  GURGEL_ITAIPU: { rotulo: 'Itaipu', marca: 'GURGEL' },
  GURGEL_SUPERMINI: { rotulo: 'Supermini', marca: 'GURGEL' },
  GURGEL_X_12: { rotulo: 'X-12', marca: 'GURGEL' },
  GURGEL_X_15: { rotulo: 'X-15', marca: 'GURGEL' },
  GURGEL_XAVANTE: { rotulo: 'Xavante', marca: 'GURGEL' },
  // GWM
  GWM_HAVAL_H6: { rotulo: 'Haval H6', marca: 'GWM' },
  GWM_HAVAL_H9: { rotulo: 'Haval H9', marca: 'GWM' },
  GWM_HAVAL_JOLION: { rotulo: 'Haval Jolion', marca: 'GWM' },
  GWM_HOVER: { rotulo: 'Hover', marca: 'GWM' },
  GWM_ORA_03: { rotulo: 'Ora 03', marca: 'GWM' },
  GWM_POER: { rotulo: 'Poer', marca: 'GWM' },
  GWM_TANK_300: { rotulo: 'Tank 300', marca: 'GWM' },
  GWM_WEY: { rotulo: 'Wey', marca: 'GWM' },
  // Hafei
  HAFEI_TOWNER: { rotulo: 'Towner', marca: 'HAFEI' },
  // Hitech Electric
  HITECH_ELECTRIC_DELIVERY: { rotulo: 'Delivery', marca: 'HITECH_ELECTRIC' },
  HITECH_ELECTRIC_E_WORK: { rotulo: 'E-Work', marca: 'HITECH_ELECTRIC' },
  HITECH_ELECTRIC_E_CO: { rotulo: 'e.co', marca: 'HITECH_ELECTRIC' },
  HITECH_ELECTRIC_E_CO_CARGO: { rotulo: 'e.co Cargo', marca: 'HITECH_ELECTRIC' },
  HITECH_ELECTRIC_E_CO_TRUCK: { rotulo: 'e.co Truck', marca: 'HITECH_ELECTRIC' },
  // Honda
  HONDA_ACCORD: { rotulo: 'Accord', marca: 'HONDA' },
  HONDA_CITY: { rotulo: 'City', marca: 'HONDA' },
  HONDA_CIVIC: { rotulo: 'Civic', marca: 'HONDA' },
  HONDA_CR_V: { rotulo: 'CR-V', marca: 'HONDA' },
  HONDA_FIT: { rotulo: 'Fit', marca: 'HONDA' },
  HONDA_HR_V: { rotulo: 'HR-V', marca: 'HONDA' },
  HONDA_INTEGRA: { rotulo: 'Integra', marca: 'HONDA' },
  HONDA_NSX: { rotulo: 'NSX', marca: 'HONDA' },
  HONDA_ODYSSEY: { rotulo: 'Odyssey', marca: 'HONDA' },
  HONDA_PASSPORT: { rotulo: 'Passport', marca: 'HONDA' },
  HONDA_PRELUDE: { rotulo: 'Prelude', marca: 'HONDA' },
  HONDA_S2000: { rotulo: 'S2000', marca: 'HONDA' },
  HONDA_WR_V: { rotulo: 'WR-V', marca: 'HONDA' },
  HONDA_ZR_V: { rotulo: 'ZR-V', marca: 'HONDA' },
  // Hyundai
  HYUNDAI_ACCENT: { rotulo: 'Accent', marca: 'HYUNDAI' },
  HYUNDAI_ATOS: { rotulo: 'Atos', marca: 'HYUNDAI' },
  HYUNDAI_AZERA: { rotulo: 'Azera', marca: 'HYUNDAI' },
  HYUNDAI_COUPE: { rotulo: 'Coupe', marca: 'HYUNDAI' },
  HYUNDAI_CRETA: { rotulo: 'Creta', marca: 'HYUNDAI' },
  HYUNDAI_ELANTRA: { rotulo: 'Elantra', marca: 'HYUNDAI' },
  HYUNDAI_EQUUS: { rotulo: 'Equus', marca: 'HYUNDAI' },
  HYUNDAI_EXCEL: { rotulo: 'Excel', marca: 'HYUNDAI' },
  HYUNDAI_GALLOPER: { rotulo: 'Galloper', marca: 'HYUNDAI' },
  HYUNDAI_GENESIS: { rotulo: 'Genesis', marca: 'HYUNDAI' },
  HYUNDAI_GRAND_SANTA_FE: { rotulo: 'Grand Santa Fe', marca: 'HYUNDAI' },
  HYUNDAI_H1: { rotulo: 'H1', marca: 'HYUNDAI' },
  HYUNDAI_H100: { rotulo: 'H100', marca: 'HYUNDAI' },
  HYUNDAI_HB20: { rotulo: 'HB20', marca: 'HYUNDAI' },
  HYUNDAI_HB20S: { rotulo: 'HB20S', marca: 'HYUNDAI' },
  HYUNDAI_HB20X: { rotulo: 'HB20X', marca: 'HYUNDAI' },
  HYUNDAI_HR: { rotulo: 'HR', marca: 'HYUNDAI' },
  HYUNDAI_I20: { rotulo: 'i20', marca: 'HYUNDAI' },
  HYUNDAI_I30: { rotulo: 'i30', marca: 'HYUNDAI' },
  HYUNDAI_IONIQ: { rotulo: 'Ioniq', marca: 'HYUNDAI' },
  HYUNDAI_IONIQ_5: { rotulo: 'Ioniq 5', marca: 'HYUNDAI' },
  HYUNDAI_IX35: { rotulo: 'ix35', marca: 'HYUNDAI' },
  HYUNDAI_KONA: { rotulo: 'Kona', marca: 'HYUNDAI' },
  HYUNDAI_MATRIX: { rotulo: 'Matrix', marca: 'HYUNDAI' },
  HYUNDAI_PALISADE: { rotulo: 'Palisade', marca: 'HYUNDAI' },
  HYUNDAI_PORTER: { rotulo: 'Porter', marca: 'HYUNDAI' },
  HYUNDAI_SANTA_FE: { rotulo: 'Santa Fe', marca: 'HYUNDAI' },
  HYUNDAI_SCOUPE: { rotulo: 'Scoupe', marca: 'HYUNDAI' },
  HYUNDAI_SONATA: { rotulo: 'Sonata', marca: 'HYUNDAI' },
  HYUNDAI_TERRACAN: { rotulo: 'Terracan', marca: 'HYUNDAI' },
  HYUNDAI_TRAJET: { rotulo: 'Trajet', marca: 'HYUNDAI' },
  HYUNDAI_TUCSON: { rotulo: 'Tucson', marca: 'HYUNDAI' },
  HYUNDAI_VELOSTER: { rotulo: 'Veloster', marca: 'HYUNDAI' },
  HYUNDAI_VERA_CRUZ: { rotulo: 'Vera Cruz', marca: 'HYUNDAI' },
  // Isuzu
  ISUZU_AMIGO: { rotulo: 'Amigo', marca: 'ISUZU' },
  ISUZU_HOMBRE: { rotulo: 'Hombre', marca: 'ISUZU' },
  ISUZU_RODEO: { rotulo: 'Rodeo', marca: 'ISUZU' },
  // Iveco
  IVECO_DAILY: { rotulo: 'Daily', marca: 'IVECO' },
  // JAC
  JAC_E_J7: { rotulo: 'E-J7', marca: 'JAC' },
  JAC_E_JS1: { rotulo: 'E-JS1', marca: 'JAC' },
  JAC_E_JS4: { rotulo: 'E-JS4', marca: 'JAC' },
  JAC_E_JT3_5: { rotulo: 'E-JT3.5', marca: 'JAC' },
  JAC_E_JV5_5: { rotulo: 'E-JV5.5', marca: 'JAC' },
  JAC_E_JV7L: { rotulo: 'E-JV7L', marca: 'JAC' },
  JAC_E_JV12: { rotulo: 'E-JV12', marca: 'JAC' },
  JAC_HUNTER: { rotulo: 'Hunter', marca: 'JAC' },
  JAC_IEV: { rotulo: 'iEV', marca: 'JAC' },
  JAC_J2: { rotulo: 'J2', marca: 'JAC' },
  JAC_J3: { rotulo: 'J3', marca: 'JAC' },
  JAC_J5: { rotulo: 'J5', marca: 'JAC' },
  JAC_J6: { rotulo: 'J6', marca: 'JAC' },
  JAC_T5: { rotulo: 'T5', marca: 'JAC' },
  JAC_T6: { rotulo: 'T6', marca: 'JAC' },
  JAC_T8: { rotulo: 'T8', marca: 'JAC' },
  JAC_T40: { rotulo: 'T40', marca: 'JAC' },
  JAC_T50: { rotulo: 'T50', marca: 'JAC' },
  JAC_T60: { rotulo: 'T60', marca: 'JAC' },
  JAC_T80: { rotulo: 'T80', marca: 'JAC' },
  JAC_V260: { rotulo: 'V260', marca: 'JAC' },
  // Jaecoo
  JAECOO_5: { rotulo: '5', marca: 'JAECOO' },
  JAECOO_7: { rotulo: '7', marca: 'JAECOO' },
  // Jaguar
  JAGUAR_DAIMLER: { rotulo: 'Daimler', marca: 'JAGUAR' },
  JAGUAR_E_PACE: { rotulo: 'E-Pace', marca: 'JAGUAR' },
  JAGUAR_E_TYPE: { rotulo: 'E-Type', marca: 'JAGUAR' },
  JAGUAR_F_PACE: { rotulo: 'F-Pace', marca: 'JAGUAR' },
  JAGUAR_F_TYPE: { rotulo: 'F-Type', marca: 'JAGUAR' },
  JAGUAR_I_PACE: { rotulo: 'I-Pace', marca: 'JAGUAR' },
  JAGUAR_S_TYPE: { rotulo: 'S-Type', marca: 'JAGUAR' },
  JAGUAR_X_TYPE: { rotulo: 'X-Type', marca: 'JAGUAR' },
  JAGUAR_XE: { rotulo: 'XE', marca: 'JAGUAR' },
  JAGUAR_XF: { rotulo: 'XF', marca: 'JAGUAR' },
  JAGUAR_XFR: { rotulo: 'XFR', marca: 'JAGUAR' },
  JAGUAR_XJ: { rotulo: 'XJ', marca: 'JAGUAR' },
  JAGUAR_XJR: { rotulo: 'XJR', marca: 'JAGUAR' },
  JAGUAR_XJS: { rotulo: 'XJS', marca: 'JAGUAR' },
  JAGUAR_XK: { rotulo: 'XK', marca: 'JAGUAR' },
  JAGUAR_XKR: { rotulo: 'XKR', marca: 'JAGUAR' },
  // Jeep
  JEEP_AVENGER: { rotulo: 'Avenger', marca: 'JEEP' },
  JEEP_CHEROKEE: { rotulo: 'Cherokee', marca: 'JEEP' },
  JEEP_COMMANDER: { rotulo: 'Commander', marca: 'JEEP' },
  JEEP_COMPASS: { rotulo: 'Compass', marca: 'JEEP' },
  JEEP_GLADIATOR: { rotulo: 'Gladiator', marca: 'JEEP' },
  JEEP_GRAND_CHEROKEE: { rotulo: 'Grand Cherokee', marca: 'JEEP' },
  JEEP_RENEGADE: { rotulo: 'Renegade', marca: 'JEEP' },
  JEEP_WRANGLER: { rotulo: 'Wrangler', marca: 'JEEP' },
  // Jetour
  JETOUR_S06: { rotulo: 'S06', marca: 'JETOUR' },
  JETOUR_S08: { rotulo: 'S08', marca: 'JETOUR' },
  JETOUR_T1: { rotulo: 'T1', marca: 'JETOUR' },
  JETOUR_T2: { rotulo: 'T2', marca: 'JETOUR' },
  // Jinbei
  JINBEI_TOPIC: { rotulo: 'Topic', marca: 'JINBEI' },
  JINBEI_VKN: { rotulo: 'VKN', marca: 'JINBEI' },
  // JPX
  JPX_JIPE: { rotulo: 'Jipe', marca: 'JPX' },
  JPX_PICAPE: { rotulo: 'Picape', marca: 'JPX' },
  // Kia
  KIA_BESTA: { rotulo: 'Besta', marca: 'KIA' },
  KIA_BONGO: { rotulo: 'Bongo', marca: 'KIA' },
  KIA_CADENZA: { rotulo: 'Cadenza', marca: 'KIA' },
  KIA_CARENS: { rotulo: 'Carens', marca: 'KIA' },
  KIA_CARNIVAL: { rotulo: 'Carnival', marca: 'KIA' },
  KIA_CERATO: { rotulo: 'Cerato', marca: 'KIA' },
  KIA_CERES: { rotulo: 'Ceres', marca: 'KIA' },
  KIA_CLARUS: { rotulo: 'Clarus', marca: 'KIA' },
  KIA_EV5: { rotulo: 'EV5', marca: 'KIA' },
  KIA_EV9: { rotulo: 'EV9', marca: 'KIA' },
  KIA_GRAND_CARNIVAL: { rotulo: 'Grand Carnival', marca: 'KIA' },
  KIA_MAGENTIS: { rotulo: 'Magentis', marca: 'KIA' },
  KIA_MOHAVE: { rotulo: 'Mohave', marca: 'KIA' },
  KIA_NIRO: { rotulo: 'Niro', marca: 'KIA' },
  KIA_OPIRUS: { rotulo: 'Opirus', marca: 'KIA' },
  KIA_OPTIMA: { rotulo: 'Optima', marca: 'KIA' },
  KIA_PICANTO: { rotulo: 'Picanto', marca: 'KIA' },
  KIA_QUORIS: { rotulo: 'Quoris', marca: 'KIA' },
  KIA_RIO: { rotulo: 'Rio', marca: 'KIA' },
  KIA_SEPHIA: { rotulo: 'Sephia', marca: 'KIA' },
  KIA_SHUMA: { rotulo: 'Shuma', marca: 'KIA' },
  KIA_SORENTO: { rotulo: 'Sorento', marca: 'KIA' },
  KIA_SOUL: { rotulo: 'Soul', marca: 'KIA' },
  KIA_SPORTAGE: { rotulo: 'Sportage', marca: 'KIA' },
  KIA_STINGER: { rotulo: 'Stinger', marca: 'KIA' },
  KIA_STONIC: { rotulo: 'Stonic', marca: 'KIA' },
  KIA_TASMAN: { rotulo: 'Tasman', marca: 'KIA' },
  // Lada
  LADA_LAIKA: { rotulo: 'Laika', marca: 'LADA' },
  LADA_NIVA: { rotulo: 'Niva', marca: 'LADA' },
  LADA_SAMARA: { rotulo: 'Samara', marca: 'LADA' },
  // Lamborghini
  LAMBORGHINI_AVENTADOR: { rotulo: 'Aventador', marca: 'LAMBORGHINI' },
  LAMBORGHINI_COUNTACH: { rotulo: 'Countach', marca: 'LAMBORGHINI' },
  LAMBORGHINI_DIABLO: { rotulo: 'Diablo', marca: 'LAMBORGHINI' },
  LAMBORGHINI_GALLARDO: { rotulo: 'Gallardo', marca: 'LAMBORGHINI' },
  LAMBORGHINI_HURACAN: { rotulo: 'Huracán', marca: 'LAMBORGHINI' },
  LAMBORGHINI_MURCIELAGO: { rotulo: 'Murciélago', marca: 'LAMBORGHINI' },
  LAMBORGHINI_REVUELTO: { rotulo: 'Revuelto', marca: 'LAMBORGHINI' },
  LAMBORGHINI_TEMERARIO: { rotulo: 'Temerario', marca: 'LAMBORGHINI' },
  LAMBORGHINI_URUS: { rotulo: 'Urus', marca: 'LAMBORGHINI' },
  // Land Rover
  LAND_ROVER_DEFENDER: { rotulo: 'Defender', marca: 'LAND_ROVER' },
  LAND_ROVER_DISCOVERY: { rotulo: 'Discovery', marca: 'LAND_ROVER' },
  LAND_ROVER_DISCOVERY_SPORT: { rotulo: 'Discovery Sport', marca: 'LAND_ROVER' },
  LAND_ROVER_FREELANDER: { rotulo: 'Freelander', marca: 'LAND_ROVER' },
  LAND_ROVER_RANGE_ROVER: { rotulo: 'Range Rover', marca: 'LAND_ROVER' },
  LAND_ROVER_RANGE_ROVER_EVOQUE: { rotulo: 'Range Rover Evoque', marca: 'LAND_ROVER' },
  LAND_ROVER_RANGE_ROVER_SPORT: { rotulo: 'Range Rover Sport', marca: 'LAND_ROVER' },
  LAND_ROVER_RANGE_ROVER_VELAR: { rotulo: 'Range Rover Velar', marca: 'LAND_ROVER' },
  // Leapmotor
  LEAPMOTOR_B10: { rotulo: 'B10', marca: 'LEAPMOTOR' },
  LEAPMOTOR_C10: { rotulo: 'C10', marca: 'LEAPMOTOR' },
  // Lexus
  LEXUS_CT: { rotulo: 'CT', marca: 'LEXUS' },
  LEXUS_ES: { rotulo: 'ES', marca: 'LEXUS' },
  LEXUS_GS: { rotulo: 'GS', marca: 'LEXUS' },
  LEXUS_IS: { rotulo: 'IS', marca: 'LEXUS' },
  LEXUS_LC: { rotulo: 'LC', marca: 'LEXUS' },
  LEXUS_LS: { rotulo: 'LS', marca: 'LEXUS' },
  LEXUS_NX: { rotulo: 'NX', marca: 'LEXUS' },
  LEXUS_RX: { rotulo: 'RX', marca: 'LEXUS' },
  LEXUS_RZ: { rotulo: 'RZ', marca: 'LEXUS' },
  LEXUS_SC: { rotulo: 'SC', marca: 'LEXUS' },
  LEXUS_UX: { rotulo: 'UX', marca: 'LEXUS' },
  // Lifan
  LIFAN_320: { rotulo: '320', marca: 'LIFAN' },
  LIFAN_530: { rotulo: '530', marca: 'LIFAN' },
  LIFAN_620: { rotulo: '620', marca: 'LIFAN' },
  LIFAN_FOISON: { rotulo: 'Foison', marca: 'LIFAN' },
  LIFAN_X60: { rotulo: 'X60', marca: 'LIFAN' },
  LIFAN_X80: { rotulo: 'X80', marca: 'LIFAN' },
  // Lobini
  LOBINI_H1: { rotulo: 'H1', marca: 'LOBINI' },
  // Lotus
  LOTUS_ELAN: { rotulo: 'Elan', marca: 'LOTUS' },
  LOTUS_ELISE: { rotulo: 'Elise', marca: 'LOTUS' },
  LOTUS_EMIRA: { rotulo: 'Emira', marca: 'LOTUS' },
  LOTUS_ESPRIT: { rotulo: 'Esprit', marca: 'LOTUS' },
  LOTUS_EVORA: { rotulo: 'Evora', marca: 'LOTUS' },
  LOTUS_EXIGE: { rotulo: 'Exige', marca: 'LOTUS' },
  // Mahindra
  MAHINDRA_PIK_UP: { rotulo: 'Pik-Up', marca: 'MAHINDRA' },
  MAHINDRA_SCORPIO: { rotulo: 'Scorpio', marca: 'MAHINDRA' },
  MAHINDRA_SUV: { rotulo: 'SUV', marca: 'MAHINDRA' },
  // Maserati
  MASERATI_222: { rotulo: '222', marca: 'MASERATI' },
  MASERATI_228: { rotulo: '228', marca: 'MASERATI' },
  MASERATI_430: { rotulo: '430', marca: 'MASERATI' },
  MASERATI_3200_GT: { rotulo: '3200 GT', marca: 'MASERATI' },
  MASERATI_COUPE: { rotulo: 'Coupé', marca: 'MASERATI' },
  MASERATI_GHIBLI: { rotulo: 'Ghibli', marca: 'MASERATI' },
  MASERATI_GRANCABRIO: { rotulo: 'GranCabrio', marca: 'MASERATI' },
  MASERATI_GRANSPORT: { rotulo: 'GranSport', marca: 'MASERATI' },
  MASERATI_GRANTURISMO: { rotulo: 'GranTurismo', marca: 'MASERATI' },
  MASERATI_GRECALE: { rotulo: 'Grecale', marca: 'MASERATI' },
  MASERATI_LEVANTE: { rotulo: 'Levante', marca: 'MASERATI' },
  MASERATI_MC20: { rotulo: 'MC20', marca: 'MASERATI' },
  MASERATI_QUATTROPORTE: { rotulo: 'Quattroporte', marca: 'MASERATI' },
  MASERATI_SHAMAL: { rotulo: 'Shamal', marca: 'MASERATI' },
  MASERATI_SPYDER: { rotulo: 'Spyder', marca: 'MASERATI' },
  // Matra
  MATRA_PICK_UP: { rotulo: 'Pick-Up', marca: 'MATRA' },
  // Mazda
  MAZDA_323: { rotulo: '323', marca: 'MAZDA' },
  MAZDA_626: { rotulo: '626', marca: 'MAZDA' },
  MAZDA_929: { rotulo: '929', marca: 'MAZDA' },
  MAZDA_B2200: { rotulo: 'B2200', marca: 'MAZDA' },
  MAZDA_B2500: { rotulo: 'B2500', marca: 'MAZDA' },
  MAZDA_CX_5: { rotulo: 'CX-5', marca: 'MAZDA' },
  MAZDA_MAZDA3: { rotulo: 'Mazda3', marca: 'MAZDA' },
  MAZDA_MILLENIA: { rotulo: 'Millenia', marca: 'MAZDA' },
  MAZDA_MPV: { rotulo: 'MPV', marca: 'MAZDA' },
  MAZDA_MX_3: { rotulo: 'MX-3', marca: 'MAZDA' },
  MAZDA_MX_5: { rotulo: 'MX-5', marca: 'MAZDA' },
  MAZDA_NAVAJO: { rotulo: 'Navajo', marca: 'MAZDA' },
  MAZDA_PROTEGE: { rotulo: 'Protegé', marca: 'MAZDA' },
  MAZDA_RX_7: { rotulo: 'RX-7', marca: 'MAZDA' },
  MAZDA_RX_8: { rotulo: 'RX-8', marca: 'MAZDA' },
  // McLaren
  MCLAREN_540C: { rotulo: '540C', marca: 'MCLAREN' },
  MCLAREN_570S: { rotulo: '570S', marca: 'MCLAREN' },
  MCLAREN_600LT: { rotulo: '600LT', marca: 'MCLAREN' },
  MCLAREN_720S: { rotulo: '720S', marca: 'MCLAREN' },
  MCLAREN_750S: { rotulo: '750S', marca: 'MCLAREN' },
  MCLAREN_765LT: { rotulo: '765LT', marca: 'MCLAREN' },
  MCLAREN_ARTURA: { rotulo: 'Artura', marca: 'MCLAREN' },
  MCLAREN_GT: { rotulo: 'GT', marca: 'MCLAREN' },
  MCLAREN_GTS: { rotulo: 'GTS', marca: 'MCLAREN' },
  MCLAREN_P1: { rotulo: 'P1', marca: 'MCLAREN' },
  MCLAREN_SENNA: { rotulo: 'Senna', marca: 'MCLAREN' },
  // Mercedes-Benz
  MERCEDES_BENZ_180D: { rotulo: '180D', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_190E: { rotulo: '190E', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_230E: { rotulo: '230E', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_260E: { rotulo: '260E', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_300_SL: { rotulo: '300 SL', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_300D: { rotulo: '300D', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_300E: { rotulo: '300E', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_300SE: { rotulo: '300SE', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_300TE: { rotulo: '300TE', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_500E: { rotulo: '500E', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_500SEC: { rotulo: '500SEC', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_500SEL: { rotulo: '500SEL', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_560SEL: { rotulo: '560SEL', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_AMG_GT: { rotulo: 'AMG GT', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_A: { rotulo: 'Classe A', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_B: { rotulo: 'Classe B', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_C: { rotulo: 'Classe C', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_CL: { rotulo: 'Classe CL', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_CLA: { rotulo: 'Classe CLA', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_CLK: { rotulo: 'Classe CLK', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_CLS: { rotulo: 'Classe CLS', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_E: { rotulo: 'Classe E', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_G: { rotulo: 'Classe G', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_GL: { rotulo: 'Classe GL', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_GLA: { rotulo: 'Classe GLA', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_GLB: { rotulo: 'Classe GLB', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_GLC: { rotulo: 'Classe GLC', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_GLE: { rotulo: 'Classe GLE', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_GLK: { rotulo: 'Classe GLK', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_GLS: { rotulo: 'Classe GLS', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_ML: { rotulo: 'Classe ML', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_R: { rotulo: 'Classe R', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_S: { rotulo: 'Classe S', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_SL: { rotulo: 'Classe SL', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLASSE_SLK: { rotulo: 'Classe SLK', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_CLC: { rotulo: 'CLC', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_EQA: { rotulo: 'EQA', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_EQB: { rotulo: 'EQB', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_EQC: { rotulo: 'EQC', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_EQE: { rotulo: 'EQE', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_EQS: { rotulo: 'EQS', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_ESPRINTER: { rotulo: 'eSprinter', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_SLC: { rotulo: 'SLC', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_SLS_AMG: { rotulo: 'SLS AMG', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_SPRINTER: { rotulo: 'Sprinter', marca: 'MERCEDES_BENZ' },
  MERCEDES_BENZ_VITO: { rotulo: 'Vito', marca: 'MERCEDES_BENZ' },
  // Mercury
  MERCURY_MYSTIQUE: { rotulo: 'Mystique', marca: 'MERCURY' },
  MERCURY_SABLE: { rotulo: 'Sable', marca: 'MERCURY' },
  // MG
  MG_4: { rotulo: '4', marca: 'MG' },
  MG_550: { rotulo: '550', marca: 'MG' },
  MG_CYBERSTER: { rotulo: 'Cyberster', marca: 'MG' },
  MG_IM6: { rotulo: 'IM6', marca: 'MG' },
  MG_MG6: { rotulo: 'MG6', marca: 'MG' },
  MG_S5: { rotulo: 'S5', marca: 'MG' },
  // Mini
  MINI_ACEMAN: { rotulo: 'Aceman', marca: 'MINI' },
  MINI_CABRIO: { rotulo: 'Cabrio', marca: 'MINI' },
  MINI_CLUBMAN: { rotulo: 'Clubman', marca: 'MINI' },
  MINI_COOPER: { rotulo: 'Cooper', marca: 'MINI' },
  MINI_COUNTRYMAN: { rotulo: 'Countryman', marca: 'MINI' },
  MINI_ONE: { rotulo: 'One', marca: 'MINI' },
  MINI_PACEMAN: { rotulo: 'Paceman', marca: 'MINI' },
  // Mitsubishi
  MITSUBISHI_3000GT: { rotulo: '3000GT', marca: 'MITSUBISHI' },
  MITSUBISHI_AIRTREK: { rotulo: 'Airtrek', marca: 'MITSUBISHI' },
  MITSUBISHI_ASX: { rotulo: 'ASX', marca: 'MITSUBISHI' },
  MITSUBISHI_COLT: { rotulo: 'Colt', marca: 'MITSUBISHI' },
  MITSUBISHI_DIAMANTE: { rotulo: 'Diamante', marca: 'MITSUBISHI' },
  MITSUBISHI_ECLIPSE: { rotulo: 'Eclipse', marca: 'MITSUBISHI' },
  MITSUBISHI_ECLIPSE_CROSS: { rotulo: 'Eclipse Cross', marca: 'MITSUBISHI' },
  MITSUBISHI_EXPO: { rotulo: 'Expo', marca: 'MITSUBISHI' },
  MITSUBISHI_GALANT: { rotulo: 'Galant', marca: 'MITSUBISHI' },
  MITSUBISHI_GRANDIS: { rotulo: 'Grandis', marca: 'MITSUBISHI' },
  MITSUBISHI_L200: { rotulo: 'L200', marca: 'MITSUBISHI' },
  MITSUBISHI_L300: { rotulo: 'L300', marca: 'MITSUBISHI' },
  MITSUBISHI_LANCER: { rotulo: 'Lancer', marca: 'MITSUBISHI' },
  MITSUBISHI_MIRAGE: { rotulo: 'Mirage', marca: 'MITSUBISHI' },
  MITSUBISHI_MONTERO: { rotulo: 'Montero', marca: 'MITSUBISHI' },
  MITSUBISHI_OUTLANDER: { rotulo: 'Outlander', marca: 'MITSUBISHI' },
  MITSUBISHI_PAJERO: { rotulo: 'Pajero', marca: 'MITSUBISHI' },
  MITSUBISHI_PAJERO_DAKAR: { rotulo: 'Pajero Dakar', marca: 'MITSUBISHI' },
  MITSUBISHI_PAJERO_FULL: { rotulo: 'Pajero Full', marca: 'MITSUBISHI' },
  MITSUBISHI_PAJERO_SPORT: { rotulo: 'Pajero Sport', marca: 'MITSUBISHI' },
  MITSUBISHI_PAJERO_TR4: { rotulo: 'Pajero TR4', marca: 'MITSUBISHI' },
  MITSUBISHI_SPACE_WAGON: { rotulo: 'Space Wagon', marca: 'MITSUBISHI' },
  MITSUBISHI_TRITON: { rotulo: 'Triton', marca: 'MITSUBISHI' },
  // Miura
  MIURA_KABRIO: { rotulo: 'Kabrio', marca: 'MIURA' },
  MIURA_SAGA: { rotulo: 'Saga', marca: 'MIURA' },
  MIURA_SPORT: { rotulo: 'Sport', marca: 'MIURA' },
  MIURA_TARGA: { rotulo: 'Targa', marca: 'MIURA' },
  MIURA_X8: { rotulo: 'X8', marca: 'MIURA' },
  // Neta
  NETA_AYA: { rotulo: 'Aya', marca: 'NETA' },
  NETA_X: { rotulo: 'X', marca: 'NETA' },
  // Nissan
  NISSAN_240SX: { rotulo: '240SX', marca: 'NISSAN' },
  NISSAN_300ZX: { rotulo: '300ZX', marca: 'NISSAN' },
  NISSAN_350Z: { rotulo: '350Z', marca: 'NISSAN' },
  NISSAN_370Z: { rotulo: '370Z', marca: 'NISSAN' },
  NISSAN_ALTIMA: { rotulo: 'Altima', marca: 'NISSAN' },
  NISSAN_D_21: { rotulo: 'D-21', marca: 'NISSAN' },
  NISSAN_FRONTIER: { rotulo: 'Frontier', marca: 'NISSAN' },
  NISSAN_GT_R: { rotulo: 'GT-R', marca: 'NISSAN' },
  NISSAN_KAIT: { rotulo: 'Kait', marca: 'NISSAN' },
  NISSAN_KICKS: { rotulo: 'Kicks', marca: 'NISSAN' },
  NISSAN_KING_CAB: { rotulo: 'King Cab', marca: 'NISSAN' },
  NISSAN_LEAF: { rotulo: 'Leaf', marca: 'NISSAN' },
  NISSAN_LIVINA: { rotulo: 'Livina', marca: 'NISSAN' },
  NISSAN_MARCH: { rotulo: 'March', marca: 'NISSAN' },
  NISSAN_MAXIMA: { rotulo: 'Maxima', marca: 'NISSAN' },
  NISSAN_MICRA: { rotulo: 'Micra', marca: 'NISSAN' },
  NISSAN_MURANO: { rotulo: 'Murano', marca: 'NISSAN' },
  NISSAN_NX: { rotulo: 'NX', marca: 'NISSAN' },
  NISSAN_PATHFINDER: { rotulo: 'Pathfinder', marca: 'NISSAN' },
  NISSAN_PATROL: { rotulo: 'Patrol', marca: 'NISSAN' },
  NISSAN_PRIMERA: { rotulo: 'Primera', marca: 'NISSAN' },
  NISSAN_QUEST: { rotulo: 'Quest', marca: 'NISSAN' },
  NISSAN_SENTRA: { rotulo: 'Sentra', marca: 'NISSAN' },
  NISSAN_SILVIA: { rotulo: 'Silvia', marca: 'NISSAN' },
  NISSAN_SKYLINE: { rotulo: 'Skyline', marca: 'NISSAN' },
  NISSAN_STANZA: { rotulo: 'Stanza', marca: 'NISSAN' },
  NISSAN_TERRANO: { rotulo: 'Terrano', marca: 'NISSAN' },
  NISSAN_TIIDA: { rotulo: 'Tiida', marca: 'NISSAN' },
  NISSAN_VERSA: { rotulo: 'Versa', marca: 'NISSAN' },
  NISSAN_X_TRAIL: { rotulo: 'X-Trail', marca: 'NISSAN' },
  NISSAN_XTERRA: { rotulo: 'Xterra', marca: 'NISSAN' },
  // Omoda
  OMODA_5: { rotulo: '5', marca: 'OMODA' },
  OMODA_7: { rotulo: '7', marca: 'OMODA' },
  OMODA_E5: { rotulo: 'E5', marca: 'OMODA' },
  // Peugeot
  PEUGEOT_106: { rotulo: '106', marca: 'PEUGEOT' },
  PEUGEOT_205: { rotulo: '205', marca: 'PEUGEOT' },
  PEUGEOT_206: { rotulo: '206', marca: 'PEUGEOT' },
  PEUGEOT_207: { rotulo: '207', marca: 'PEUGEOT' },
  PEUGEOT_208: { rotulo: '208', marca: 'PEUGEOT' },
  PEUGEOT_306: { rotulo: '306', marca: 'PEUGEOT' },
  PEUGEOT_307: { rotulo: '307', marca: 'PEUGEOT' },
  PEUGEOT_308: { rotulo: '308', marca: 'PEUGEOT' },
  PEUGEOT_405: { rotulo: '405', marca: 'PEUGEOT' },
  PEUGEOT_406: { rotulo: '406', marca: 'PEUGEOT' },
  PEUGEOT_407: { rotulo: '407', marca: 'PEUGEOT' },
  PEUGEOT_408: { rotulo: '408', marca: 'PEUGEOT' },
  PEUGEOT_504: { rotulo: '504', marca: 'PEUGEOT' },
  PEUGEOT_505: { rotulo: '505', marca: 'PEUGEOT' },
  PEUGEOT_508: { rotulo: '508', marca: 'PEUGEOT' },
  PEUGEOT_605: { rotulo: '605', marca: 'PEUGEOT' },
  PEUGEOT_607: { rotulo: '607', marca: 'PEUGEOT' },
  PEUGEOT_806: { rotulo: '806', marca: 'PEUGEOT' },
  PEUGEOT_807: { rotulo: '807', marca: 'PEUGEOT' },
  PEUGEOT_2008: { rotulo: '2008', marca: 'PEUGEOT' },
  PEUGEOT_3008: { rotulo: '3008', marca: 'PEUGEOT' },
  PEUGEOT_5008: { rotulo: '5008', marca: 'PEUGEOT' },
  PEUGEOT_BOXER: { rotulo: 'Boxer', marca: 'PEUGEOT' },
  PEUGEOT_E_208: { rotulo: 'e-208', marca: 'PEUGEOT' },
  PEUGEOT_E_2008: { rotulo: 'e-2008', marca: 'PEUGEOT' },
  PEUGEOT_E_EXPERT: { rotulo: 'e-Expert', marca: 'PEUGEOT' },
  PEUGEOT_EXPERT: { rotulo: 'Expert', marca: 'PEUGEOT' },
  PEUGEOT_HOGGAR: { rotulo: 'Hoggar', marca: 'PEUGEOT' },
  PEUGEOT_PARTNER: { rotulo: 'Partner', marca: 'PEUGEOT' },
  PEUGEOT_RCZ: { rotulo: 'RCZ', marca: 'PEUGEOT' },
  // Plymouth
  PLYMOUTH_GRAND_VOYAGER: { rotulo: 'Grand Voyager', marca: 'PLYMOUTH' },
  PLYMOUTH_SUNDANCE: { rotulo: 'Sundance', marca: 'PLYMOUTH' },
  // Pontiac
  PONTIAC_FIREBIRD: { rotulo: 'Firebird', marca: 'PONTIAC' },
  PONTIAC_GTO: { rotulo: 'GTO', marca: 'PONTIAC' },
  PONTIAC_TRANS_AM: { rotulo: 'Trans Am', marca: 'PONTIAC' },
  PONTIAC_TRANS_SPORT: { rotulo: 'Trans Sport', marca: 'PONTIAC' },
  // Porsche
  PORSCHE_356: { rotulo: '356', marca: 'PORSCHE' },
  PORSCHE_718: { rotulo: '718', marca: 'PORSCHE' },
  PORSCHE_911: { rotulo: '911', marca: 'PORSCHE' },
  PORSCHE_918_SPYDER: { rotulo: '918 Spyder', marca: 'PORSCHE' },
  PORSCHE_928: { rotulo: '928', marca: 'PORSCHE' },
  PORSCHE_944: { rotulo: '944', marca: 'PORSCHE' },
  PORSCHE_968: { rotulo: '968', marca: 'PORSCHE' },
  PORSCHE_BOXSTER: { rotulo: 'Boxster', marca: 'PORSCHE' },
  PORSCHE_CAYENNE: { rotulo: 'Cayenne', marca: 'PORSCHE' },
  PORSCHE_CAYMAN: { rotulo: 'Cayman', marca: 'PORSCHE' },
  PORSCHE_MACAN: { rotulo: 'Macan', marca: 'PORSCHE' },
  PORSCHE_PANAMERA: { rotulo: 'Panamera', marca: 'PORSCHE' },
  PORSCHE_TAYCAN: { rotulo: 'Taycan', marca: 'PORSCHE' },
  // Puma
  PUMA_AMV: { rotulo: 'AMV', marca: 'PUMA' },
  PUMA_GTB: { rotulo: 'GTB', marca: 'PUMA' },
  PUMA_GTC: { rotulo: 'GTC', marca: 'PUMA' },
  PUMA_GTE: { rotulo: 'GTE', marca: 'PUMA' },
  PUMA_GTS: { rotulo: 'GTS', marca: 'PUMA' },
  // RAM
  RAM_1500: { rotulo: '1500', marca: 'RAM' },
  RAM_2500: { rotulo: '2500', marca: 'RAM' },
  RAM_3500: { rotulo: '3500', marca: 'RAM' },
  RAM_CLASSIC: { rotulo: 'Classic', marca: 'RAM' },
  RAM_DAKOTA: { rotulo: 'Dakota', marca: 'RAM' },
  RAM_RAMPAGE: { rotulo: 'Rampage', marca: 'RAM' },
  // Rely
  RELY_LINK: { rotulo: 'Link', marca: 'RELY' },
  RELY_PICK_UP: { rotulo: 'Pick-Up', marca: 'RELY' },
  RELY_VAN: { rotulo: 'Van', marca: 'RELY' },
  // Renault
  RENAULT_19: { rotulo: '19', marca: 'RENAULT' },
  RENAULT_21: { rotulo: '21', marca: 'RENAULT' },
  RENAULT_BOREAL: { rotulo: 'Boreal', marca: 'RENAULT' },
  RENAULT_CAPTUR: { rotulo: 'Captur', marca: 'RENAULT' },
  RENAULT_CLIO: { rotulo: 'Clio', marca: 'RENAULT' },
  RENAULT_DUSTER: { rotulo: 'Duster', marca: 'RENAULT' },
  RENAULT_EXPRESS: { rotulo: 'Express', marca: 'RENAULT' },
  RENAULT_FLUENCE: { rotulo: 'Fluence', marca: 'RENAULT' },
  RENAULT_KANGOO: { rotulo: 'Kangoo', marca: 'RENAULT' },
  RENAULT_KARDIAN: { rotulo: 'Kardian', marca: 'RENAULT' },
  RENAULT_KOLEOS: { rotulo: 'Koleos', marca: 'RENAULT' },
  RENAULT_KWID: { rotulo: 'Kwid', marca: 'RENAULT' },
  RENAULT_LAGUNA: { rotulo: 'Laguna', marca: 'RENAULT' },
  RENAULT_LOGAN: { rotulo: 'Logan', marca: 'RENAULT' },
  RENAULT_MASTER: { rotulo: 'Master', marca: 'RENAULT' },
  RENAULT_MEGANE: { rotulo: 'Mégane', marca: 'RENAULT' },
  RENAULT_OROCH: { rotulo: 'Oroch', marca: 'RENAULT' },
  RENAULT_SAFRANE: { rotulo: 'Safrane', marca: 'RENAULT' },
  RENAULT_SANDERO: { rotulo: 'Sandero', marca: 'RENAULT' },
  RENAULT_SCENIC: { rotulo: 'Scénic', marca: 'RENAULT' },
  RENAULT_STEPWAY: { rotulo: 'Stepway', marca: 'RENAULT' },
  RENAULT_SYMBOL: { rotulo: 'Symbol', marca: 'RENAULT' },
  RENAULT_TRAFIC: { rotulo: 'Trafic', marca: 'RENAULT' },
  RENAULT_TWINGO: { rotulo: 'Twingo', marca: 'RENAULT' },
  RENAULT_ZOE: { rotulo: 'Zoe', marca: 'RENAULT' },
  // Rolls-Royce
  ROLLS_ROYCE_CULLINAN: { rotulo: 'Cullinan', marca: 'ROLLS_ROYCE' },
  ROLLS_ROYCE_DAWN: { rotulo: 'Dawn', marca: 'ROLLS_ROYCE' },
  ROLLS_ROYCE_GHOST: { rotulo: 'Ghost', marca: 'ROLLS_ROYCE' },
  ROLLS_ROYCE_PHANTOM: { rotulo: 'Phantom', marca: 'ROLLS_ROYCE' },
  ROLLS_ROYCE_SPECTRE: { rotulo: 'Spectre', marca: 'ROLLS_ROYCE' },
  ROLLS_ROYCE_WRAITH: { rotulo: 'Wraith', marca: 'ROLLS_ROYCE' },
  // Rover
  ROVER_MINI: { rotulo: 'Mini', marca: 'ROVER' },
  // Saab
  SAAB_9000: { rotulo: '9000', marca: 'SAAB' },
  // Saturn
  SATURN_SL_2: { rotulo: 'SL-2', marca: 'SATURN' },
  // Seat
  SEAT_CORDOBA: { rotulo: 'Córdoba', marca: 'SEAT' },
  SEAT_IBIZA: { rotulo: 'Ibiza', marca: 'SEAT' },
  SEAT_INCA: { rotulo: 'Inca', marca: 'SEAT' },
  // Seres
  SERES_3: { rotulo: '3', marca: 'SERES' },
  SERES_5: { rotulo: '5', marca: 'SERES' },
  // Shineray
  SHINERAY_DTRUCK: { rotulo: 'DTruck', marca: 'SHINERAY' },
  SHINERAY_SY1020: { rotulo: 'SY1020', marca: 'SHINERAY' },
  SHINERAY_SY6370: { rotulo: 'SY6370', marca: 'SHINERAY' },
  SHINERAY_SY6390: { rotulo: 'SY6390', marca: 'SHINERAY' },
  SHINERAY_T_LUX: { rotulo: 'T-Lux', marca: 'SHINERAY' },
  SHINERAY_X30: { rotulo: 'X30', marca: 'SHINERAY' },
  // Simca
  SIMCA_CHAMBORD: { rotulo: 'Chambord', marca: 'SIMCA' },
  SIMCA_ESPLANADA: { rotulo: 'Esplanada', marca: 'SIMCA' },
  SIMCA_JANGADA: { rotulo: 'Jangada', marca: 'SIMCA' },
  SIMCA_RALLYE: { rotulo: 'Rallye', marca: 'SIMCA' },
  SIMCA_TUFAO: { rotulo: 'Tufão', marca: 'SIMCA' },
  // Smart
  SMART_FORFOUR: { rotulo: 'ForFour', marca: 'SMART' },
  SMART_FORTWO: { rotulo: 'ForTwo', marca: 'SMART' },
  // SsangYong
  SSANGYONG_ACTYON: { rotulo: 'Actyon', marca: 'SSANGYONG' },
  SSANGYONG_CHAIRMAN: { rotulo: 'Chairman', marca: 'SSANGYONG' },
  SSANGYONG_ISTANA: { rotulo: 'Istana', marca: 'SSANGYONG' },
  SSANGYONG_KORANDO: { rotulo: 'Korando', marca: 'SSANGYONG' },
  SSANGYONG_KYRON: { rotulo: 'Kyron', marca: 'SSANGYONG' },
  SSANGYONG_MUSSO: { rotulo: 'Musso', marca: 'SSANGYONG' },
  SSANGYONG_REXTON: { rotulo: 'Rexton', marca: 'SSANGYONG' },
  SSANGYONG_TIVOLI: { rotulo: 'Tivoli', marca: 'SSANGYONG' },
  SSANGYONG_XLV: { rotulo: 'XLV', marca: 'SSANGYONG' },
  // Subaru
  SUBARU_BRZ: { rotulo: 'BRZ', marca: 'SUBARU' },
  SUBARU_FORESTER: { rotulo: 'Forester', marca: 'SUBARU' },
  SUBARU_IMPREZA: { rotulo: 'Impreza', marca: 'SUBARU' },
  SUBARU_LEGACY: { rotulo: 'Legacy', marca: 'SUBARU' },
  SUBARU_OUTBACK: { rotulo: 'Outback', marca: 'SUBARU' },
  SUBARU_SVX: { rotulo: 'SVX', marca: 'SUBARU' },
  SUBARU_TRIBECA: { rotulo: 'Tribeca', marca: 'SUBARU' },
  SUBARU_VIVIO: { rotulo: 'Vivio', marca: 'SUBARU' },
  SUBARU_WRX: { rotulo: 'WRX', marca: 'SUBARU' },
  SUBARU_XV: { rotulo: 'XV', marca: 'SUBARU' },
  // Suzuki
  SUZUKI_BALENO: { rotulo: 'Baleno', marca: 'SUZUKI' },
  SUZUKI_E_VITARA: { rotulo: 'e-Vitara', marca: 'SUZUKI' },
  SUZUKI_GRAND_VITARA: { rotulo: 'Grand Vitara', marca: 'SUZUKI' },
  SUZUKI_IGNIS: { rotulo: 'Ignis', marca: 'SUZUKI' },
  SUZUKI_JIMNY: { rotulo: 'Jimny', marca: 'SUZUKI' },
  SUZUKI_S_CROSS: { rotulo: 'S-Cross', marca: 'SUZUKI' },
  SUZUKI_SAMURAI: { rotulo: 'Samurai', marca: 'SUZUKI' },
  SUZUKI_SIDEKICK: { rotulo: 'Sidekick', marca: 'SUZUKI' },
  SUZUKI_SUPER_CARRY: { rotulo: 'Super Carry', marca: 'SUZUKI' },
  SUZUKI_SWIFT: { rotulo: 'Swift', marca: 'SUZUKI' },
  SUZUKI_SX4: { rotulo: 'SX4', marca: 'SUZUKI' },
  SUZUKI_VITARA: { rotulo: 'Vitara', marca: 'SUZUKI' },
  SUZUKI_WAGON_R: { rotulo: 'Wagon R', marca: 'SUZUKI' },
  // TAC
  TAC_STARK: { rotulo: 'Stark', marca: 'TAC' },
  // Tesla
  TESLA_CYBERTRUCK: { rotulo: 'Cybertruck', marca: 'TESLA' },
  TESLA_MODEL_3: { rotulo: 'Model 3', marca: 'TESLA' },
  TESLA_MODEL_S: { rotulo: 'Model S', marca: 'TESLA' },
  TESLA_MODEL_X: { rotulo: 'Model X', marca: 'TESLA' },
  TESLA_MODEL_Y: { rotulo: 'Model Y', marca: 'TESLA' },
  // Toyota
  TOYOTA_AVALON: { rotulo: 'Avalon', marca: 'TOYOTA' },
  TOYOTA_BANDEIRANTE: { rotulo: 'Bandeirante', marca: 'TOYOTA' },
  TOYOTA_BZ4X: { rotulo: 'bZ4X', marca: 'TOYOTA' },
  TOYOTA_CAMRY: { rotulo: 'Camry', marca: 'TOYOTA' },
  TOYOTA_CELICA: { rotulo: 'Celica', marca: 'TOYOTA' },
  TOYOTA_COROLLA: { rotulo: 'Corolla', marca: 'TOYOTA' },
  TOYOTA_COROLLA_CROSS: { rotulo: 'Corolla Cross', marca: 'TOYOTA' },
  TOYOTA_COROLLA_FIELDER: { rotulo: 'Corolla Fielder', marca: 'TOYOTA' },
  TOYOTA_CORONA: { rotulo: 'Corona', marca: 'TOYOTA' },
  TOYOTA_ETIOS: { rotulo: 'Etios', marca: 'TOYOTA' },
  TOYOTA_GR86: { rotulo: 'GR86', marca: 'TOYOTA' },
  TOYOTA_GR_COROLLA: { rotulo: 'GR Corolla', marca: 'TOYOTA' },
  TOYOTA_GR_YARIS: { rotulo: 'GR Yaris', marca: 'TOYOTA' },
  TOYOTA_HIACE: { rotulo: 'Hiace', marca: 'TOYOTA' },
  TOYOTA_HILUX: { rotulo: 'Hilux', marca: 'TOYOTA' },
  TOYOTA_HILUX_SW4: { rotulo: 'Hilux SW4', marca: 'TOYOTA' },
  TOYOTA_LAND_CRUISER: { rotulo: 'Land Cruiser', marca: 'TOYOTA' },
  TOYOTA_MR2: { rotulo: 'MR2', marca: 'TOYOTA' },
  TOYOTA_PASEO: { rotulo: 'Paseo', marca: 'TOYOTA' },
  TOYOTA_PREVIA: { rotulo: 'Previa', marca: 'TOYOTA' },
  TOYOTA_PRIUS: { rotulo: 'Prius', marca: 'TOYOTA' },
  TOYOTA_RAV4: { rotulo: 'RAV4', marca: 'TOYOTA' },
  TOYOTA_SUPRA: { rotulo: 'Supra', marca: 'TOYOTA' },
  TOYOTA_T100: { rotulo: 'T100', marca: 'TOYOTA' },
  TOYOTA_YARIS: { rotulo: 'Yaris', marca: 'TOYOTA' },
  TOYOTA_YARIS_CROSS: { rotulo: 'Yaris Cross', marca: 'TOYOTA' },
  // Troller
  TROLLER_PANTANAL: { rotulo: 'Pantanal', marca: 'TROLLER' },
  TROLLER_RF: { rotulo: 'RF', marca: 'TROLLER' },
  TROLLER_T4: { rotulo: 'T4', marca: 'TROLLER' },
  // Volkswagen
  VOLKSWAGEN_1600: { rotulo: '1600', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_AMAROK: { rotulo: 'Amarok', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_APOLLO: { rotulo: 'Apollo', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_BORA: { rotulo: 'Bora', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_BRASILIA: { rotulo: 'Brasília', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_CARAVELLE: { rotulo: 'Caravelle', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_CORRADO: { rotulo: 'Corrado', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_CROSSFOX: { rotulo: 'CrossFox', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_DELIVERY: { rotulo: 'Delivery', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_EOS: { rotulo: 'Eos', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_EUROVAN: { rotulo: 'Eurovan', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_FOX: { rotulo: 'Fox', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_FUSCA: { rotulo: 'Fusca', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_GOL: { rotulo: 'Gol', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_GOLF: { rotulo: 'Golf', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_ID_4: { rotulo: 'ID.4', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_ID_BUZZ: { rotulo: 'ID.Buzz', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_JETTA: { rotulo: 'Jetta', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_KARMANN_GHIA: { rotulo: 'Karmann-Ghia', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_KOMBI: { rotulo: 'Kombi', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_LOGUS: { rotulo: 'Logus', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_NEW_BEETLE: { rotulo: 'New Beetle', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_NIVUS: { rotulo: 'Nivus', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_PARATI: { rotulo: 'Parati', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_PASSAT: { rotulo: 'Passat', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_PASSAT_VARIANT: { rotulo: 'Passat Variant', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_POINTER: { rotulo: 'Pointer', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_POLO: { rotulo: 'Polo', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_QUANTUM: { rotulo: 'Quantum', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_SANTANA: { rotulo: 'Santana', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_SAVEIRO: { rotulo: 'Saveiro', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_SCIROCCO: { rotulo: 'Scirocco', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_SP2: { rotulo: 'SP2', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_SPACECROSS: { rotulo: 'SpaceCross', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_SPACEFOX: { rotulo: 'SpaceFox', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_T_CROSS: { rotulo: 'T-Cross', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_TAOS: { rotulo: 'Taos', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_TERA: { rotulo: 'Tera', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_TIGUAN: { rotulo: 'Tiguan', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_TL: { rotulo: 'TL', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_TOUAREG: { rotulo: 'Touareg', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_UP: { rotulo: 'Up!', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_VARIANT: { rotulo: 'Variant', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_VARIANT_II: { rotulo: 'Variant II', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_VIRTUS: { rotulo: 'Virtus', marca: 'VOLKSWAGEN' },
  VOLKSWAGEN_VOYAGE: { rotulo: 'Voyage', marca: 'VOLKSWAGEN' },
  // Volvo
  VOLVO_440: { rotulo: '440', marca: 'VOLVO' },
  VOLVO_460: { rotulo: '460', marca: 'VOLVO' },
  VOLVO_850: { rotulo: '850', marca: 'VOLVO' },
  VOLVO_940: { rotulo: '940', marca: 'VOLVO' },
  VOLVO_960: { rotulo: '960', marca: 'VOLVO' },
  VOLVO_C30: { rotulo: 'C30', marca: 'VOLVO' },
  VOLVO_C40: { rotulo: 'C40', marca: 'VOLVO' },
  VOLVO_C70: { rotulo: 'C70', marca: 'VOLVO' },
  VOLVO_EC40: { rotulo: 'EC40', marca: 'VOLVO' },
  VOLVO_ES90: { rotulo: 'ES90', marca: 'VOLVO' },
  VOLVO_EX30: { rotulo: 'EX30', marca: 'VOLVO' },
  VOLVO_EX40: { rotulo: 'EX40', marca: 'VOLVO' },
  VOLVO_EX90: { rotulo: 'EX90', marca: 'VOLVO' },
  VOLVO_S40: { rotulo: 'S40', marca: 'VOLVO' },
  VOLVO_S60: { rotulo: 'S60', marca: 'VOLVO' },
  VOLVO_S70: { rotulo: 'S70', marca: 'VOLVO' },
  VOLVO_S80: { rotulo: 'S80', marca: 'VOLVO' },
  VOLVO_S90: { rotulo: 'S90', marca: 'VOLVO' },
  VOLVO_V40: { rotulo: 'V40', marca: 'VOLVO' },
  VOLVO_V50: { rotulo: 'V50', marca: 'VOLVO' },
  VOLVO_V60: { rotulo: 'V60', marca: 'VOLVO' },
  VOLVO_V70: { rotulo: 'V70', marca: 'VOLVO' },
  VOLVO_XC40: { rotulo: 'XC40', marca: 'VOLVO' },
  VOLVO_XC60: { rotulo: 'XC60', marca: 'VOLVO' },
  VOLVO_XC90: { rotulo: 'XC90', marca: 'VOLVO' },
  // Wake
  WAKE_CROSS: { rotulo: 'Cross', marca: 'WAKE' },
  WAKE_STREET: { rotulo: 'Street', marca: 'WAKE' },
  WAKE_WAY: { rotulo: 'Way', marca: 'WAKE' },
  // Walk
  WALK_BUGGY: { rotulo: 'Buggy', marca: 'WALK' },
  // Willys
  WILLYS_AERO_WILLYS: { rotulo: 'Aero Willys', marca: 'WILLYS' },
  WILLYS_DAUPHINE: { rotulo: 'Dauphine', marca: 'WILLYS' },
  WILLYS_GORDINI: { rotulo: 'Gordini', marca: 'WILLYS' },
  WILLYS_INTERLAGOS: { rotulo: 'Interlagos', marca: 'WILLYS' },
  WILLYS_ITAMARATY: { rotulo: 'Itamaraty', marca: 'WILLYS' },
  WILLYS_JEEP: { rotulo: 'Jeep', marca: 'WILLYS' },
  WILLYS_PICK_UP: { rotulo: 'Pick-up', marca: 'WILLYS' },
  WILLYS_RURAL: { rotulo: 'Rural', marca: 'WILLYS' },
  // Zeekr
  ZEEKR_001: { rotulo: '001', marca: 'ZEEKR' },
  ZEEKR_7X: { rotulo: '7X', marca: 'ZEEKR' },
  ZEEKR_X: { rotulo: 'X', marca: 'ZEEKR' },
  OUTRO: { rotulo: 'Outro modelo', marca: null },
} as const satisfies Record<string, { rotulo: string; marca: Marca | null }>

export type Modelo = keyof typeof MODELOS

/** Marcas na ordem do enum (alfabética, "Outra marca" por último). */
export const MARCAS = Object.keys(LABEL_MARCA) as Marca[]

/** Cores na ordem do enum ("Outra cor" por último). */
export const CORES = Object.keys(LABEL_COR) as Cor[]

const TODOS_MODELOS = Object.keys(MODELOS) as Modelo[]

export function rotuloMarca(marca: Marca | null | undefined): string {
  return marca ? (LABEL_MARCA[marca] ?? marca) : ''
}

export function rotuloModelo(modelo: Modelo | null | undefined): string {
  return modelo ? (MODELOS[modelo]?.rotulo ?? modelo) : ''
}

export function rotuloCor(cor: Cor | null | undefined): string {
  return cor ? (LABEL_COR[cor] ?? cor) : ''
}

export function marcaDoModelo(modelo: Modelo): Marca | null {
  return MODELOS[modelo]?.marca ?? null
}

/** true quando o modelo pode ser escolhido para a marca (o OUTRO serve para todas). */
export function modeloPertenceAMarca(modelo: Modelo, marca: Marca): boolean {
  const dono = marcaDoModelo(modelo)
  return dono === null || dono === marca
}

/** Modelos da lista da marca, na ordem do enum (sem o OUTRO). */
export function modelosDaMarca(marca: Marca): Modelo[] {
  return TODOS_MODELOS.filter((modelo) => MODELOS[modelo].marca === marca)
}

/**
 * Nome do carro para exibição: "Volkswagen Gol". Com o modelo OUTRO:
 * "Volkswagen (outro modelo)"; marca e modelo fora da lista: "Carro de outra
 * marca". Mesmo texto do Modelo.descreverCarro do backend.
 */
export function descreverCarro(marca: Marca | null | undefined, modelo: Modelo | null | undefined): string {
  if (!marca || !modelo) return 'Carro'
  if (modelo === 'OUTRO') return marca === 'OUTRA' ? 'Carro de outra marca' : `${rotuloMarca(marca)} (outro modelo)`
  return `${rotuloMarca(marca)} ${rotuloModelo(modelo)}`
}

/** Modelo com a marca na frente, para listas que misturam marcas ("Volkswagen Gol"). */
export function rotuloModeloComMarca(modelo: Modelo): string {
  const marca = marcaDoModelo(modelo)
  return marca ? `${rotuloMarca(marca)} ${rotuloModelo(modelo)}` : rotuloModelo(modelo)
}
