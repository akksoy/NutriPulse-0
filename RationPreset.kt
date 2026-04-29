package com.nutripulse.app.data.model

data class RationPreset(
    val id: String,
    val name: String,
    val emoji: String,
    val color: String,
    val description: String,
    val calibrationVersion: String,
    val ndfMin: Double,
    val ndfMax: Double,
    val peNdfMin: Double,
    val cpMax: Double,
    val roughageMinPct: Double,
    val starchMax: Double,
    val sugarMax: Double,
    val fatMax: Double,
    val caPRatioMin: Double,
    val caPRatioMax: Double,
    val dcadMin: Double,
    val ureaMaxKg: Double
)

object RationPresets {
    private val base = RationPreset(
        id = "",
        name = "",
        emoji = "📊",
        color = "#00E5A0",
        description = "",
        calibrationVersion = "NP-2026.04",
        ndfMin = 30.0,
        ndfMax = 38.0,
        peNdfMin = 19.0,
        cpMax = 19.0,
        roughageMinPct = 40.0,
        starchMax = 26.0,
        sugarMax = 8.0,
        fatMax = 7.0,
        caPRatioMin = 1.4,
        caPRatioMax = 2.2,
        dcadMin = 220.0,
        ureaMaxKg = 0.20
    )

    val MILK_BALANCED = base.copy(
        id = "milk_balanced",
        name = "Dengeli Süt",
        description = "Süt inekleri için dengeli ve güvenli başlangıç rasyonu"
    )

    val MILK_HIGH_YIELD = base.copy(
        id = "milk_high_yield",
        name = "Yüksek Verim",
        emoji = "⚡",
        color = "#FFC400",
        description = "Yüksek süt verimi için enerji yoğun rasyon",
        ndfMin = 28.0,
        ndfMax = 36.0,
        peNdfMin = 18.0,
        cpMax = 20.0,
        roughageMinPct = 35.0,
        starchMax = 29.0
    )

    val MILK_LOW_COST = base.copy(
        id = "milk_low_cost",
        name = "Düşük Maliyet",
        emoji = "💰",
        color = "#3AA7FF",
        description = "Maliyet odaklı süt rasyonu",
        ndfMin = 32.0,
        ndfMax = 42.0,
        peNdfMin = 20.0,
        cpMax = 17.0,
        roughageMinPct = 45.0,
        starchMax = 24.0,
        dcadMin = 250.0
    )

    val MILK_RUMEN_SAFE = base.copy(
        id = "milk_rumen_safe",
        name = "Sağlık Odaklı (Rumen Safe)",
        emoji = "🛡️",
        color = "#00BFA5",
        description = "Rumen sağlığını koruyan düşük asidoz riskli rasyon",
        ndfMin = 35.0,
        ndfMax = 45.0,
        peNdfMin = 22.0,
        cpMax = 18.0,
        roughageMinPct = 50.0,
        starchMax = 22.0,
        sugarMax = 7.0,
        dcadMin = 280.0,
        ureaMaxKg = 0.15
    )

    val MILK_TRANSITION = base.copy(
        id = "milk_transition",
        name = "Geçiş Dönemi",
        emoji = "🔄",
        color = "#7C4DFF",
        description = "Kuru dönemden sağım dönemine geçiş rasyonu",
        ndfMin = 33.0,
        ndfMax = 42.0,
        peNdfMin = 21.0,
        cpMax = 18.5,
        roughageMinPct = 45.0,
        starchMax = 25.0,
        dcadMin = 260.0,
        ureaMaxKg = 0.18
    )

    val FATTENING_FAST_GROWTH = base.copy(
        id = "fattening_fast_growth",
        name = "Hızlı Büyüme",
        emoji = "🚀",
        color = "#FF5722",
        description = "Besi sığırında hızlı canlı ağırlık artışı",
        ndfMin = 20.0,
        ndfMax = 30.0,
        peNdfMin = 14.0,
        cpMax = 18.0,
        roughageMinPct = 20.0,
        starchMax = 38.0,
        sugarMax = 10.0,
        fatMax = 7.0,
        caPRatioMin = 1.2,
        caPRatioMax = 1.8,
        dcadMin = 120.0,
        ureaMaxKg = 0.25
    )

    val FATTENING_ECONOMIC = base.copy(
        id = "fattening_economic",
        name = "Ekonomik Besi",
        emoji = "💵",
        color = "#4CAF50",
        description = "Maliyet etkin besi performansı",
        ndfMin = 24.0,
        ndfMax = 34.0,
        peNdfMin = 16.0,
        cpMax = 16.0,
        roughageMinPct = 28.0,
        starchMax = 32.0,
        sugarMax = 9.0,
        fatMax = 6.0,
        caPRatioMin = 1.3,
        caPRatioMax = 2.0,
        dcadMin = 150.0,
        ureaMaxKg = 0.22
    )

    val FATTENING_ROUGHAGE = base.copy(
        id = "fattening_roughage",
        name = "Kaba Yem Ağırlıklı",
        emoji = "🌾",
        color = "#8BC34A",
        description = "Kaba yem ağırlıklı mera destekli besi",
        ndfMin = 35.0,
        ndfMax = 48.0,
        peNdfMin = 22.0,
        cpMax = 14.0,
        roughageMinPct = 55.0,
        starchMax = 18.0,
        sugarMax = 8.0,
        caPRatioMin = 1.4,
        caPRatioMax = 2.2,
        dcadMin = 200.0,
        ureaMaxKg = 0.12
    )

    val FATTENING_FINISHING = base.copy(
        id = "fattening_finishing",
        name = "Yoğun Besi (Finishing)",
        emoji = "🏁",
        color = "#E91E63",
        description = "Son dönem yoğun besi ve yağlanma",
        ndfMin = 18.0,
        ndfMax = 28.0,
        peNdfMin = 12.0,
        cpMax = 15.0,
        roughageMinPct = 15.0,
        starchMax = 42.0,
        sugarMax = 8.0,
        fatMax = 8.0,
        caPRatioMin = 1.1,
        caPRatioMax = 1.6,
        dcadMin = 80.0,
        ureaMaxKg = 0.28
    )

    val SHEEP_LAMB_GROWTH = base.copy(
        id = "sheep_lamb_growth",
        name = "Kuzu Büyütme",
        emoji = "🐑",
        color = "#B388FF",
        description = "Kuzu büyütme dönemi yemleme",
        ndfMin = 28.0,
        ndfMax = 38.0,
        peNdfMin = 18.0,
        cpMax = 22.0,
        roughageMinPct = 35.0,
        starchMax = 25.0,
        sugarMax = 8.0,
        fatMax = 5.0,
        caPRatioMin = 1.6,
        caPRatioMax = 2.4,
        dcadMin = 180.0,
        ureaMaxKg = 0.15
    )

    val SHEEP_PREGNANT = base.copy(
        id = "sheep_pregnant",
        name = "Gebelik (Son Dönem)",
        emoji = "🤰",
        color = "#FF80AB",
        description = "Koyun gebelik son dönem destekleme",
        ndfMin = 32.0,
        ndfMax = 44.0,
        peNdfMin = 20.0,
        cpMax = 18.0,
        roughageMinPct = 45.0,
        starchMax = 20.0,
        sugarMax = 7.0,
        fatMax = 5.0,
        caPRatioMin = 1.8,
        caPRatioMax = 2.6,
        dcadMin = 220.0,
        ureaMaxKg = 0.08
    )

    val SHEEP_LACTATION = base.copy(
        id = "sheep_lactation",
        name = "Laktasyon",
        emoji = "🥛",
        color = "#80D8FF",
        description = "Süt döneminde yüksek protein ve enerji",
        ndfMin = 26.0,
        ndfMax = 36.0,
        peNdfMin = 17.0,
        cpMax = 20.0,
        roughageMinPct = 38.0,
        starchMax = 26.0,
        sugarMax = 9.0,
        fatMax = 6.0,
        caPRatioMin = 1.5,
        caPRatioMax = 2.3,
        dcadMin = 200.0,
        ureaMaxKg = 0.12
    )

    val SHEEP_PASTURE = base.copy(
        id = "sheep_pasture",
        name = "Mera Destekli",
        emoji = "🌿",
        color = "#69F0AE",
        description = "Mera ile birlikte takviye besleme",
        ndfMin = 38.0,
        ndfMax = 50.0,
        peNdfMin = 24.0,
        cpMax = 16.0,
        roughageMinPct = 55.0,
        starchMax = 16.0,
        sugarMax = 8.0,
        caPRatioMin = 1.6,
        caPRatioMax = 2.5,
        dcadMin = 200.0,
        ureaMaxKg = 0.06
    )

    val GOAT_HIGH_YIELD = base.copy(
        id = "goat_high_yield",
        name = "Yüksek Süt Verimi",
        emoji = "🐐",
        color = "#FFD740",
        description = "Yüksek süt verimli keçi rasyonu",
        ndfMin = 28.0,
        ndfMax = 38.0,
        peNdfMin = 18.0,
        cpMax = 19.0,
        roughageMinPct = 38.0,
        starchMax = 26.0,
        sugarMax = 9.0,
        fatMax = 6.0,
        caPRatioMin = 1.5,
        caPRatioMax = 2.3,
        dcadMin = 200.0,
        ureaMaxKg = 0.14
    )

    val GOAT_LOW_COST = base.copy(
        id = "goat_low_cost",
        name = "Düşük Maliyet",
        emoji = "💰",
        color = "#40C4FF",
        description = "Keçi için maliyet etkin rasyon",
        ndfMin = 32.0,
        ndfMax = 44.0,
        peNdfMin = 20.0,
        cpMax = 16.0,
        roughageMinPct = 48.0,
        starchMax = 22.0,
        sugarMax = 8.0,
        caPRatioMin = 1.5,
        caPRatioMax = 2.4,
        dcadMin = 180.0,
        ureaMaxKg = 0.10
    )

    val GOAT_PASTURE_SUPPLEMENT = base.copy(
        id = "goat_pasture_supplement",
        name = "Mera + Takviye",
        emoji = "🌱",
        color = "#64FFDA",
        description = "Mera ile birlikte dengeli takviye",
        ndfMin = 36.0,
        ndfMax = 48.0,
        peNdfMin = 22.0,
        cpMax = 15.0,
        roughageMinPct = 52.0,
        starchMax = 18.0,
        sugarMax = 7.0,
        caPRatioMin = 1.6,
        caPRatioMax = 2.5,
        dcadMin = 180.0,
        ureaMaxKg = 0.08
    )

    val GOAT_PREGNANCY = base.copy(
        id = "goat_pregnancy",
        name = "Gebelik Destek",
        emoji = "🤱",
        color = "#EA80FC",
        description = "Keçi gebelik dönemi destekleme",
        ndfMin = 30.0,
        ndfMax = 40.0,
        peNdfMin = 19.0,
        cpMax = 17.0,
        roughageMinPct = 42.0,
        starchMax = 22.0,
        sugarMax = 7.0,
        fatMax = 5.0,
        caPRatioMin = 1.7,
        caPRatioMax = 2.5,
        dcadMin = 200.0,
        ureaMaxKg = 0.10
    )

    val BROILER_STARTER = base.copy(
        id = "broiler_starter",
        name = "Starter",
        emoji = "🐣",
        color = "#FFAB40",
        description = "Broyler başlangıç dönemi (0-10 gün)",
        ndfMin = 4.0,
        ndfMax = 10.0,
        peNdfMin = 0.0,
        cpMax = 26.0,
        roughageMinPct = 0.0,
        starchMax = 42.0,
        sugarMax = 6.0,
        fatMax = 8.0,
        caPRatioMin = 1.8,
        caPRatioMax = 2.6,
        dcadMin = 0.0,
        ureaMaxKg = 0.0
    )

    val BROILER_GROWER = base.copy(
        id = "broiler_grower",
        name = "Grower",
        emoji = "🐥",
        color = "#FF6E40",
        description = "Broyler büyütme dönemi (11-24 gün)",
        ndfMin = 5.0,
        ndfMax = 12.0,
        peNdfMin = 0.0,
        cpMax = 23.0,
        roughageMinPct = 0.0,
        starchMax = 44.0,
        sugarMax = 7.0,
        fatMax = 9.0,
        caPRatioMin = 1.7,
        caPRatioMax = 2.5,
        dcadMin = 0.0,
        ureaMaxKg = 0.0
    )

    val BROILER_FINISHER = base.copy(
        id = "broiler_finisher",
        name = "Finisher",
        emoji = "🍗",
        color = "#FF5252",
        description = "Broyler bitiş dönemi (25-son)",
        ndfMin = 4.0,
        ndfMax = 10.0,
        peNdfMin = 0.0,
        cpMax = 20.0,
        roughageMinPct = 0.0,
        starchMax = 46.0,
        sugarMax = 6.0,
        fatMax = 10.0,
        caPRatioMin = 1.6,
        caPRatioMax = 2.4,
        dcadMin = 0.0,
        ureaMaxKg = 0.0
    )

    val BROILER_ECONOMIC = base.copy(
        id = "broiler_economic",
        name = "Ekonomik Yem",
        emoji = "💵",
        color = "#78909C",
        description = "Düşük maliyetli broyler yemi",
        ndfMin = 6.0,
        ndfMax = 14.0,
        peNdfMin = 0.0,
        cpMax = 20.0,
        roughageMinPct = 0.0,
        starchMax = 48.0,
        sugarMax = 8.0,
        fatMax = 7.0,
        caPRatioMin = 1.5,
        caPRatioMax = 2.3,
        dcadMin = 0.0,
        ureaMaxKg = 0.0
    )

    val BROILER_HIGH_PERF = base.copy(
        id = "broiler_high_perf",
        name = "Yüksek Performans",
        emoji = "⚡",
        color = "#FFD600",
        description = "Maksimum büyüme performansı",
        ndfMin = 3.0,
        ndfMax = 8.0,
        peNdfMin = 0.0,
        cpMax = 24.0,
        roughageMinPct = 0.0,
        starchMax = 40.0,
        sugarMax = 5.0,
        fatMax = 10.0,
        caPRatioMin = 1.8,
        caPRatioMax = 2.8,
        dcadMin = 0.0,
        ureaMaxKg = 0.0
    )

    val LAYER_HIGH_YIELD = base.copy(
        id = "layer_high_yield",
        name = "Yüksek Verim",
        emoji = "🥚",
        color = "#FFEA00",
        description = "Yüksek yumurta verimi için optimize",
        ndfMin = 8.0,
        ndfMax = 16.0,
        peNdfMin = 0.0,
        cpMax = 18.0,
        roughageMinPct = 0.0,
        starchMax = 40.0,
        sugarMax = 6.0,
        fatMax = 6.0,
        caPRatioMin = 3.5,
        caPRatioMax = 4.5,
        dcadMin = 0.0,
        ureaMaxKg = 0.0
    )

    val LAYER_SHELL_QUALITY = base.copy(
        id = "layer_shell_quality",
        name = "Kabuk Kalitesi",
        emoji = "🔘",
        color = "#ADFF2F",
        description = "Kaliteli kabuk için kalsiyum desteği",
        ndfMin = 10.0,
        ndfMax = 18.0,
        peNdfMin = 0.0,
        cpMax = 17.0,
        roughageMinPct = 0.0,
        starchMax = 38.0,
        sugarMax = 5.0,
        fatMax = 5.0,
        caPRatioMin = 4.0,
        caPRatioMax = 5.0,
        dcadMin = 0.0,
        ureaMaxKg = 0.0
    )

    val LAYER_ECONOMIC = base.copy(
        id = "layer_economic",
        name = "Ekonomik Üretim",
        emoji = "💰",
        color = "#8D6E63",
        description = "Düşük maliyetli yumurta üretimi",
        ndfMin = 12.0,
        ndfMax = 20.0,
        peNdfMin = 0.0,
        cpMax = 16.0,
        roughageMinPct = 0.0,
        starchMax = 42.0,
        sugarMax = 8.0,
        fatMax = 5.0,
        caPRatioMin = 3.0,
        caPRatioMax = 4.0,
        dcadMin = 0.0,
        ureaMaxKg = 0.0
    )

    val LAYER_PEAK = base.copy(
        id = "layer_peak",
        name = "Peak Production",
        emoji = "📈",
        color = "#00E676",
        description = "Pik verim dönemi yoğun besleme",
        ndfMin = 6.0,
        ndfMax = 14.0,
        peNdfMin = 0.0,
        cpMax = 19.0,
        roughageMinPct = 0.0,
        starchMax = 38.0,
        sugarMax = 5.0,
        fatMax = 7.0,
        caPRatioMin = 3.8,
        caPRatioMax = 4.8,
        dcadMin = 0.0,
        ureaMaxKg = 0.0
    )

    val LAYER_OLD = base.copy(
        id = "layer_old",
        name = "Yaşlı Tavuk",
        emoji = "🐓",
        color = "#9E9E9E",
        description = "Yaşlı tavuklar için hafif rasyon",
        ndfMin = 14.0,
        ndfMax = 24.0,
        peNdfMin = 0.0,
        cpMax = 15.0,
        roughageMinPct = 0.0,
        starchMax = 45.0,
        sugarMax = 8.0,
        fatMax = 4.0,
        caPRatioMin = 2.8,
        caPRatioMax = 3.8,
        dcadMin = 0.0,
        ureaMaxKg = 0.0
    )

    val CALF_STARTER = base.copy(
        id = "calf_starter",
        name = "Starter",
        emoji = "🍼",
        color = "#4DD0E1",
        description = "Buzağı başlangıç dönemi (0-2 ay)",
        ndfMin = 20.0,
        ndfMax = 30.0,
        peNdfMin = 14.0,
        cpMax = 22.0,
        roughageMinPct = 15.0,
        starchMax = 35.0,
        sugarMax = 8.0,
        fatMax = 8.0,
        caPRatioMin = 1.4,
        caPRatioMax = 2.0,
        dcadMin = 150.0,
        ureaMaxKg = 0.08
    )

    val CALF_FAST_GROWTH = base.copy(
        id = "calf_fast_growth",
        name = "Hızlı Büyüme",
        emoji = "📈",
        color = "#00E676",
        description = "Buzağı hızlı gelişim dönemi",
        ndfMin = 18.0,
        ndfMax = 28.0,
        peNdfMin = 12.0,
        cpMax = 20.0,
        roughageMinPct = 12.0,
        starchMax = 38.0,
        sugarMax = 7.0,
        fatMax = 9.0,
        caPRatioMin = 1.3,
        caPRatioMax = 1.9,
        dcadMin = 120.0,
        ureaMaxKg = 0.10
    )

    val CALF_DIGESTION = base.copy(
        id = "calf_digestion",
        name = "İshal Risk Azaltma",
        emoji = "💊",
        color = "#BA68C8",
        description = "Buzağı ishallerini önlemeye yönelik",
        ndfMin = 24.0,
        ndfMax = 34.0,
        peNdfMin = 16.0,
        cpMax = 18.0,
        roughageMinPct = 20.0,
        starchMax = 28.0,
        sugarMax = 5.0,
        fatMax = 6.0,
        caPRatioMin = 1.5,
        caPRatioMax = 2.2,
        dcadMin = 180.0,
        ureaMaxKg = 0.05
    )

    val CALF_WEANING = base.copy(
        id = "calf_weaning",
        name = "Sütten Kesim",
        emoji = "🎯",
        color = "#FFB74D",
        description = "Sütten kesim geçiş dönemi",
        ndfMin = 28.0,
        ndfMax = 38.0,
        peNdfMin = 18.0,
        cpMax = 18.0,
        roughageMinPct = 30.0,
        starchMax = 30.0,
        sugarMax = 6.0,
        fatMax = 5.0,
        caPRatioMin = 1.6,
        caPRatioMax = 2.4,
        dcadMin = 200.0,
        ureaMaxKg = 0.08
    )

    fun forSpecies(species: String): List<RationPreset> = when (species) {
        AnimalSpecies.SIGIR, AnimalSpecies.MANDA -> listOf(
            MILK_BALANCED, MILK_HIGH_YIELD, MILK_LOW_COST, MILK_RUMEN_SAFE, MILK_TRANSITION,
            FATTENING_FAST_GROWTH, FATTENING_ECONOMIC, FATTENING_ROUGHAGE, FATTENING_FINISHING,
            CALF_STARTER, CALF_FAST_GROWTH, CALF_DIGESTION, CALF_WEANING
        )
        AnimalSpecies.KOYUN -> listOf(
            SHEEP_LAMB_GROWTH, SHEEP_PREGNANT, SHEEP_LACTATION, SHEEP_PASTURE
        )
        AnimalSpecies.KECI -> listOf(
            GOAT_HIGH_YIELD, GOAT_LOW_COST, GOAT_PASTURE_SUPPLEMENT, GOAT_PREGNANCY
        )
        else -> listOf(MILK_BALANCED)
    }
}