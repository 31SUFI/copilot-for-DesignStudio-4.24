// Copyright (c) Microsoft Corporation.
// Licensed under the MIT license.

package com.microsoft.copilot.eclipse.ui.handlers;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;

import org.eclipse.core.commands.AbstractHandler;
import org.eclipse.core.commands.ExecutionEvent;
import org.eclipse.core.commands.ExecutionException;
import org.eclipse.core.runtime.FileLocator;
import org.eclipse.core.runtime.Path;
import org.eclipse.core.runtime.URIUtil;
import org.eclipse.ui.IWorkbenchPage;
import org.eclipse.ui.PartInitException;
import org.eclipse.ui.ide.IDE;
import org.osgi.framework.Bundle;
import org.osgi.framework.FrameworkUtil;

import com.microsoft.copilot.eclipse.core.CopilotCore;
import com.microsoft.copilot.eclipse.ui.utils.SwtUtils;
import com.microsoft.copilot.eclipse.ui.utils.UiUtils;

/**
 * Handler for opening the change log.
 */
public class ShowWhatIsNewHandler extends AbstractHandler {

  private static final String WHATISNEW_RESOURCES_PATH = "intro/whatsnew";
  private static final String WHATISNEW_FILE_NAME = "WHATISNEW.md";
  private static final String FALLBACK_EDITOR_ID = "org.eclipse.ui.DefaultTextEditor";

  @Override
  public Object execute(ExecutionEvent event) throws ExecutionException {
    try {
      File changelogResources = locateChangelogResources();
      if (changelogResources == null) {
        return null;
      }

      File markdownFile = new File(changelogResources, WHATISNEW_FILE_NAME);
      openMarkdownFileInEditor(markdownFile);
    } catch (Exception e) {
      CopilotCore.LOGGER.error("Failed to process changelog", e);
    }

    return null;
  }

  /**
   * Locates the changelog file in the bundle.
   *
   * @return The changelog file or null if not found.
   * @throws IOException if there's an error locating the file
   * @throws URISyntaxException if there's an error converting URLs
   */
  private File locateChangelogResources() throws IOException, URISyntaxException {
    Bundle bundle = FrameworkUtil.getBundle(this.getClass());
    if (bundle == null) {
      CopilotCore.LOGGER.error(new IllegalStateException("Bundle not found"));
      return null;
    }

    URL fileUrl = FileLocator.find(bundle, new Path(WHATISNEW_RESOURCES_PATH));
    if (fileUrl == null) {
      CopilotCore.LOGGER.error(new IllegalStateException(WHATISNEW_RESOURCES_PATH + " not found"));
      return null;
    }

    return URIUtil.toFile(URIUtil.toURI(FileLocator.toFileURL(fileUrl)));
  }

  /**
   * Opens the Markdown file in the Eclipse editor.
   *
   * @param markdownFile The Markdown file to open.
   */
  private void openMarkdownFileInEditor(File markdownFile) {
    SwtUtils.invokeOnDisplayThread(() -> {
      IWorkbenchPage page = UiUtils.getActivePage();
      if (page == null) {
        CopilotCore.LOGGER.error(new IllegalStateException("Workbench page not found"));
        return;
      }
      try {
        IDE.openEditor(page, markdownFile.toURI(), FALLBACK_EDITOR_ID, true);
      } catch (PartInitException e) {
        CopilotCore.LOGGER.error(e);
      }
    });
  }
}
