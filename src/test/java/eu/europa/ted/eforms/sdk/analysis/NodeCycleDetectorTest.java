package eu.europa.ted.eforms.sdk.analysis;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Covers {@link NodeCycleDetector#hasNodeCycle(Path)} for both node id spaces it walks
 * (TEDEFO-5441): {@code fields.json}'s {@code xmlStructure} (SDK 1, and SDK 2 since that file
 * keeps the SDK 1 shape) and {@code fields/fwd/nodes.json} (SDK 2 only).
 */
class NodeCycleDetectorTest {

  private static void writeFieldsJson(final Path sdkFolder, final String xmlStructureJson)
      throws IOException {
    final Path fieldsDir = sdkFolder.resolve("fields");
    Files.createDirectories(fieldsDir);
    Files.writeString(fieldsDir.resolve("fields.json"),
        "{ \"xmlStructure\": " + xmlStructureJson + ", \"fields\": [] }");
  }

  private static void writeFwdNodesJson(final Path sdkFolder, final String nodesJson)
      throws IOException {
    final Path fwdDir = sdkFolder.resolve("fields").resolve("fwd");
    Files.createDirectories(fwdDir);
    Files.writeString(fwdDir.resolve("nodes.json"), "{ \"nodes\": " + nodesJson + " }");
  }

  @Test
  void acyclicFieldsJsonHierarchyIsNotFlagged(@TempDir final Path sdkFolder) throws IOException {
    writeFieldsJson(sdkFolder, "[ { \"id\": \"ND-Root\" }, "
        + "{ \"id\": \"ND-Lot\", \"parentId\": \"ND-Root\" } ]");

    assertFalse(NodeCycleDetector.hasNodeCycle(sdkFolder));
  }

  @Test
  void aDirectCycleInFieldsJsonIsFlagged(@TempDir final Path sdkFolder) throws IOException {
    // ND-A and ND-B point to each other: neither reaches a root.
    writeFieldsJson(sdkFolder,
        "[ { \"id\": \"ND-A\", \"parentId\": \"ND-B\" }, "
            + "{ \"id\": \"ND-B\", \"parentId\": \"ND-A\" } ]");

    assertTrue(NodeCycleDetector.hasNodeCycle(sdkFolder));
  }

  @Test
  void aNodeThatIsItsOwnParentInFieldsJsonIsFlagged(@TempDir final Path sdkFolder)
      throws IOException {
    writeFieldsJson(sdkFolder, "[ { \"id\": \"ND-Root\", \"parentId\": \"ND-Root\" } ]");

    assertTrue(NodeCycleDetector.hasNodeCycle(sdkFolder));
  }

  @Test
  void acyclicFwdNodesJsonHierarchyIsNotFlagged(@TempDir final Path sdkFolder) throws IOException {
    // fields.json must still exist and be acyclic: hasNodeCycle() checks both files.
    writeFieldsJson(sdkFolder, "[ { \"id\": \"ND-Root\" } ]");
    writeFwdNodesJson(sdkFolder, "[ { \"id\": \"ND-Root\" }, "
        + "{ \"id\": \"ND-Lot\", \"parentId\": \"ND-Root\" } ]");

    assertFalse(NodeCycleDetector.hasNodeCycle(sdkFolder));
  }

  @Test
  void aCycleInFwdNodesJsonIsFlaggedEvenWhenFieldsJsonIsAcyclic(@TempDir final Path sdkFolder)
      throws IOException {
    writeFieldsJson(sdkFolder, "[ { \"id\": \"ND-Root\" } ]");
    writeFwdNodesJson(sdkFolder,
        "[ { \"id\": \"ND-A\", \"parentId\": \"ND-B\" }, "
            + "{ \"id\": \"ND-B\", \"parentId\": \"ND-A\" } ]");

    assertTrue(NodeCycleDetector.hasNodeCycle(sdkFolder));
  }

  @Test
  void aMissingFwdNodesJsonIsTreatedAsAcyclicLikeOnAnSdk1Folder(@TempDir final Path sdkFolder)
      throws IOException {
    // No fields/fwd directory at all: the SDK 1 case. Only fields.json is checked, and it's clean.
    writeFieldsJson(sdkFolder, "[ { \"id\": \"ND-Root\" }, "
        + "{ \"id\": \"ND-Lot\", \"parentId\": \"ND-Root\" } ]");

    assertFalse(NodeCycleDetector.hasNodeCycle(sdkFolder));
  }

  @Test
  void aDanglingParentReferenceIsNotACycle(@TempDir final Path sdkFolder) throws IOException {
    // ND-Lot's parent does not exist at all: a different problem (reported by another rule),
    // not a cycle - the walk simply stops instead of looping.
    writeFieldsJson(sdkFolder, "[ { \"id\": \"ND-Lot\", \"parentId\": \"ND-DoesNotExist\" } ]");

    assertFalse(NodeCycleDetector.hasNodeCycle(sdkFolder));
  }
}
