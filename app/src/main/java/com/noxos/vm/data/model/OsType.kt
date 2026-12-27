package com.noxos.vm.data.model

enum class OsType(
    val displayName: String,
    val description: String,
    val iconEmoji: String,
    val downloadUrl: String,
    val defaultRamMb: Int,
    val defaultDiskGb: Int,
    val defaultCpuCores: Int
) {
    WINDOWS(
        displayName = "Windows",
        description = "Windows 10/11 — Escritorio completo, apps de PC, gaming",
        iconEmoji = "🪟",
        downloadUrl = "https://www.microsoft.com/software-download/windows11",
        defaultRamMb = 2048,
        defaultDiskGb = 32,
        defaultCpuCores = 2
    ),
    KALI_LINUX(
        displayName = "Kali Linux",
        description = "Distribución de seguridad y pentesting — 600+ herramientas",
        iconEmoji = "🐉",
        downloadUrl = "https://www.kali.org/get-kali/#kali-installer-images",
        defaultRamMb = 1024,
        defaultDiskGb = 16,
        defaultCpuCores = 2
    ),
    UBUNTU(
        displayName = "Ubuntu",
        description = "Linux fácil de usar — Perfecto para desarrollo y uso diario",
        iconEmoji = "🐧",
        downloadUrl = "https://releases.ubuntu.com/",
        defaultRamMb = 1024,
        defaultDiskGb = 16,
        defaultCpuCores = 2
    )
}
