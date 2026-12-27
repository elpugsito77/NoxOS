package com.noxos.vm.data.repository

import com.noxos.vm.data.model.OsType
import com.noxos.vm.data.model.VirtualMachine
import com.noxos.vm.data.model.VmStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class VmRepository {

    private val _machines = MutableStateFlow<List<VirtualMachine>>(emptyList())
    val machines: StateFlow<List<VirtualMachine>> = _machines.asStateFlow()

    fun createVm(name: String, osType: OsType, ramMb: Int, diskGb: Int, cpuCores: Int): VirtualMachine {
        val vm = VirtualMachine(
            name = name,
            osType = osType,
            ramMb = ramMb,
            diskGb = diskGb,
            cpuCores = cpuCores
        )
        _machines.update { it + vm }
        return vm
    }

    fun updateStatus(vmId: String, status: VmStatus) {
        _machines.update { list ->
            list.map { if (it.id == vmId) it.copy(status = status) else it }
        }
    }

    fun deleteVm(vmId: String) {
        _machines.update { list -> list.filter { it.id != vmId } }
    }

    fun updateIsoPath(vmId: String, isoPath: String) {
        _machines.update { list ->
            list.map { if (it.id == vmId) it.copy(isoPath = isoPath) else it }
        }
    }

    fun getVm(vmId: String): VirtualMachine? {
        return _machines.value.find { it.id == vmId }
    }
}
