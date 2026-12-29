package com.example.ar

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import com.google.ar.core.ArCoreApk

/**
 * 运行时 AR 引擎可用状态，支持 Android ARCore 与鸿蒙 / 华为 AR Engine 端侧环境识别
 */
enum class ArEngineBackend(val label: String) {
    ARCORE("Google ARCore"),
    HUAWEI_AR_ENGINE_AVAILABLE("华为 AR Engine（待原生适配）"),
    CAMERA_SPATIAL_FALLBACK("兼容透视预览（无 ARCore）")
}

data class ArCompatibilityReport(
    val backend: ArEngineBackend,
    val isArCoreSupported: Boolean,
    val isArCoreInstalled: Boolean,
    val isHarmonyOsOrHuawei: Boolean,
    val isHuaweiArEngineInstalled: Boolean,
    val arCoreStatusText: String,
    val harmonyOsHint: String?
) {
    val canUseRealArCore: Boolean
        get() = isArCoreSupported && backend == ArEngineBackend.ARCORE
}

object ArCompatibilityHelper {
    private const val ARCORE_PACKAGE = "com.google.ar.core"
    private const val PLAY_STORE_PACKAGE = "com.android.vending"
    private const val GMS_PACKAGE = "com.google.android.gms"
    private const val HUAWEI_AR_ENGINE_PACKAGE = "com.huawei.arengine.service"

    fun inspect(context: Context): ArCompatibilityReport {
        val isHuaweiBrand = isHuaweiOrHonorDevice()
        val isHarmony = isHarmonyOs()
        val isHuaweiOrHarmony = isHuaweiBrand || isHarmony
        val huaweiArInstalled = isPackageInstalledAndEnabled(context, HUAWEI_AR_ENGINE_PACKAGE)
        val arCorePkgInstalled = isPackageInstalledAndEnabled(context, ARCORE_PACKAGE)
        val playStoreEnabled = isPackageInstalledAndEnabled(context, PLAY_STORE_PACKAGE)
        val gmsEnabled = isPackageInstalledAndEnabled(context, GMS_PACKAGE)
        val hasPlayInstallEnv = playStoreEnabled && gmsEnabled && !isHuaweiOrHarmony

        // 先通过 PackageManager 判断是否存在 ARCore 或完整可用的 Google Play 环境：
        // 在无 GMS/Play 商店的环境（如鸿蒙设备、AOSP 或模拟器）中避免调用 ArCoreApk.checkAvailability()
        // 触发 "ARCore-InstallService: Play Store install service could not be bound" 报错日志。
        val (supported, installed, statusText) = if (!arCorePkgInstalled && !hasPlayInstallEnv) {
            Triple(false, false, "当前设备未检测到可用的 Google ARCore 服务")
        } else if (!arCorePkgInstalled && isEmulator()) {
            Triple(false, false, "模拟器环境未安装 Google ARCore，已切换兼容预览")
        } else {
            val availability = runCatching {
                ArCoreApk.getInstance().checkAvailability(context.applicationContext)
            }.getOrNull()

            when (availability) {
                ArCoreApk.Availability.SUPPORTED_INSTALLED ->
                    Triple(true, true, "ARCore 已安装且就绪")
                ArCoreApk.Availability.SUPPORTED_APK_TOO_OLD ->
                    Triple(true, false, "ARCore 版本过旧，需更新 Google Play Services for AR")
                ArCoreApk.Availability.SUPPORTED_NOT_INSTALLED ->
                    Triple(true, false, "设备支持 ARCore，但尚未安装服务")
                ArCoreApk.Availability.UNSUPPORTED_DEVICE_NOT_CAPABLE ->
                    Triple(false, arCorePkgInstalled, "当前设备不支持 Google ARCore")
                ArCoreApk.Availability.UNKNOWN_CHECKING,
                ArCoreApk.Availability.UNKNOWN_TIMED_OUT,
                ArCoreApk.Availability.UNKNOWN_ERROR,
                null ->
                    Triple(false, arCorePkgInstalled, "无法检测到可用的 Google ARCore 服务")
            }
        }

        val backend = when {
            supported -> ArEngineBackend.ARCORE
            isHuaweiOrHarmony && huaweiArInstalled -> ArEngineBackend.HUAWEI_AR_ENGINE_AVAILABLE
            else -> ArEngineBackend.CAMERA_SPATIAL_FALLBACK
        }

        val harmonyHint = if (isHuaweiOrHarmony) {
            when {
                huaweiArInstalled -> "检测到华为/鸿蒙环境且已安装 HMS AR Engine，当前 APK 可先使用「兼容空间预览」；正式上架鸿蒙/华为商店时可接入华为 AR Engine 原生适配器。"
                isHarmony -> "检测到 HarmonyOS 兼容环境且缺少 Google GMS/ARCore，已自动启用「兼容空间预览（相机透视 + 可拖动 1:1 比例模型）」。"
                else -> "检测到华为设备环境且未检测到 ARCore，已自动启用「兼容空间预览」模式。"
            }
        } else null

        return ArCompatibilityReport(
            backend = backend,
            isArCoreSupported = supported,
            isArCoreInstalled = installed,
            isHarmonyOsOrHuawei = isHuaweiOrHarmony,
            isHuaweiArEngineInstalled = huaweiArInstalled,
            arCoreStatusText = statusText,
            harmonyOsHint = harmonyHint
        )
    }

    private fun isPackageInstalledAndEnabled(context: Context, packageName: String): Boolean {
        return runCatching {
            val info = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    packageName,
                    PackageManager.PackageInfoFlags.of(0)
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(packageName, 0)
            }
            info.applicationInfo?.enabled == true
        }.getOrDefault(false)
    }

    private fun isEmulator(): Boolean {
        return (Build.BRAND.startsWith("generic") && Build.DEVICE.startsWith("generic")) ||
            Build.FINGERPRINT.startsWith("generic") ||
            Build.FINGERPRINT.startsWith("unknown") ||
            Build.HARDWARE.contains("goldfish") ||
            Build.HARDWARE.contains("ranchu") ||
            Build.MODEL.contains("google_sdk") ||
            Build.MODEL.contains("Emulator") ||
            Build.MODEL.contains("Android SDK built for x86") ||
            Build.PRODUCT.contains("sdk_google") ||
            Build.PRODUCT.contains("sdk_gphone") ||
            Build.PRODUCT.contains("emulator")
    }

    private fun isHuaweiOrHonorDevice(): Boolean {
        val manufacturer = Build.MANUFACTURER.lowercase()
        val brand = Build.BRAND.lowercase()
        return manufacturer.contains("huawei") ||
            manufacturer.contains("honor") ||
            brand.contains("huawei") ||
            brand.contains("honor")
    }

    private fun isHarmonyOs(): Boolean {
        return runCatching {
            val clazz = Class.forName("com.huawei.system.BuildEx")
            val method = clazz.getMethod("getOsBrand")
            val brand = method.invoke(null)?.toString()
            brand.equals("harmony", ignoreCase = true)
        }.getOrDefault(false) || readSystemProperty("hw_sc.build.platform.version").isNotBlank()
    }

    private fun readSystemProperty(key: String): String {
        return runCatching {
            val clazz = Class.forName("android.os.SystemProperties")
            val get = clazz.getMethod("get", String::class.java, String::class.java)
            (get.invoke(null, key, "") as? String).orEmpty()
        }.getOrDefault("")
    }
}
