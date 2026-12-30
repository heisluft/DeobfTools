package de.heisluft.deobf.tooling.debug;

import java.util.Collection;
import java.util.Iterator;
import java.util.Map;

/**
 * A utility class for serializing Java collections as JSON
 */
public class JSONFormatter {
  /**
   * Outputs the given map in JSON format. The implementation only includes string keys, as other
   * types are not valid JSON keys. It also operates recursively on sub maps and contained
   * collections. Note that non-JSON values are stringified by calling toString on them, leaving the
   * potential of syntax errors, as the resulting string may not represent a valid JSON identifier
   *
   * @param map
   *     the map to serialize
   * @param indent
   *     how much the output strings lines should be indented
   *
   * @return the resulting JSON String
   *
   * @see JSONFormatter#toJSONString(Collection, int)
   */
  public static String toJSONString(Map<?, ?> map, int indent) {
    StringBuilder builder = new StringBuilder();
    builder.append("{\n");
    for(Iterator<? extends Map.Entry<?, ?>> iterator = map.entrySet().iterator(); iterator.hasNext(); ) {
      Map.Entry<?, ?> entry = iterator.next();
      if(!(entry.getKey() instanceof String)) continue;
      Object value = entry.getValue();
      builder.repeat("  ", Math.max(0, indent)).append("  \"").append(entry.getKey()).append("\": ");
      switch(value) {
        case Map<?, ?> map1 -> builder.append(toJSONString(map1, indent + 1));
        case Collection<?> collection -> builder.append(toJSONString(collection, indent + 1));
        case String s -> builder.append('"').append(value).append('"');
        case null, default -> builder.append(value); // This assumes all entries within the map are actually valid json values
      }
      if(iterator.hasNext()) builder.append(',');
      builder.append('\n');
    }
    return builder.repeat("  ", Math.max(0, indent)).append('}').toString();
  }

  /**
   * Outputs the given collection in JSON Format, also operating recursively on contained
   * collections and maps. Note that non-JSON values are stringified by calling toString on them,
   * leaving the potential of syntax errors, as the resulting string may not represent a valid JSON
   * identifier
   *
   * @param collection
   *     the collection to serialize
   * @param indent
   *     hom much to indent contained json objects by
   *
   * @return the resulting JSON String
   *
   * @see #toJSONString(Map, int)
   */
  public static String toJSONString(Collection<?> collection, int indent) {
    StringBuilder builder = new StringBuilder("[");
    for(Iterator<?> iterator = collection.iterator(); iterator.hasNext(); ) {
      Object o = iterator.next();
      switch(o) {
        case String s -> builder.append('"').append(o).append('"');
        case Collection<?> collection1 -> builder.append(toJSONString(collection1, indent));
        case Map<?, ?> map -> builder.append(toJSONString(map, indent));
        case null, default -> builder.append(o);
      }
      if(iterator.hasNext()) builder.append(", ");
    }
    return builder.append("]").toString();
  }
}
