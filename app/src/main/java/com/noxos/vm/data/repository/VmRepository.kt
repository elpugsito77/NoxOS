package com.noxos.vm.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.noxos.vm.data.model.OsType
import com.noxos.vm.data.model.VirtualMachine
import com.noxos.vm.data.model.VmStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.json.JSONArray
import org.json.JSONObject

class VmRepository(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("noxos_vms", Context.MODE_PRIVATE)
    private val _machines = MutableStateFlow<List<VirtualMachine>>(emptyList())
    val machines: StateFlow<List<VirtualMachine>> = _machines.asStateFlow()

    init {
        _machines.value = loadFromPrefs()
    }

    fun createVm(name: String, osType: OsType, ramMb: Int, diskGb: Int, cpuCores: Int): VirtualMachine {
        val vm = VirtualMachine(
            name = name,
            osType = osType,
            ramMb = ramMb,
            diskGb = diskGb,
            cpuCores = cpuCores
        )
        _machines.update { it + vm }
        saveToPrefs()
        return vm
    }

    fun updateStatus(vmId: String, status: VmStatus) {
        _machines.update { list ->
            list.map { if (it.id == vmId) it.copy(status = status) else it }
        }
        saveToPrefs()
    }

    fun updateIsoPath(vmId: String, isoPath: String) {
        _machines.update { list ->
            list.map { if (it.id == vmId) it.copy(isoPath = isoPath) else it }
        }
        saveToPrefs()
    }

    fun deleteVm(vmId: String) {
        _machines.update { list -> list.filter { it.id != vmId } }
        saveToPrefs()
    }

    fun getVm(vmId: String): VirtualMachine? {
        return _machines.value.find { it.id == vmId }
    }

    private fun saveToPrefs() {
        val arr = JSONArray()
        for (vm in _machines.value) {
            arr.put(JSONObject().apply {
                put("id", vm.id)
                put("name", vm.name)
                put("osType", vm.osType.name)
                put("ramMb", vm.ramMb)
                put("diskGb", vm.diskGb)
                put("cpuCores", vm.cpuCores)
                put("isoPath", vm.isoPath ?: "")
                put("diskImagePath", vm.diskImagePath ?: "")
                put("status", vm.status.name)
                put("createdAt", vm.createdAt)
            })
        }
        prefs.edit().putString("vms", arr.toString()).apply()
    }

    private fun loadFromPrefs(): List<VirtualMachine> {
        val json = prefs.getString("vms", null) ?: return emptyList()
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                VirtualMachine(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    osType = try { OsType.valueOf(obj.getString("osType")) } catch (_: Exception) { OsType.UBUNTU },
                    ramMb = obj.getInt("ramMb"),
                    diskGb = obj.getInt("diskGb"),
                    cpuCores = obj.getInt("cpuCores"),
                    isoPath = obj.getString("isoPath").ifEmpty { null },
                    diskImagePath = obj.getString("diskImagePath").ifEmpty { null },
                    status = VmStatus.STOPPED,
                    createdAt = obj.optLong("createdAt", System.currentTimeMillis())
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
