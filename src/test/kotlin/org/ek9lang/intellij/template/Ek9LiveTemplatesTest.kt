package org.ek9lang.intellij.template

import com.intellij.codeInsight.template.TemplateActionContext
import com.intellij.codeInsight.template.impl.TemplateManagerImpl
import com.intellij.codeInsight.template.impl.TemplateSettings
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import org.jetbrains.plugins.textmate.TextMateService

/** Types abbreviations into a real editor and expands them with Tab. */
class Ek9LiveTemplatesTest : BasePlatformTestCase() {

  override fun setUp() {
    super.setUp()
    TemplateManagerImpl.setTemplateTesting(testRootDisposable)
    TextMateService.getInstance().reloadEnabledBundles()
  }

  private fun expand(abbreviation: String, before: String = "", fileName: String = "sample.ek9"): String {
    myFixture.configureByText(fileName, "$before$abbreviation<caret>")
    myFixture.type('\t')
    return myFixture.editor.document.text
  }

  fun testExpandsWithDefaults() {
    assertEquals(
      """
      #!ek9
      defines module introduction

        defines program

          HelloWorld()
            stdout <- Stdout()
            stdout.println("Hello, World")
      """.trimIndent(), expand("_hello")
    )
  }

  fun testKeepsTheIndentOfTheCurrentLine() {
    assertEquals("      if condition\n        \n      else\n        ", expand("_ifelse", "      "))
  }

  fun testKeepsQuotesInDefaults() {
    assertEquals("Stdout().println(\"message\")", expand("_println"))
  }

  fun testRepeatsAFieldWhereItIsUsedAgain() {
    expand("_ifga")
    myFixture.type("word")
    assertEquals("if word :=  then word?\n  \n", myFixture.editor.document.text)
  }

  fun testOffersOperatorChoicesIncludingDollar() {
    expand("_opr")
    val choices = myFixture.lookupElementStrings.orEmpty()
    assertContainsElements(choices, "$", "$$", "length")
    assertTrue(myFixture.editor.document.text.startsWith("operator $ as pure\n  <- rtn as type"))
  }

  fun testOffersTheChoiceThatContainsAPipe() {
    expand("_cats")
    myFixture.type("items\t")
    assertContainsElements(myFixture.lookupElementStrings.orEmpty(), "filter by ", "sort | group by ")
  }

  fun testOnlyAppliesToEk9Files() {
    assertTrue(expand("_if", fileName = "notes.txt").startsWith("_if"))
    val template = TemplateSettings.getInstance().getTemplate("_if", "EK9")!!
    assertFalse(TemplateManagerImpl.isApplicable(template, TemplateActionContext.expanding(myFixture.file, myFixture.editor)))
  }
}
