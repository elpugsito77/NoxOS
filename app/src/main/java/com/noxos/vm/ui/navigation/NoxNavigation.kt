package com.noxos.vm.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.noxos.vm.data.model.OsType
import com.noxos.vm.data.repository.VmRepository
import com.noxos.vm.ui.screens.*

object Routes {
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

    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                machinesFlow = repository.machines,
                onNewVm = { navController.navigate(Routes.CATALOG) },
                onVmClick = { vm -> navController.navigate(Routes.vmDisplay(vm.id)) },
                onStartVm = { vm -> repository.updateStatus(vm.id, com.noxos.vm.data.model.VmStatus.RUNNING) },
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
            val vmId = backStackEntry.arguments?.getString("vmId") ?: return@composable
            val vm = repository.getVm(vmId) ?: return@composable

            VmDisplayScreen(
                vm = vm,
                onBack = { navController.popBackStack() },
                onToggleRun = {
                    if (vm.status == com.noxos.vm.data.model.VmStatus.RUNNING) {
                        repository.updateStatus(vmId, com.noxos.vm.data.model.VmStatus.STOPPED)
                    } else {
                        repository.updateStatus(vmId, com.noxos.vm.data.model.VmStatus.RUNNING)
                    }
                }
            )
        }

        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() })
        }
    }
}
