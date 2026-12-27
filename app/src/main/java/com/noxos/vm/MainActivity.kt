package com.noxos.vm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.noxos.vm.data.repository.VmRepository
import com.noxos.vm.ui.navigation.NoxNavigation
import com.noxos.vm.ui.theme.NoxOSTheme

class MainActivity : ComponentActivity() {

    private val repository = VmRepository()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoxOSTheme {
                NoxNavigation(repository = repository)
            }
        }
    }
}
