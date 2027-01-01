package app.rickandmorty.gradle.util

import org.gradle.api.DomainObjectCollection
import org.gradle.api.Task
import org.gradle.api.plugins.ExtensionAware
import org.gradle.api.reflect.TypeOf
import org.gradle.api.tasks.TaskCollection

internal inline fun <reified T : Any> ExtensionAware.configure(
  noinline configuration: T.() -> Unit,
): Unit = extensions.configure(object : TypeOf<T>() {}, configuration)

internal inline fun <reified S : Any> DomainObjectCollection<in S>.withType():
  DomainObjectCollection<S> = withType(S::class.java)

internal inline fun <reified S : Task> TaskCollection<in S>.withType(): TaskCollection<S> =
  withType(S::class.java)
