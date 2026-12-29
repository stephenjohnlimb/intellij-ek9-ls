package org.ek9lang.intellij.template

import com.intellij.codeInsight.template.TemplateActionContext
import com.intellij.codeInsight.template.TemplateContextType

/**
 * Offers the EK9 live templates in `*.ek9` files only. It goes by file name because the plugin has no EK9 file type,
 * the colouring comes from the TextMate bundle.
 */
class Ek9TemplateContextType : TemplateContextType("EK9") {

  override fun isInContext(templateActionContext: TemplateActionContext): Boolean =
    templateActionContext.file.originalFile.name.endsWith(".ek9")
}
