package com.noxos.vm.engine

import android.content.Context
import com.noxos.vm.data.model.OsType
import com.noxos.vm.data.model.VirtualMachine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

class QemuEngine(private val context: Context) {

    private val baseDir: File
        get() = File(context.filesDir, "noxos").also { it.mkdirs() }

    private val vmsDir: File
        get() = File(baseDir, "vms").also { it.mkdirs() }

    private val isosDir: File
        get() = File(baseDir, "isos").also { it.mkdirs() }

    private val qemuDir: File
        get() = File(baseDir, "qemu").also { it.mkdirs() }

    private val binDir: File
        get() = File(qemuDir, "bin").also { it.mkdirs() }

    private val libDir: File
        get() = File(qemuDir, "lib").also { it.mkdirs() }

    private val shareDir: File
        get() = File(qemuDir, "share").also { it.mkdirs() }

    fun getVmDir(vmId: String): File = File(vmsDir, vmId).also { it.mkdirs() }

    fun isoDirectory(): File = isosDir

    fun isQemuInstalled(): Boolean {
        return File(binDir, "qemu-system-x86_64").exists() &&
               File(binDir, "qemu-system-aarch64").exists()
    }

    suspend fun extractQemuFiles() = withContext(Dispatchers.IO) {
        if (isQemuInstalled()) return@withContext

        extractAssetFolder("qemu/bin", binDir)
        extractAssetFolder("qemu/lib", libDir)
        extractAssetFolder("qemu/share", shareDir)

        binDir.listFiles()?.forEach { it.setExecutable(true, false) }
    }

    private fun extractAssetFolder(assetPath: String, targetDir: File) {
        targetDir.mkdirs()
        try {
            val files = context.assets.list(assetPath) ?: return
            for (fileName in files) {
                val targetFile = File(targetDir, fileName)
                if (targetFile.exists()) continue
                context.assets.open("$assetPath/$fileName").use { input ->
                    FileOutputStream(targetFile).use { output ->
                        input.copyTo(output)
                    }
                }
            }
        } catch (_: Exception) {}
    }

    fun createDiskImage(vmId: String, sizeGb: Int): File {
        val diskFile = File(getVmDir(vmId), "disk.qcow2")
        if (!diskFile.exists()) {
            try {
                val qemuImg = File(binDir, "qemu-img")
                if (qemuImg.exists()) {
                    val env = arrayOf("LD_LIBRARY_PATH=${libDir.absolutePath}")
                    Runtime.getRuntime().exec(
                        arrayOf(qemuImg.absolutePath, "create", "-f", "qcow2", diskFile.absolutePath, "${sizeGb}G"),
                        env
                    ).waitFor()
                } else {
                    diskFile.createNewFile()
                }
            } catch (_: Exception) {
                diskFile.createNewFile()
            }
        }
        return diskFile
    }

    fun buildQemuCommand(vm: VirtualMachine): List<String> {
        val vmDir = getVmDir(vm.id)
        val diskPath = File(vmDir, "disk.qcow2").absolutePath
        val binaryName = getQemuBinaryName(vm.osType)

        val cmd = mutableListOf(
            File(binDir, binaryName).absolutePath,
            "-L", shareDir.absolutePath,
            "-machine", "virt",
            "-cpu", "max",
            "-smp", vm.cpuCores.toString(),
            "-m", "${vm.ramMb}M",
            "-drive", "file=$diskPath,format=qcow2,if=virtio",
            "-device", "virtio-gpu-pci",
            "-device", "virtio-keyboard-pci",
            "-device", "virtio-mouse-pci",
            "-device", "virtio-net-pci,netdev=net0",
            "-netdev", "user,id=net0",
            "-vnc", ":0"
        )

        vm.isoPath?.let { iso ->
            cmd.addAll(listOf("-cdrom", iso, "-boot", "d"))
        }

        return cmd
    }

    private fun getQemuBinaryName(osType: OsType): String {
        return when (osType) {
            OsType.WINDOWS -> "qemu-system-x86_64"
            OsType.KALI_LINUX -> "qemu-system-aarch64"
            OsType.UBUNTU -> "qemu-system-aarch64"
        }
    }

    private var vmProcesses = mutableMapOf<String, Process>()

    fun startVm(vm: VirtualMachine): Process? {
        val command = buildQemuCommand(vm)
        return try {
            val env = arrayOf(
                "LD_LIBRARY_PATH=${libDir.absolutePath}",
                "QEMU_AUDIO_DRV=none"
            )
            val process = ProcessBuilder(command)
                .directory(getVmDir(vm.id))
                .redirectErrorStream(true)
                .also { pb ->
                    pb.environment()["LD_LIBRARY_PATH"] = libDir.absolutePath
                    pb.environment()["QEMU_AUDIO_DRV"] = "none"
                }
                .start()
            vmProcesses[vm.id] = process
            process
        } catch (e: Exception) {
            null
        }
    }

    fun stopVm(vmId: String) {
        vmProcesses[vmId]?.let { process ->
            process.destroy()
            vmProcesses.remove(vmId)
        }
    }
}
