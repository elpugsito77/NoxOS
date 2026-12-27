package com.noxos.vm.data.model

import java.util.UUID

data class VirtualMachine(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val osType: OsType,
    val ramMb: Int,
    val diskGb: Int,
    val cpuCores: Int,
    val isoPath: String? = null,
    val diskImagePath: String? = null,
    val status: VmStatus = VmStatus.STOPPED,
    val createdAt: Long = System.currentTimeMillis()
)

enum class VmStatus(val label: String) {
    STOPPED("Detenida"),
    RUNNING("Corriendo"),
    PAUSED("Pausada"),
    DOWNLOADING("Descargando ISO"),
    CREATING("Creando disco"),
    ERROR("Error")
}
