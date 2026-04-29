package com.nutripulse.app

import android.graphics.Color
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.nutripulse.app.databinding.ActivityMainBinding
import com.nutripulse.app.ui.animal.AnimalListFragment
import com.nutripulse.app.ui.feed.FeedFragment
import com.nutripulse.app.ui.ration.RationStudioFragment
import com.nutripulse.app.ui.report.ReportFragment
import com.nutripulse.app.ui.settings.SettingsFragment
import com.nutripulse.app.ui.stock.StockFragment
import io.grpc.ManagedChannelBuilder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import ration.RationOptimizerGrpc
import ration.Ration

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            loadFragment(HomeFragment())
            setActiveTab(0)
        }
        setupBottomNav()

        // gRPC test çağrısı
        testGrpcCall()
    }

    private fun setupBottomNav() {
        binding.tabHome.setOnClickListener    { loadFragment(HomeFragment());          setActiveTab(0) }
        binding.tabFeed.setOnClickListener    { loadFragment(FeedFragment());          setActiveTab(1) }
        binding.tabRation.setOnClickListener  { loadFragment(RationStudioFragment()); setActiveTab(2) }
        binding.tabStock.setOnClickListener   { loadFragment(StockFragment());         setActiveTab(3) }
        binding.tabReport.setOnClickListener  { loadFragment(ReportFragment());        setActiveTab(4) }
    }

    fun loadFragment(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .commit()
    }

    fun loadFragmentBackStack(fragment: Fragment) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, fragment)
            .addToBackStack(null).commit()
    }

    private fun setActiveTab(index: Int) {
        val tabs = listOf(
            binding.tabHome, binding.tabFeed,
            binding.tabRation, binding.tabStock, binding.tabReport
        )
        tabs.forEachIndexed { i, tab ->
            val label = tab.getChildAt(1) as? TextView ?: return@forEachIndexed
            label.setTextColor(
                if (i == index) Color.parseColor("#14B8A6") else Color.parseColor("#475569")
            )
        }
    }

    private fun testGrpcCall() {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val channel = ManagedChannelBuilder.forAddress("10.0.2.2", 50051) // Sunucu IP/port
                    .usePlaintext()
                    .build()
                val stub = RationOptimizerGrpc.newBlockingStub(channel)

                val ingredient = Ration.Ingredient.newBuilder()
                    .setName("Corn")
                    .setPrice(5.0)
                    .putNutrients("CP", 8.0)
                    .setMinKg(0.0)
                    .setMaxKg(10.0)
                    .build()
                val target = Ration.Target.newBuilder()
                    .setName("CP")
                    .setValue(7.0)
                    .setMin(6.0)
                    .setMax(8.0)
                    .build()
                val request = Ration.OptimizeRequest.newBuilder()
                    .addIngredients(ingredient)
                    .addTargets(target)
                    .setTotalDmKg(10.0)
                    .build()
                val response = stub.optimize(request)
                runOnUiThread {
                    binding.root.post {
                        // Sonucu ekrana yazdır
                        // Örneğin bir TextView ekleyip burada gösterilebilir
                    }
                }
                channel.shutdown()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}