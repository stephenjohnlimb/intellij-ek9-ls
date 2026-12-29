package org.ek9lang.intellij.textmate

import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.testFramework.PlatformTestUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.jetbrains.plugins.textmate.TextMateFileType
import org.jetbrains.plugins.textmate.TextMateService

/** The bundle that ships with the plugin colours `*.ek9` files. */
class Ek9ColouringTest : BasePlatformTestCase() {

  override fun setUp() {
    super.setUp()
    val service = TextMateService.getInstance()
    service.reloadEnabledBundles()
    // Newer IDEs load bundles in the background.
    PlatformTestUtil.waitWithEventsDispatching(
      "The EK9 bundle did not load", { service.getLanguageDescriptorByFileName("sample.ek9") != null }, 20
    )
  }

  fun testEk9FilesAreTextMateFiles() {
    assertNotNull(TextMateService.getInstance().getLanguageDescriptorByFileName("sample.ek9"))
    assertEquals(TextMateFileType.INSTANCE, myFixture.configureByText("sample.ek9", "#!ek9").virtualFile.fileType)
  }

  fun testKeywordsCommentsAndStringsAreColoured() {
    myFixture.configureByText("sample.ek9", "#!ek9\ndefines module sample\n\n  //note\n  require \"text\"\n")
    val text = myFixture.editor.document.text
    for ((word, scope) in listOf("defines" to "keyword", "note" to "comment", "require" to "keyword", "text\"" to "string")) {
      val token = (myFixture.editor as EditorEx).highlighter.createIterator(text.indexOf(word)).tokenType.toString()
      assertTrue("'$word' is '$token'", token.contains(scope))
    }
  }
}
