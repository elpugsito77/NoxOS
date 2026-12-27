package com.noxos.vm.ui.navigation

import android.content.Context
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.noxos.vm.data.model.OsType
import com.noxos.vm.data.repository.VmRepository
import com.noxos.vm.ui.screens.*

object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val CATALOG = "catalog"
    const val VM_CONFIG = "vm_config/{osType}"
    const val VM_DISPLAY = "vm_display/{vmId}"
    const val SETTINGS = "settings"

    fun vmConfig(osType: OsType) = "vm_config/${osType.name}"
    fun vmDisplay(vmId: String) = "vm_display/$vmId"
}

@Composable
fun NoxNavigation(repository: VmRepository) {
    val navController = rememberNavController()
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("noxos", Context.MODE_PRIVATE)
    val hasSeenOnboarding = prefs.getBoolean("onboarding_done", false)

    val startDest = if (hasSeenOnboarding) Routes.HOME else Routes.ONBOARDING

    NavHost(
        navController = navController,
        startDestination = startDest,
        enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 4 } },
        exitTransition = { fadeOut(tween(200)) },
        popEnterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { -it / 4 } },
        popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(200)) { it / 4 } }
    ) {
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                onFinish = {
                    prefs.edit().putBoolean("onboarding_done", true).apply()
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.HOME) {
            HomeScreen(
                machinesFlow = repository.machines,
                onNewVm = { navController.navigate(Routes.CATALOG) },
                onVmClick = { vm -> navController.navigate(Routes.vmDisplay(vm.id)) },
                onStartVm = { vm ->
                    if (vm.isoPath != null) {
                        repository.updateStatus(vm.id, com.noxos.vm.data.model.VmStatus.RUNNING)
                    } else {
                        navController.navigate(Routes.vmDisplay(vm.id))
                    }
                },
                onStopVm = { vm -> repository.updateStatus(vm.id, com.noxos.vm.data.model.VmStatus.STOPPED) },
                onDeleteVm = { vm -> repository.deleteVm(vm.id) },
                onSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }

        composable(Routes.CATALOG) {
            CatalogScreen(
                onOsSelected = { os -> navController.navigate(Routes.vmConfig(os)) },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.VM_CONFIG,
            arguments = listOf(navArgument("osType") { type = NavType.StringType })
        ) { backStackEntry ->
            val osType = OsType.valueOf(backStackEntry.arguments?.getString("osType") ?: "UBUNTU")
            VmConfigScreen(
                osType = osType,
                onCreateVm = { name, ram, disk, cpu ->
                    repository.createVm(name, osType, ram, disk, cpu)
                    navController.popBackStack(Routes.HOME, inclusive = false)
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.VM_DISPLAY,
            arguments = listOf(navArgument("vmId") { type = NavType.StringType })
        ) { backStackEntry ->
            val vmId = backStackEntry.arguments?.getString("vmId") ?: ""
            val machines by repository.machines.collectAsState()
            val vm = machines.find { it.id == vmId }

            VmDisplayScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
                onToggleRun = {
                    try {
                        val currentVm = repository.getVm(vmId)
                        if (currentVm != null && currentVm.isoPath != null) {
                            if (currentVm.status == com.noxos.vm.data.model.VmStatus.RUNNING) {
                                repository.updateStatus(vmId, com.noxos.vm.data.model.VmStatus.STOPPED)
                            } else {
                                repository.updateStatus(vmId, com.noxos.vm.data.model.VmStatus.RUNNING)
                                Toast.makeText(context, "Iniciando ${currentVm.name}...", Toast.LENGTH_SHORT).show()
                            }
                        }
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error: ${e.message}", Toast.LENGTH_LONG).show()
                    }
                },
                onIsoSelected = { uriString ->
                    try {
                        repository.updateIsoPath(vmId, uriString)
                        Toast.makeText(context, "ISO seleccionada", Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        Toast.makeText(context, "Error al seleccionar ISO", Toast.LENGTH_LONG).show()
                    }
                }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
