package com.cinewall.app.config

import android.content.Context
import android.util.Log
import com.sksamuel.hoplite.ConfigLoaderBuilder
import com.sksamuel.hoplite.PropertySource
import com.sksamuel.hoplite.addResourceSource

/** 从 assets/application-default.yml 读取 CineWall 配置。
 *
 * 配置文件位于项目根目录 application-default.yml（可参考 application.example.yml），
 * 构建时由 Gradle 复制到 src/main/assets/application-default.yml。该文件不提交到代码仓库。
 *
 * Hoplite 原生支持 YAML，会根据扩展名 .yml 自动选择 YAML 解析器。
 * 若文件不存在或解析失败，返回空配置，刮削功能不可用但应用正常运行。
 */
object ConfigLoader {
    val CONF: CineWallConfig by lazy {
        ConfigLoaderBuilder.default()
            .addResourceSource("/application.yml", optional = true)
            .addResourceSource("/application-default.yml")
            .build()
            .loadConfigOrThrow<CineWallConfig>()
    }

//    private const val TAG = "CineWallConfig"
//
//    @Volatile
//    private var cachedConfig: CineWallConfig? = null

//    fun load(context: Context): CineWallConfig {
//        cachedConfig?.let { return it }
//
//        val config = try {
//            val assetStream = context.assets.open("application-default.yml")
//            ConfigLoaderBuilder.default()
//                .addPropertySource(PropertySource.stream(assetStream, "yml"))
//                .build()
//                .loadConfigOrThrow<CineWallConfig>()
//        } catch (e: Exception) {
//            Log.w(TAG, "Failed to load application-default.yml, scraping disabled: ${e.message}")
//            CineWallConfig()
//        }
//
//        cachedConfig = config
//        return config
//    }
//
//    fun clearCache() {
//        cachedConfig = null
//    }
}
