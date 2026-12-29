package com.cgl.ifind.data

import org.junit.Assert.assertEquals
import org.junit.Test

class PersonalBuiltinIconsTest {
  private val expected = mapOf(
    "douban" to "douban.png",
    "twitter" to "twitter.png",
    "google" to "google.png"
  )

  @Test
  fun newDefaultsUseTheThreeBuiltinIcons() {
    val targets = DefaultTargets.create().associateBy { it.id }
    expected.forEach { (id, value) ->
      val target = targets.getValue(id)
      assertEquals(IconModes.BUILTIN, target.iconMode)
      assertEquals(value, target.iconValue)
    }
  }

  @Test
  fun migrationUpdatesOnlyThreeIconFieldsAndPreservesSavedData() {
    val originals = DefaultTargets.create().filter { it.id in expected }
      .mapIndexed { index, target ->
        target.copy(
          name = "Custom ${target.name}",
          primaryTemplate = "https://example.invalid/search?q={keyword}",
          fallbackTemplate = "https://example.invalid/fallback?q={keyword}",
          iconMode = if (index == 0) IconModes.GALLERY else IconModes.INSTALLED_APP,
          iconValue = "/data/user/0/ifind/icons/old.png",
          hidden = index % 2 == 0,
          sortOrder = 17 - index
        )
      }
    val other = DefaultTargets.create().first().copy(
      id = "custom-user-target",
      iconMode = IconModes.GALLERY,
      iconValue = "content://example/custom.png"
    )
    val input = listOf(originals[2], other, originals[0], originals[1])
    val migrated = PersonalBuiltinIcons.migrate(input)
    assertEquals(
      input.map { target ->
        expected[target.id]?.let { target.copy(iconMode = IconModes.BUILTIN, iconValue = it) }
          ?: target
      },
      migrated
    )
    assertEquals(migrated, PersonalBuiltinIcons.migrate(migrated))
    assertEquals(listOf(other), PersonalBuiltinIcons.migrate(listOf(other)))
  }
}
