package com.nutripulse.app.data.solver

import com.nutripulse.app.data.model.AnimalSpecies

/**
 * Her hayvan türü için önemli besin analizi parametreleri
 */
object SpeciesNutrientConfig {

    data class NutrientInfo(
        val key: String,           // Nutrient anahtarı (nel, cp, ca, p vb.)
        val displayName: String,   // Ekranda gösterilecek isim
        val unit: String,         // Birim (MJ, %, g, mg)
        val priority: Int,         // Öncelik sırası (1=en önemli)
        val isMinGoal: Boolean    // Min hedef mi? (true=minimum hedef, false=maksimum hedef)
    )

    fun getNutrientsForSpecies(species: String): List<NutrientInfo> {
        return when (species) {
            AnimalSpecies.SIGIR, AnimalSpecies.MANDA -> getCattleNutrients()
            AnimalSpecies.KOYUN, AnimalSpecies.KECI -> getSheepGoatNutrients()
            // AnimalSpecies.KANATLI -> getPoultryNutrients()
            // AnimalSpecies.SU -> getAquacultureNutrients()
            // AnimalSpecies.AT -> getHorseNutrients()
            // AnimalSpecies.TAVSAN -> getRabbitNutrients()
            else -> getCattleNutrients()
        }
    }

    private fun getCattleNutrients(): List<NutrientInfo> = listOf(
        NutrientInfo("nel", "NEL", "MJ/kg KM", 1, true),
        NutrientInfo("me", "ME", "MJ/kg KM", 2, true),
        NutrientInfo("cp", "HP", "% KM", 3, true),
        NutrientInfo("ndf", "NDF", "% KM", 4, true),
        NutrientInfo("adf", "ADF", "% KM", 5, true),
        NutrientInfo("ca", "Ca", "% KM", 6, true),
        NutrientInfo("p", "P", "% KM", 7, true),
        NutrientInfo("mg", "Mg", "% KM", 8, true),
        NutrientInfo("k", "K", "% KM", 9, true),
        NutrientInfo("na", "Na", "% KM", 10, true),
        NutrientInfo("rdp", "RDP", "% KM", 11, true),
        NutrientInfo("rup", "RUP", "% KM", 12, true),
        NutrientInfo("lys", "Liz", "% KM", 13, true),
        NutrientInfo("met", "Met", "% KM", 14, true)
    )

    private fun getSheepGoatNutrients(): List<NutrientInfo> = listOf(
        NutrientInfo("nel", "NEL", "MJ/kg KM", 1, true),
        NutrientInfo("me", "ME", "MJ/kg KM", 2, true),
        NutrientInfo("cp", "HP", "% KM", 3, true),
        NutrientInfo("ndf", "NDF", "% KM", 4, true),
        NutrientInfo("ca", "Ca", "% KM", 5, true),
        NutrientInfo("p", "P", "% KM", 6, true),
        NutrientInfo("mg", "Mg", "% KM", 7, true),
        NutrientInfo("se", "Se", "mg/kg", 8, true),
        NutrientInfo("cu", "Cu", "mg/kg", 9, true),
        NutrientInfo("zn", "Zn", "mg/kg", 10, true),
        NutrientInfo("vitA", "Vit A", "IU/kg", 11, true),
        NutrientInfo("vitE", "Vit E", "IU/kg", 12, true)
    )

    private fun getPoultryNutrients(): List<NutrientInfo> = listOf(
        NutrientInfo("me", "ME", "kcal/kg", 1, true),
        NutrientInfo("cp", "HP", "% KM", 2, true),
        NutrientInfo("ca", "Ca", "% KM", 3, true),
        NutrientInfo("p", "P", "% KM", 4, true),
        NutrientInfo("na", "NaCl", "% KM", 5, true),
        NutrientInfo("lys", "Liz", "% KM", 6, true),
        NutrientInfo("met", "Met", "% KM", 7, true),
        NutrientInfo("thr", "Tre", "% KM", 8, true),
        NutrientInfo("trp", "Trp", "% KM", 9, true),
        NutrientInfo("fat", "Yağ", "% KM", 10, false),
        NutrientInfo("linoleic", "Linoleik", "% KM", 11, true)
    )

    private fun getAquacultureNutrients(): List<NutrientInfo> = listOf(
        NutrientInfo("me", "ME", "kcal/kg", 1, true),
        NutrientInfo("cp", "HP", "% KM", 2, true),
        NutrientInfo("fat", "Yağ", "% KM", 3, true),
        NutrientInfo("ca", "Ca", "% KM", 4, true),
        NutrientInfo("p", "P", "% KM", 5, true),
        NutrientInfo("lys", "Liz", "% KM", 6, true),
        NutrientInfo("met", "Met", "% KM", 7, true),
        NutrientInfo("carp", "Karbonhidrat", "% KM", 8, false)
    )

    private fun getHorseNutrients(): List<NutrientInfo> = listOf(
        NutrientInfo("de", "DE", "Mcal/kg", 1, true),
        NutrientInfo("cp", "HP", "% KM", 2, true),
        NutrientInfo("ndf", "NDF", "% KM", 3, true),
        NutrientInfo("ca", "Ca", "% KM", 4, true),
        NutrientInfo("p", "P", "% KM", 5, true),
        NutrientInfo("lys", "Liz", "% KM", 6, true),
        NutrientInfo("vitA", "Vit A", "IU/kg", 7, true),
        NutrientInfo("vitE", "Vit E", "IU/kg", 8, true),
        NutrientInfo("se", "Se", "mg/kg", 9, true),
        NutrientInfo("zn", "Zn", "mg/kg", 10, true)
    )

    private fun getRabbitNutrients(): List<NutrientInfo> = listOf(
        NutrientInfo("de", "DE", "kcal/kg", 1, true),
        NutrientInfo("cp", "HP", "% KM", 2, true),
        NutrientInfo("cf", "HF", "% KM", 3, true),
        NutrientInfo("ca", "Ca", "% KM", 4, true),
        NutrientInfo("p", "P", "% KM", 5, true),
        NutrientInfo("fat", "Yağ", "% KM", 6, true),
        NutrientInfo("lys", "Liz", "% KM", 7, true),
        NutrientInfo("met", "Met", "% KM", 8, true)
    )

    fun getSpeciesDisplayName(species: String): String = when (species) {
        AnimalSpecies.SIGIR -> "Sığır"
        AnimalSpecies.MANDA -> "Manda"
        AnimalSpecies.KOYUN -> "Koyun"
        AnimalSpecies.KECI -> "Keçi"
        // AnimalSpecies.KANATLI -> "Kanatlı"
        // AnimalSpecies.SU -> "Su Ürünleri"
        // AnimalSpecies.AT -> "At"
        // AnimalSpecies.TAVSAN -> "Tavşan"
        else -> "Bilinmeyen"
    }
}