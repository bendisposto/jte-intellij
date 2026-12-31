package org.jusecase.jte.intellij.language.completion;

import com.intellij.codeInsight.completion.HtmlInTextCompletionPopupExtension;
import com.intellij.psi.FileViewProvider;
import com.intellij.psi.PsiElement;
import org.jetbrains.annotations.NotNull;
import org.jusecase.jte.intellij.language.JteFileViewProvider;

/**
 * IntelliJ deselects the first auto popup item in HTML text, so that enter does not insert a tag by accident.
 * For jte keywords we want the first item to stay selected.
 */
public class JteHtmlInTextCompletionPopupExtension implements HtmlInTextCompletionPopupExtension {
    @Override
    public boolean isDeselectingFirstItemDisabled(@NotNull PsiElement element) {
        FileViewProvider viewProvider = element.getContainingFile().getViewProvider();
        if (!(viewProvider instanceof JteFileViewProvider)) {
            return false;
        }

        CharSequence text = viewProvider.getContents();
        int offset = element.getTextRange().getStartOffset();
        // For indented keywords the element is the whitespace in front of the keyword
        while (offset < text.length() && Character.isWhitespace(text.charAt(offset))) {
            ++offset;
        }

        return offset < text.length() && text.charAt(offset) == '@';
    }
}
