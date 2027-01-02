package de.heisluft.deobf.tooling;

import de.heisluft.deobf.mappings.ExtraMethodDataKey;
import de.heisluft.deobf.mappings.Mappings;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.tree.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import java.util.zip.ZipFile;

//TODO: Think about a clever way to restore generic signatures on fields and based on that, methods
//TODO: Come up with an idea on how to restore generic signatures of obfuscated classes with the help of the specialized subclass bridge methods
//The Ultimate Goal would be a Remapper which is smart enough to generate the specialized methods from bridge methods
public class Remapper implements Util {
  private static final Map<String, Set<ClassMember>> INHERITABLE_METHODS = new HashMap<>();
  private static final Map<String, Set<ClassMember>> SUBCLASS_ACCESSIBLE_FIELDS = new HashMap<>();

  private final Map<String, ClassNode> classNodes = new HashMap<>();


  private Set<String> findMethodExceptions(ClassNode cls, String mdName, String mdDesc, Mappings mappings, boolean disableRecursion) {
    //Exception found
    if(mappings.hasMethodMapping(cls.name, mdName, mdDesc)) return mappings.getExtraData(cls.name, mdName, mdDesc, ExtraMethodDataKey.EXCEPTIONS);
    //Try inheritance
    return disableRecursion ? null : findMethodExceptionsRec(cls, mdName, mdDesc, mappings);
  }

  private Set<String> findMethodExceptionsRec(ClassNode cls, String mdName, String mdDesc, Mappings mappings) {
    if(INHERITABLE_METHODS.getOrDefault(cls.name, new HashSet<>(0)).contains(new ClassMember(mdName, mdDesc)) && mappings.hasMethodMapping(cls.name, mdName, mdDesc)) return mappings.getExtraData(cls.name, mdName, mdDesc, ExtraMethodDataKey.EXCEPTIONS);
    Set<String> result;
    if(classNodes.containsKey(cls.superName) && mappings.hasClassMapping(cls.superName) && (result = findMethodExceptionsRec(classNodes.get(cls.superName), mdName, mdDesc, mappings)) != null) return result;
    for(String iface : cls.interfaces) if(classNodes.containsKey(iface) && mappings.hasClassMapping(iface) && (result = findMethodExceptionsRec(classNodes.get(iface), mdName, mdDesc, mappings)) != null) return result;
    return null;
  }

  private String remapMethodName(ClassNode cls, String mdName, String mdDesc, Mappings mappings) {
    if(mdName.equals("<init>") || mdName.equals("<clinit>")) return mdName;
    if(mappings.hasMethodMapping(cls.name, mdName, mdDesc)) return mappings.getMethodName(cls.name, mdName, mdDesc);
    return findMethodMappingRec(cls, mdName, mdDesc, mappings);
  }

  private String findMethodMappingRec(ClassNode cls, String mdName, String mdDesc, Mappings mappings) {
    if(INHERITABLE_METHODS.getOrDefault(cls.name, new HashSet<>(0)).contains(new ClassMember(mdName, mdDesc)) && mappings.hasMethodMapping(cls.name, mdName, mdDesc)) return mappings.getMethodName(cls.name, mdName, mdDesc);
    String result;
    if(classNodes.containsKey(cls.superName) && !(result = findMethodMappingRec(classNodes.get(cls.superName), mdName, mdDesc, mappings)).equals(mdName)) return result;
    for(String iface : cls.interfaces) if(classNodes.containsKey(iface) && !(result = findMethodMappingRec(classNodes.get(iface), mdName, mdDesc, mappings)).equals(mdName)) return result;
    return mdName;
  }

  private String remapFieldName(ClassNode cls, String fName, String fDesc, Mappings mappings) {
    if(mappings.hasFieldMapping(cls.name, fName, fDesc)) return mappings.getFieldName(cls.name, fName, fDesc);
    return findFieldMappingRec(cls, fName, fDesc, mappings);
  }

  private String findFieldMappingRec(ClassNode cls, String fName, String fDesc, Mappings mappings) {
    if(SUBCLASS_ACCESSIBLE_FIELDS.getOrDefault(cls.name, new HashSet<>(0)).contains(new ClassMember(fName, fDesc)) && mappings.hasFieldMapping(cls.name, fName, fDesc)) return mappings.getFieldName(cls.name, fName, fDesc);
    if(classNodes.containsKey(cls.superName)) return findFieldMappingRec(classNodes.get(cls.superName), fName, fDesc, mappings);
    return fName;
  }

  private static boolean isSynthetic(int access) {
    return (access & Opcodes.ACC_SYNTHETIC) == Opcodes.ACC_SYNTHETIC;
  }

  public void remapJar(Path inputPath, Mappings mappings, Path outputPath, List<Predicate<String>> ignoreRules,
      boolean stripBridgeAccess, boolean explicitExceptions) throws IOException {
    var anonData = new HashMap<String, MethodID>();
    mappings.forAllExtraData(ExtraMethodDataKey.ANONYMOUS_CLASSES, (cName, memberName, memberDesc, data) ->
      data.forEach(cn -> anonData.put(cn, new MethodID(cName, memberName, memberDesc)))
    );
    classNodes.putAll(parseClasses(inputPath, ignoreRules, 0));
    classNodes.values().forEach(node -> {
      if(anonData.containsKey(node.name)) {
        var methodId = anonData.get(node.name);
        var icn = new InnerClassNode(node.name, null, null, 0);
        node.innerClasses.add(icn);
        node.outerMethod = methodId.methodName();
        node.outerMethodDesc = methodId.methodDesc();
        node.outerClass = methodId.className();
        if(classNodes.containsKey(methodId.className())) classNodes.get(methodId.className()).innerClasses.add(icn);
      }
      node.methods.forEach(mn -> {
        if(stripBridgeAccess && isSynthetic(mn.access) && !Type.getInternalName(Enum.class).equals(node.superName) && (mn.access & Opcodes.ACC_BRIDGE) == Opcodes.ACC_BRIDGE) {
          System.out.println("class " + mappings.getClassName(node.name) + node.interfaces + " contains bridge method " + mn.name + ". It may have been an anonymous class");
          System.out.println("The remapper will now strip the bridge AND synthetic flag. This CAN introduce compile errors later on and it makes regenerification much harder");
          System.out.println("Look into generating the specialized method?");
          mn.access ^= Opcodes.ACC_BRIDGE;
          mn.access ^= Opcodes.ACC_SYNTHETIC;
        }
        if(Util.hasNone(mn.access, Opcodes.ACC_PRIVATE))
          INHERITABLE_METHODS.computeIfAbsent(node.name, s -> new HashSet<>()).add(new ClassMember(mn.name, mn.desc));
      });
      node.fields.forEach(fn -> {
        if(Util.hasNone(fn.access, Opcodes.ACC_PRIVATE))
          SUBCLASS_ACCESSIBLE_FIELDS.computeIfAbsent(node.name, s -> new HashSet<>()).add(new ClassMember(fn.name, fn.desc));
      });
    });
    classNodes.values().forEach(n -> {
      n.fields.forEach(f -> {
        f.name = remapFieldName(n, f.name, f.desc, mappings);
        f.desc = mappings.remapDescriptor(f.desc);
      });
      n.methods.forEach(mn -> {
        Set<String> exceptions = findMethodExceptions(n, mn.name, mn.desc, mappings, explicitExceptions);
        if(exceptions != null && !exceptions.isEmpty()) {
          if(mn.exceptions != null) exceptions.stream().sorted().map(mappings::getClassName).forEach(mn.exceptions::add);
          else {
            mn.exceptions = new ArrayList<>(exceptions);
            mn.exceptions.sort(Comparator.naturalOrder());
          }
        }
        mn.name = remapMethodName(n, mn.name, mn.desc, mappings);
        mn.desc = mappings.remapDescriptor(mn.desc);
        if(mn.localVariables != null) mn.localVariables.forEach(l -> {
          l.desc = mappings.remapDescriptor(l.desc);
          l.signature = remapSignature(l.signature, mappings);
        });
        if(mn.signature != null) mn.signature = mappings.remapDescriptor(mn.signature);
        mn.tryCatchBlocks.forEach(tcbn->tcbn.type = mappings.getClassName(tcbn.type));
        mn.instructions.forEach(ins -> {
          switch(ins) {
            case FieldInsnNode fieldNode -> {
              if(classNodes.containsKey(fieldNode.owner)) fieldNode.name = remapFieldName(classNodes.get(fieldNode.owner), fieldNode.name, fieldNode.desc, mappings);
                //If we cant go for inheritance (e.g. the target class is outside the remapped classpath), try to directly match the field name
              else if(mappings.hasFieldMapping(fieldNode.owner, fieldNode.name, fieldNode.desc)) fieldNode.name = mappings.getFieldName(fieldNode.owner, fieldNode.name, fieldNode.desc);
              fieldNode.desc = mappings.remapDescriptor(fieldNode.desc);
              if(fieldNode.owner.startsWith("[")) fieldNode.owner = mappings.remapDescriptor(fieldNode.owner);
              else fieldNode.owner = mappings.getClassName(fieldNode.owner);
            }
            case MethodInsnNode methodNode -> {
              if(classNodes.containsKey(methodNode.owner)) methodNode.name = remapMethodName(classNodes.get(methodNode.owner), methodNode.name, methodNode.desc, mappings);
              //If we cant go for inheritance (e.g. the target class is outside the remapped classpath), try to directly match the method name
              else if(mappings.hasMethodMapping(methodNode.owner, methodNode.name, methodNode.desc)) methodNode.name = mappings.getMethodName(methodNode.owner, methodNode.name, methodNode.desc);

              if(methodNode.owner.startsWith("[")) methodNode.owner = mappings.remapDescriptor(methodNode.owner);
              else methodNode.owner = mappings.getClassName(methodNode.owner);
              methodNode.desc = mappings.remapDescriptor(methodNode.desc);
            }
            case MultiANewArrayInsnNode manaNode ->
                manaNode.desc = mappings.remapDescriptor(manaNode.desc);
            case TypeInsnNode typeNode ->
                typeNode.desc = typeNode.desc.startsWith("[") ? mappings.remapDescriptor(typeNode.desc) : mappings.getClassName(typeNode.desc);
            case LdcInsnNode ldcInsnNode when ldcInsnNode.cst instanceof Type t ->
              ldcInsnNode.cst = Type.getType(mappings.remapDescriptor(t.getDescriptor()));
            case InvokeDynamicInsnNode iDIN -> {
              String delCls = iDIN.desc.substring(iDIN.desc.indexOf(')') + 2, iDIN.desc.length() - 1);
              if(classNodes.containsKey(delCls)) iDIN.name = remapMethodName(classNodes.get(delCls), iDIN.name, iDIN.bsmArgs[0].toString(), mappings); //Works on default MethodHandleLookup
              iDIN.desc = mappings.remapDescriptor(iDIN.desc);
              for(int i = 0; i < iDIN.bsmArgs.length; i++) switch(iDIN.bsmArgs[i]) {
                case Type t -> iDIN.bsmArgs[i] = Type.getType(mappings.remapDescriptor(t.getDescriptor()));
                case Handle h -> iDIN.bsmArgs[i] = new Handle(h.getTag(), mappings.getClassName(h.getOwner()), remapMethodName(classNodes.get(h.getOwner()), h.getName(), h.getDesc(), mappings), mappings.remapDescriptor(h.getDesc()), h.isInterface());
                default -> {}
              }
            }
            default -> {}
          }
        });
      });
    });
    Files.write(outputPath, new byte[]{80, 75, 5, 6, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0});
    try(FileSystem fs = createFS(outputPath)) {
      for(ClassNode n : classNodes.values()) {
        if(n.nestMembers != null) n.nestMembers = n.nestMembers.stream().map(mappings::getClassName).collect(Collectors.toList());
        n.nestHostClass = mappings.getClassName(n.nestHostClass);
        n.name = mappings.getClassName(n.name);
        n.superName = mappings.getClassName(n.superName);
        n.interfaces = n.interfaces.stream().map(mappings::getClassName).collect(Collectors.toList());
        n.innerClasses.forEach(c -> {
          c.name = mappings.getClassName(c.name);
          c.outerName = mappings.getClassName(c.outerName);
          String s = c.name;
          // Fallback for obfuscated classes.
          c.innerName = c.innerName == null ? null : s.contains("$") ? s.substring(s.lastIndexOf('$') + 1) : s.contains("/") ? s.substring(s.lastIndexOf('/') + 1) : s;
        });
        // Enum Switches and anon classes
        if(n.outerClass != null) {
          // Anon Classes
          if(n.outerMethod != null) {
            n.outerMethod = mappings.getMethodName(n.outerClass, n.outerMethod, n.outerMethodDesc);
            n.outerMethodDesc = mappings.remapDescriptor(n.outerMethodDesc);
          }
          n.outerClass = mappings.getClassName(n.outerClass);
        }
        ClassWriter w = new ClassWriter(0);
        n.accept(w);
        if(n.name.contains("/")) Files.createDirectories(fs.getPath(n.name.substring(0, n.name.lastIndexOf('/'))));
        Files.write(fs.getPath(n.name + ".class"), w.toByteArray());
      }
      try(ZipFile zf = new ZipFile(inputPath.toFile())) {
        zf.stream()
            .filter(e -> !e.isDirectory())
            .filter(e -> !e.getName().endsWith(".class"))
            .filter(e -> ignoreRules.stream().noneMatch(i -> i.test(e.getName())))
            .forEach(s -> {
              Path dest = fs.getPath("/" + s.getName());
              try {
                if(dest.getParent() != null) Files.createDirectories(dest.getParent());
                try(InputStream is = zf.getInputStream(s); OutputStream os = Files.newOutputStream(dest)) {
                  is.transferTo(os);
                }
              } catch(IOException e) {
                throw new UncheckedIOException(e);
              }
            });
      } catch(UncheckedIOException e) {
        throw e.getCause();
      }
    }
  }

  private String remapSignature(String signature, Mappings mappings) {
    if(signature == null) return null;
    int p = signature.indexOf('<');
    if(p == -1) {
      return mappings.remapDescriptor(signature);
    }
    String remapped = mappings.remapDescriptor(signature.substring(0, p) + ';');
    StringBuilder builder = new StringBuilder();
    builder.append(remapped, 0, remapped.length() -1);
    builder.append('<');
    PrimitiveIterator.OfInt iterator = signature.substring(p + 1, signature.length() - 2).chars().iterator();
    List<Character> currentName = new ArrayList<>();
    boolean inWord = false;
    int depth = 0;
    while(iterator.hasNext()) {
      char c = (char) iterator.nextInt();
      if(c != 'L' && !inWord) {
        //Reference descriptors start with 'L'
        builder.append(c);
        //T{X} is a generic signature, just pull it out
        if(c == 'T') builder.append(iterator.next());
      } else if(c == 'L') {
        inWord = true;
        currentName.add(c);
        // ';' marks the end of a reference type descriptor
        // but should only finish the signature if depth = 0 (bc of stuff like Ljava/util/function/Function<Ltest/A<Ljava/lang/String;>;Ltest/A<[I>;>;)
      } else if(c == ';') {
        currentName.add(c);
        if(depth != 0) continue;
        // deobfuscate the finished signature and append it
        StringBuilder builder1 = new StringBuilder();
        currentName.forEach(builder1::append);
        builder.append(remapSignature(builder1.toString(), mappings));
        currentName.clear();
        inWord = false;
      } else if(c == '<') {
        depth++;
      } else if(c == '>') {
        depth--;
      } else currentName.add(c);
    }
    return builder.append(">;").toString();
  }
}
