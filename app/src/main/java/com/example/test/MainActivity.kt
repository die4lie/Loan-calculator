package com.example.test

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.viewpager2.widget.ViewPager2
import com.example.test.ui.theme.DebtInitialData
import com.example.test.ui.theme.LoanParameters
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayoutMediator

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val tabLayout = findViewById<TabLayout>(R.id.tabLayout)
        val viewPager = findViewById<ViewPager2>(R.id.viewPager)

        val adapter = TabPagerAdapter(this)
        viewPager.adapter = adapter
        val model = ViewModelProvider(this).get(InitialLoanDataModel::class.java)

        TabLayoutMediator(tabLayout, viewPager) { tab  , position ->
            tab.text = when (position) {
                0 -> "Monthly payment"
                1 -> "Payments table"
                else -> "-"
            }
        }.attach()
    }
}

// Shared model
class InitialLoanDataModel : ViewModel() {
    var loanParameters = MutableLiveData<DebtInitialData>()
}