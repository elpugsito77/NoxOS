package com.noxos.vm.engine

import android.content.Context
import com.noxos.vm.data.model.VirtualMachine
import java.io.File

class QemuEngine(private val context: Context) {

    private val baseDir: File
        get() = File(context.filesDir, "noxos").also { it.mkdirs() }

    private val vmsDir: File
        get() = File(baseDir, "vms").also { it.mkdirs() }

    private val isosDir: File
        get() = File(baseDir, "isos").also { it.mkdirs() }

    fun getVmDir(vmId: String): File = File(vmsDir, vmId).also { it.mkdirs() }

    fun isoDirectory(): File = isosDir

    fun createDiskImage(vmId: String, sizeGb: Int): File {
        val diskFile = File(getVmDir(vmId), "disk.qcow2")
        // QEMU qemu-img create will be called here via native process
        // For now, create placeholder
        if (!diskFile.exists()) {
            diskFile.createNewFile()
        }
        return diskFile
    }

    fun buildQemuCommand(vm: VirtualMachine): List<String> {
        val vmDir = getVmDir(vm.id)
        val diskPath = File(vmDir, "disk.qcow2").absolutePath

        val cmd = mutableListOf(
            getQemuBinaryPath(),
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
            "-display", "vnc=:0",
            "-daemonize"
        )

        vm.isoPath?.let { iso ->
            cmd.addAll(listOf("-cdrom", iso, "-boot", "d"))
        }

        return cmd
    }

    private fun getQemuBinaryPath(): String {
        val nativeLibDir = context.applicationInfo.nativeLibraryDir
        return "$nativeLibDir/libqemu-system-aarch64.so"
    }

    fun startVm(vm: VirtualMachine): Process? {
        val command = buildQemuCommand(vm)
        return try {
            ProcessBuilder(command)
                .directory(getVmDir(vm.id))
                .redirectErrorStream(true)
                .start()
        } catch (e: Exception) {
            null
        }
    }

    fun stopVm(vmId: String) {
        // Send ACPI shutdown signal or kill process
        // Will be implemented with actual QEMU monitor socket
    }
}
