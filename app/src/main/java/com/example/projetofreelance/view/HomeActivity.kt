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

    // 1. Crie instâncias ÚNICAS dos seus fragmentos
    private val feedFragment = FeedFragment()
    private val meusProjetosFragment = MeusProjetosFragment()
    private val perfilFragment = PerfilFragment()

    // 2. Mantenha o controle de qual fragmento está ativo
    private var activeFragment: Fragment = feedFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 3. (MUDANÇA CRÍTICA)
        // Adicione todos os fragmentos de uma vez, esconda os inativos
        // e mostre o 'feedFragment' como padrão.
        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction().apply {
                add(R.id.fragment_container, perfilFragment, "3").hide(perfilFragment)
                add(R.id.fragment_container, meusProjetosFragment, "2").hide(meusProjetosFragment)
                // Adiciona e mostra o feed por último
                add(R.id.fragment_container, feedFragment, "1")
            }.commit()
            activeFragment = feedFragment
        }

        // 4. (MUDANÇA CRÍTICA)
        // Mude a lógica do listener para 'show' e 'hide'
        binding.bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_feed -> {
                    supportFragmentManager.beginTransaction().hide(activeFragment).show(feedFragment).commit()
                    activeFragment = feedFragment
                    true
                }
                R.id.nav_meus_projetos -> {
                    supportFragmentManager.beginTransaction().hide(activeFragment).show(meusProjetosFragment).commit()
                    activeFragment = meusProjetosFragment
                    true
                }
                R.id.nav_perfil -> {
                    supportFragmentManager.beginTransaction().hide(activeFragment).show(perfilFragment).commit()
                    activeFragment = perfilFragment
                    true
                }
                else -> false
            }
        }
    }
}