// Copyright (c) Microsoft Corporation.
// Licensed under the MIT license.

package com.microsoft.copilot.eclipse.ui.chat;

import org.eclipse.jface.text.hyperlink.IHyperlinkDetector;

/**
 * Simple placeholder class since we removed Mylyn Wikitext dependency.
 */
public class FileAnnotationHyperlinkDetector implements IHyperlinkDetector {

  @Override
  public org.eclipse.jface.text.hyperlink.IHyperlink[] detectHyperlinks(org.eclipse.jface.text.ITextViewer textViewer, org.eclipse.jface.text.IRegion region, boolean canShowMultipleHyperlinks) {
    return null;
  }
}
