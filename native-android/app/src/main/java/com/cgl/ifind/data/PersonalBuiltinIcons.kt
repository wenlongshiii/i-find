package com.cgl.ifind.data

/** The three personal-edition icons, applied once to existing saved search targets. */
internal object PersonalBuiltinIcons {
  private val iconValues = mapOf(
    "douban" to "douban.png",
    "twitter" to "twitter.png",
    "google" to "google.png"
  )

  fun migrate(targets: List<SearchTarget>): List<SearchTarget> = targets.map { target ->
    val iconValue = iconValues[target.id] ?: return@map target
    target.copy(iconMode = IconModes.BUILTIN, iconValue = iconValue)
  }
}
