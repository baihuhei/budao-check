package com.example.fitcheck

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.fitcheck.data.RecordStore
import com.example.fitcheck.databinding.ActivityMainBinding
import com.example.fitcheck.ui.CalendarFragment
import com.example.fitcheck.ui.HomeFragment
import com.example.fitcheck.ui.StatsFragment

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    // 复用 Fragment 实例：避免每次切换标签都重新 new + 重新 inflate（各页数据在 onResume 中自刷新）
    private val homeFragment by lazy { HomeFragment() }
    private val calendarFragment by lazy { CalendarFragment() }
    private val statsFragment by lazy { StatsFragment() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RecordStore.init(this)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.bottomNav.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_home -> showFragment(homeFragment)
                R.id.nav_calendar -> showFragment(calendarFragment)
                R.id.nav_stats -> showFragment(statsFragment)
                else -> false
            }
        }
        // 触发上面监听，默认显示「打卡」页
        binding.bottomNav.selectedItemId = R.id.nav_home
    }

    private fun showFragment(fragment: Fragment): Boolean {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .commit()
        return true
    }
}
