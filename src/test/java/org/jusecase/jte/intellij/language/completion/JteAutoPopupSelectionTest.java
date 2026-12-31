package org.jusecase.jte.intellij.language.completion;

import com.intellij.codeInsight.lookup.LookupElement;
import com.intellij.codeInsight.lookup.impl.LookupImpl;
import com.intellij.codeInsight.template.impl.LiveTemplateCompletionContributor;
import com.intellij.lang.html.HTMLLanguage;
import com.intellij.openapi.application.ReadAction;
import com.intellij.psi.PsiElement;
import com.intellij.testFramework.LightProjectDescriptor;
import com.intellij.testFramework.fixtures.CompletionAutoPopupTester;
import com.intellij.testFramework.fixtures.LightJavaCodeInsightFixtureTestCase;
import com.intellij.util.ThrowableRunnable;
import org.jetbrains.annotations.NotNull;

public class JteAutoPopupSelectionTest extends LightJavaCodeInsightFixtureTestCase {
    private CompletionAutoPopupTester tester;

    @Override
    protected @NotNull LightProjectDescriptor getProjectDescriptor() {
        return JAVA_21;
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        tester = new CompletionAutoPopupTester(myFixture);
        LiveTemplateCompletionContributor.setShowTemplatesInTests(true, getTestRootDisposable());
    }

    @Override
    protected boolean runInDispatchThread() {
        return false;
    }

    @Override
    protected void runTestRunnable(@NotNull ThrowableRunnable<Throwable> testRunnable) throws Throwable {
        tester.runWithAutoPopupEnabled(testRunnable);
    }

    public void testFirstKeywordIsSelected() {
        assertFirstItemSelected("<caret>");
    }

    public void testFirstKeywordIsSelectedBeforeHtml() {
        assertFirstItemSelected("@param String name\n\n<caret>\n<ul>\n</ul>");
    }

    public void testFirstKeywordIsSelectedWhenIndented() {
        assertFirstItemSelected("<div>\n    <caret>\n</div>");
    }

    public void testFirstKeywordIsSelectedAfterText() {
        assertFirstItemSelected("<p>Hello <caret></p>");
    }

    public void testDeselectionStaysForHtmlText() {
        assertFalse(isDeselectionDisabled("<div>\n    di<caret>\n</div>"));
        assertFalse(isDeselectionDisabled("<p>Hello!<caret></p>"));
        assertFalse(isDeselectionDisabled("<p>mail@<caret></p>"));
    }

    private boolean isDeselectionDisabled(String text) {
        myFixture.configureByText("test.jte", text);
        return ReadAction.compute(() -> {
            PsiElement element = myFixture.getFile().getViewProvider().findElementAt(myFixture.getCaretOffset() - 1, HTMLLanguage.INSTANCE);
            assertNotNull(element);
            return new JteHtmlInTextCompletionPopupExtension().isDeselectingFirstItemDisabled(element);
        });
    }

    private void assertFirstItemSelected(String text) {
        LookupImpl lookup = type(text, "@");

        assertNotNull(lookup);
        LookupElement firstItem = lookup.getItems().get(0);
        assertEquals(firstItem, lookup.getCurrentItem());
    }

    private LookupImpl type(String text, String typed) {
        myFixture.configureByText("test.jte", text);
        tester.typeWithPauses(typed);
        return (LookupImpl) tester.getLookup();
    }
}
