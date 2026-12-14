package eu.europa.ted.eforms.sdk.analysis;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import eu.europa.ted.eforms.sdk.SdkConstants;
import eu.europa.ted.eforms.sdk.SdkConstants.SdkResource;

/**
 * Detects cycles in the SDK's node hierarchy — a node reachable from itself by following
 * {@code parentId}. The EFX translator walks node ancestry without a cycle guard, so a cyclic SDK
 * would make it loop forever; the analyzer uses this to avoid even starting the EFX validator on such
 * an SDK (the cycles themselves are reported by the node-hierarchy rules).
 */
final class NodeCycleDetector {
  private static final Logger logger = LoggerFactory.getLogger(NodeCycleDetector.class);

  private NodeCycleDetector() {}

  /**
   * Whether any node in {@code fields.json} (SDK 1, and SDK 2 — that file stays in the SDK 1 shape)
   * or in {@code fields/fwd/nodes.json} (SDK 2 only; absent for SDK 1, which reads as empty — see
   * {@link #readParents}) lies on a {@code parentId} cycle (TEDEFO-5441). The two node id spaces are
   * walked separately, not merged: a node id in one file is not guaranteed to mean the same node in
   * the other. Returns {@code false} (treated as acyclic) when a file cannot be read — that failure
   * is reported by the loader.
   */
  static boolean hasNodeCycle(final Path sdkFolder) {
    return hasCycle(readParents(sdkFolder, SdkResource.FIELDS_JSON,
        SdkConstants.FIELDS_JSON_XML_STRUCTURE_KEY))
        || hasCycle(readParents(sdkFolder, SdkResource.FIELDS_FWD_NODES_JSON,
            SdkConstants.NODES_JSON_NODES_KEY));
  }

  private static boolean hasCycle(final Map<String, String> parentById) {
    for (final String start : parentById.keySet()) {
      final Set<String> seen = new HashSet<>();
      String current = start;
      while (current != null && seen.add(current)) {
        current = parentById.get(current);
      }
      if (current != null) {
        // The walk re-encountered a node already on the path: a cycle.
        logger.debug("Node hierarchy cycle reached from node [{}]", start);
        return true;
      }
    }
    return false;
  }

  /**
   * Maps each node id to its {@code parentId} (or {@code null} for the root / a missing parent), by
   * reading {@code jsonKey}'s array from {@code resource} (relative to {@code sdkFolder}). Returns an
   * empty map, not an error, when the file is absent — e.g. {@code fields/fwd/nodes.json} on an SDK 1.
   */
  private static Map<String, String> readParents(final Path sdkFolder, final SdkResource resource,
      final String jsonKey) {
    final Path jsonFile = Path.of(sdkFolder.toString(), resource.getPath().toString());
    final Map<String, String> parentById = new HashMap<>();

    // A missing file is not an error here: fields/fwd/nodes.json does not exist on an SDK 1 (see
    // SdkLoader#loadJsonFileOrEmpty, which tolerates it the same way).
    if (!Files.isRegularFile(jsonFile)) {
      return parentById;
    }

    try {
      // Read as SdkLoader reads the same file, with the defaults of Jackson 2.
      final JsonNode root =
          JsonMapper.builderWithJackson2Defaults().build().readTree(jsonFile.toFile());
      root.path(jsonKey).forEach(node -> {
        final String id = node.path("id").asString(null);
        if (id != null && !id.isBlank()) {
          parentById.put(id, node.path("parentId").asString(null));
        }
      });
    } catch (final JacksonException e) {
      // Logged, not rethrown: a failure here is tolerated as "no parents found" (the file is
      // reported as unreadable by the loader elsewhere), but the exception itself is still
      // passed to the logger (not just its message) so the stack trace isn't lost.
      logger.debug("Could not read node hierarchy from [{}]", jsonFile, e);
    }
    return parentById;
  }
}
