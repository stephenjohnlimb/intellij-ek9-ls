package org.ek9lang.intellij.textmate

import com.intellij.ide.plugins.PluginManagerCore
import com.intellij.openapi.extensions.PluginId
import org.jetbrains.plugins.textmate.api.TextMateBundleProvider
import org.jetbrains.plugins.textmate.api.TextMateBundleProvider.PluginBundle

/**
 * Registers the EK9 TextMate bundle that ships in the plugin's own folder, so `*.ek9` files are coloured without
 * adding a bundle by hand. TextMate needs it as files on disk, see `PrepareSandboxTask` in `build.gradle.kts`.
 */
class Ek9TextMateBundleProvider : TextMateBundleProvider {

  override fun getBundles(): List<PluginBundle> {
    val plugin = PluginManagerCore.getPlugin(PluginId.getId("org.ek9lang.intellij.ek9")) ?: return emptyList()
    return listOf(PluginBundle("ek9", plugin.pluginPath.resolve("textmate/ek9")))
  }
}
