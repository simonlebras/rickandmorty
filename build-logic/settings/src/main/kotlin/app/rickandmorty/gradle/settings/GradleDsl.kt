package app.rickandmorty.gradle.settings

import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.reflect.TypeOf

internal inline fun <reified T : Any> ExtensionAware.configure(
  noinline configuration: T.() -> Unit,
): Unit = extensions.configure(object : TypeOf<T>() {}, configuration)
