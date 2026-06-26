// Copyright (c) Microsoft Corporation.
// Licensed under the MIT license.

package com.microsoft.copilot.eclipse.core.lsp;

import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;

import org.eclipse.core.runtime.Platform;

/**
 * Utility class to manage Node.js installation.
 */
public class NodeJsManager {

  private NodeJsManager() {
    // Prevent instantiation
  }

  private static final String MACOS_DSCL_SHELL_PREFIX = "UserShell: ";

  /**
   * The minimum required major version of Node.js for Copilot Language Server.
   */
  private static final int REQUIRED_MINIMUM_MAJOR_VERSION = 22;

  /**
   * The minimum required minor version of Node.js for Copilot Language Server (when major equals the minimum).
   */
  private static final int REQUIRED_MINIMUM_MINOR_VERSION = 13;

  private static final String NODE_NAME = "node";

  /**
   * Finds Node.js executable installed in following list of locations:
   * <ul>
   * <li>System property <code>org.eclipse.wildwebdeveloper.nodeJSLocation</code></li>
   * <li>OS dependent default installation path</li>
   * </ul>
   *
   * @return The file for Node.js executable or null if it cannot be installed.
   */
  public static File getNodeJsLocation() {
    File nodeJsLocation = getNodeJsFromSystemProperty();
    if (nodeJsLocation != null) {
      return nodeJsLocation;
    }

    nodeJsLocation = getNodeJsFromWhich();
    if (nodeJsLocation != null) {
      return nodeJsLocation;
    }

    return getNodeFromDefaultLocation();

  }

  private static File getNodeJsFromSystemProperty() {
    String nodeJsLocation = System.getProperty("org.eclipse.wildwebdeveloper.nodeJSLocation");
    if (nodeJsLocation != null) {
      File nodejs = new File(nodeJsLocation);
      if (validateNodeVersion(nodejs)) {
        return nodejs;
      }
    }
    return null;
  }

  private static File getNodeJsFromWhich() {
    String[] paths = System.getenv("PATH").split(System.getProperty("path.separator"));
    for (String path : paths) {
      File exe = new File(path, NODE_NAME);
      if (validateNodeVersion(exe)) {
        return exe;
      }
    }

    String[] command = new String[] { "/bin/bash", "-c", "-l", "which " + NODE_NAME };
    if (Platform.getOS().equals(Platform.OS_WIN32)) {
      command = new String[] { "cmd", "/c", "where " + NODE_NAME };
    } else if (Platform.getOS().equals(Platform.OS_MACOSX)) {
      command = new String[] { getDefaultShellMac(), "-c", "-li", "which " + NODE_NAME };
    }
    String res = executeCommand(command);
    File nodeJsLocation = res != null ? new File(res) : null;
    if (validateNodeVersion(nodeJsLocation)) {
      return nodeJsLocation;
    }

    return null;
  }

  private static File getNodeFromDefaultLocation() {
    File nodeJsLocation = getDefaultNodePath();
    if (validateNodeVersion(nodeJsLocation)) {
      return nodeJsLocation;
    }
    return null;
  }

  private static String getDefaultShellMac() {
    String[] command = { "/bin/bash", "-c", "-l", "dscl . -read ~/ UserShell" };
    String res = executeCommand(command);
    if (res == null || !res.startsWith(MACOS_DSCL_SHELL_PREFIX)) {
      return "/bin/zsh"; // Default shell since macOS 10.15
    }
    res = res.substring(MACOS_DSCL_SHELL_PREFIX.length());
    return res;
  }

  private static File getDefaultNodePath() {
    //@formatter:off
    return new File(
        switch (Platform.getOS()) {
          case Platform.OS_MACOSX -> "/usr/local/bin/node";
          case Platform.OS_WIN32 -> "C:\\Program Files\\nodejs\\node.exe";
          default -> "/usr/bin/node";
        }
    );
    //@formatter:on
  }

  private static boolean validateNodeVersion(File nodeJsLocation) {
    if (nodeJsLocation == null || !nodeJsLocation.exists() || !nodeJsLocation.canExecute()) {
      return false;
    }
    String[] nodeVersionCommand = { nodeJsLocation.getAbsolutePath(), "-v" };
    String nodeVersion = executeCommand(nodeVersionCommand);

    if (nodeVersion == null) {
      return false;
    }

    // Parse version string (format is typically "v12.18.3")
    if (nodeVersion.startsWith("v")) {
      nodeVersion = nodeVersion.substring(1); // Remove 'v' prefix
    }

    try {
      String[] versionParts = nodeVersion.split("\\.");
      int majorVersion = Integer.parseInt(versionParts[0]);
      int minorVersion = versionParts.length > 1 ? Integer.parseInt(versionParts[1]) : 0;

      if (majorVersion != REQUIRED_MINIMUM_MAJOR_VERSION) {
        return majorVersion > REQUIRED_MINIMUM_MAJOR_VERSION;
      }
      return minorVersion >= REQUIRED_MINIMUM_MINOR_VERSION;
    } catch (Exception e) {
      return false;
    }
  }

  /**
   * Executes a command and returns the first line of its output.
   *
   * @param command The command and its arguments as a string array.
   * @return The first line of the command output, or null if execution failed
   */
  private static String executeCommand(String[] command) {
    String result = null;
    try (BufferedReader reader = new BufferedReader(
        new InputStreamReader(Runtime.getRuntime().exec(command).getInputStream()))) {
      result = reader.readLine();
    } catch (IOException e) {
      // Ignore
    }
    return result;
  }
}
