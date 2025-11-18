package com.example.projetofreelance.view

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.example.projetofreelance.R
import com.example.projetofreelance.databinding.ActivityHomeBinding
import com.example.projetofreelance.view.fragments.FeedFragment
import com.example.projetofreelance.view.fragments.MeusProjetosFragment
import com.example.projetofreelance.view.fragments.PerfilFragment

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding

    private var feedFragment: Fragment = FeedFragment()
    private var meusProjetosFragment: Fragment = MeusProjetosFragment()
    private var perfilFragment: Fragment = PerfilFragment()

    private var activeFragment: Fragment = feedFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction().apply {
                add(R.id.fragment_container, feedFragment, "FEED")
                add(R.id.fragment_container, meusProjetosFragment, "MEUS_PROJETOS")
                add(R.id.fragment_container, perfilFragment, "PERFIL")

                hide(meusProjetosFragment)
                hide(perfilFragment)
            }.commit()
            activeFragment = feedFragment
        } else {
            supportFragmentManager.findFragmentByTag("FEED")?.let {
                feedFragment = it as FeedFragment
            }
            supportFragmentManager.findFragmentByTag("MEUS_PROJETOS")?.let {
                meusProjetosFragment = it as MeusProjetosFragment
            }
            supportFragmentManager.findFragmentByTag("PERFIL")?.let {
                perfilFragment = it as PerfilFragment
            }
        }

        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_feed -> {
                    supportFragmentManager.beginTransaction()
                        .hide(activeFragment)
                        .show(feedFragment)
                        .commitNow()
                    activeFragment = feedFragment
                    true
                }
                R.id.nav_meus_projetos -> {
                    supportFragmentManager.beginTransaction()
                        .hide(activeFragment)
                        .show(meusProjetosFragment)
                        .commitNow()
                    activeFragment = meusProjetosFragment
                    true
                }
                R.id.nav_perfil -> {
                    supportFragmentManager.beginTransaction()
                        .hide(activeFragment)
                        .show(perfilFragment)
                        .commitNow()
                    activeFragment = perfilFragment
                    true
                }
                else -> false
            }
        }
    }
}