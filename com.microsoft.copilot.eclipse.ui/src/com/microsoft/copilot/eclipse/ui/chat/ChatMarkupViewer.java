// Copyright (c) Microsoft Corporation.
// Licensed under the MIT license.

package com.microsoft.copilot.eclipse.ui.chat;

import org.eclipse.jface.text.Document;
import org.eclipse.jface.text.hyperlink.IHyperlinkDetector;
import org.eclipse.jface.text.hyperlink.MultipleHyperlinkPresenter;
import org.eclipse.jface.text.source.AnnotationModel;
import org.eclipse.jface.text.source.SourceViewer;
import org.eclipse.swt.SWT;
import org.eclipse.swt.graphics.RGB;
import org.eclipse.swt.custom.StyledText;
import org.eclipse.swt.widgets.Composite;

import com.microsoft.copilot.eclipse.core.CopilotCore;
import com.microsoft.copilot.eclipse.ui.CopilotUi;

/**
 * Simple text viewer replacement for ChatMarkupViewer that doesn't depend on Mylyn Wikitext.
 */
class ChatMarkupViewer extends SourceViewer {

  public ChatMarkupViewer(Composite parent, int styles) {
    super(parent, null, styles);
    setDocument(new Document(), new AnnotationModel());
    getTextWidget().setEditable(false);
    
    // No hyperlink detector for now since we removed Mylyn
    this.setHyperlinkDetectors(new IHyperlinkDetector[0], SWT.NONE);

    MultipleHyperlinkPresenter hyperlinkPresenter = new MultipleHyperlinkPresenter((RGB) null);
    this.setHyperlinkPresenter(hyperlinkPresenter);

    // Register for chat font updates via centralized service
    var chatServiceManager = CopilotUi.getPlugin().getChatServiceManager();
    if (chatServiceManager != null) {
      chatServiceManager.getChatFontService().registerControl(getTextWidget());
    }
  }

  public void setMarkup(String source) {
    try {
      if (getDocument() != null) {
        getDocument().set(source);
      }
    } catch (Throwable t) {
      CopilotCore.LOGGER.error("Failed to set markup", t);
    }
  }
}
