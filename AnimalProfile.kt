package com.nutripulse.app.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "animal_profiles")
data class AnimalProfile(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Genel
    val profileName: String = "",       // "Ahir-1 Holstein"
    val species: String = "",           // SIGIR, KOYUN, KANATLI, SU, AT, TAVSAN
    val category: String = "",          // SUT_INEGI, BESI_SIGIR, KOYUN_SUT...
    val breed: String = "",             // Holstein, Simental, Merinos...
    val animalCount: Int = 1,           // Suru buyuklugu

    // Buyukbas / Kucukbas ortak
    val bodyWeight: Double = 0.0,       // kg
    val bcs: Double = 3.0,              // 1-5 arasi

    // Sut hayvanlari
    val milkYield: Double = 0.0,        // L veya kg/gun
    val milkFat: Double = 3.5,          // %
    val milkProtein: Double = 3.2,      // %
    val lactationWeek: Int = 0,         // 1-44
    val lactationNumber: Int = 1,       // 1. laktasyon, 2. laktasyon...

    // Gebelik
    val pregnancyMonth: Int = 0,        // 0=gebe degil, 1-9

    // Besi
    val targetDailyGain: Double = 0.0,  // g/gun hedef GCAA
    val currentDailyGain: Double = 0.0, // gercek GCAA

    // Kanatli
    val ageDay: Int = 0,                // gun cinsinden yas
    val targetWeight: Double = 0.0,     // hedef canlı agirlik g

    // Su urunleri
    val waterTemp: Double = 15.0,       // su sicakligi C

    // ══ NRC ile hesaplanan ihtiyaclar ══
    val reqDmKg: Double = 0.0,          // Kuru madde (kg/gun)
    val reqMeMj: Double = 0.0,          // ME (kanatli: kcal/gun, digerleri: MJ/gun)
    val reqNelMj: Double = 0.0,         // NEL (MJ/gun)
    val reqNemMj: Double = 0.0,         // NEM (MJ/gun)
    val reqNegMj: Double = 0.0,         // NEG (MJ/gun)
    val reqCpG: Double = 0.0,           // Ham Protein (g/gun)
    val reqRdpG: Double = 0.0,          // RDP (g/gun)
    val reqRupG: Double = 0.0,          // RUP (g/gun)
    val reqNdfPct: Double = 0.0,        // NDF min %
    val reqCaG: Double = 0.0,           // Kalsiyum (g/gun)
    val reqPG: Double = 0.0,            // Fosfor (g/gun)
    val reqMgG: Double = 0.0,           // Magnezyum (g/gun)
    val reqNaG: Double = 0.0,           // Sodyum (g/gun)
    val reqKG: Double = 0.0,            // Potasyum (g/gun)
    val reqLysG: Double = 0.0,          // Lizin (g/gun)
    val reqMetG: Double = 0.0,          // Metiyonin (g/gun)
    val reqThrG: Double = 0.0,          // Treonin (g/gun) - yeni alan (v9)
    val reqTrpG: Double = 0.0,          // Triptofan (g/gun) - yeni alan (v9)
    val reqSG: Double = 0.0,            // Sulfur (g/gun) - yeni alan (v9)

    // Meta
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

// Tür sabitleri
object AnimalSpecies {
    const val SIGIR   = "SIGIR"
    const val MANDA   = "MANDA"
    const val KOYUN   = "KOYUN"
    const val KECI    = "KECI"
    const val KANATLI = "KANATLI"
    const val SU      = "SU"
    const val AT      = "AT"
    const val TAVSAN  = "TAVSAN"
}

// Kategori sabitleri
object AnimalCategory {
    // Sığır
    const val SUT_INEGI_ERKEN   = "SUT_INEGI_ERKEN"
    const val SUT_INEGI_ORTA    = "SUT_INEGI_ORTA"
    const val SUT_INEGI_GEC     = "SUT_INEGI_GEC"
    const val KURU_INEK_UZAK    = "KURU_INEK_UZAK"
    const val KURU_INEK_YAKIN   = "KURU_INEK_YAKIN"
    const val BESI_BASLANGIC    = "BESI_BASLANGIC"
    const val BESI_BUYUTME      = "BESI_BUYUTME"
    const val BESI_BITIRME      = "BESI_BITIRME"
    const val DUVE_0_6          = "DUVE_0_6"
    const val DUVE_6_12         = "DUVE_6_12"
    const val DUVE_12_24        = "DUVE_12_24"
    const val BUZAGI             = "BUZAGI"
    const val DANA               = "DANA"

    // Manda
    const val MANDA_SUT         = "MANDA_SUT"
    const val MANDA_BESI        = "MANDA_BESI"

    // Koyun
    const val KOYUN_SUT         = "KOYUN_SUT"
    const val KOYUN_BESI        = "KOYUN_BESI"
    const val KOYUN_GEBE        = "KOYUN_GEBE"
    const val KOYUN_EMZIREN     = "KOYUN_EMZIREN"
    const val KUZU_BESI         = "KUZU_BESI"
    const val KUZU_BESI_BASLANGIC = "KUZU_BESI_BASLANGIC"
    const val KUZU_BESI_BITIS     = "KUZU_BESI_BITIS"

    // Keçi
    const val KECI_SUT          = "KECI_SUT"
    const val KECI_BESI         = "KECI_BESI"
    const val KECI_ANKARA       = "KECI_ANKARA"
    const val OGLAK_BESI        = "OGLAK_BESI"

    // Kanatlı
    const val BROILER_BASLANGIC = "BROILER_BASLANGIC"
    const val BROILER_BUYUTME   = "BROILER_BUYUTME"
    const val BROILER_BITIRME   = "BROILER_BITIRME"
    const val YUMURTACI_PILIC   = "YUMURTACI_PILIC"
    const val YUMURTACI_YUM     = "YUMURTACI_YUM"
    const val HINDI_BUYUTME     = "HINDI_BUYUTME"
    const val BILDIRCIN_YUM     = "BILDIRCIN_YUM"
    const val YUMURTACI_YASLI   = "YUMURTACI_YASLI"
    const val HINDI_BESI        = "HINDI_BESI"
    const val BILDIRCIN_BESI    = "BILDIRCIN_BESI"
    const val ORDEK_BESI        = "ORDEK_BESI"
    const val KAZ_BESI          = "KAZ_BESI"

    // Tavşan
    const val TAVSAN_BUYUTME    = "TAVSAN_BUYUTME"
    const val TAVSAN_GEBE       = "TAVSAN_GEBE"
    const val TAVSAN_EMZIREN    = "TAVSAN_EMZIREN"
}