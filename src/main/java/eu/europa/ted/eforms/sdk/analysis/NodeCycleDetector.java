package eu.europa.ted.eforms.sdk.analysis;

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
   * Whether any node in {@code fields.json} lies on a {@code parentId} cycle. Returns {@code false}
   * (treated as acyclic) when the file cannot be read — that failure is reported by the loader.
   */
  static boolean hasNodeCycle(final Path sdkFolder) {
    final Map<String, String> parentById = readParents(sdkFolder);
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

  /** Maps each node id to its {@code parentId} (or {@code null} for the root / a missing parent). */
  private static Map<String, String> readParents(final Path sdkFolder) {
    final Path fieldsJson =
        Path.of(sdkFolder.toString(), SdkResource.FIELDS_JSON.getPath().toString());
    final Map<String, String> parentById = new HashMap<>();
    try {
      // Read as SdkLoader reads the same file, with the defaults of Jackson 2.
      final JsonNode root =
          JsonMapper.builderWithJackson2Defaults().build().readTree(fieldsJson.toFile());
      root.path(SdkConstants.FIELDS_JSON_XML_STRUCTURE_KEY).forEach(node -> {
        final String id = node.path("id").asString(null);
        if (id != null && !id.isBlank()) {
          parentById.put(id, node.path("parentId").asString(null));
        }
      });
    } catch (final JacksonException e) {
      logger.debug("Could not read node hierarchy from [{}]: {}", fieldsJson, e.getMessage());
    }
    return parentById;
  }
}
