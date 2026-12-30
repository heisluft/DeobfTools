package de.heisluft.deobf.tooling.debug;

import org.objectweb.asm.Opcodes;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.TypeInsnNode;

/**
 * Utility class providing several toString methods for OpCodes and Accesses
 */
public class Stringifier {

  /**
   * turns the access flags of a class into a human readable String
   *
   * @param access
   *     the access to stringify
   *
   * @return the resulting String
   */
  public static String stringifyClassAccess(int access) {
    StringBuilder builder = new StringBuilder();
    if((access & Opcodes.ACC_PUBLIC) == Opcodes.ACC_PUBLIC) builder.append("public ");
    if((access & Opcodes.ACC_PRIVATE) == Opcodes.ACC_PRIVATE) builder.append("private ");
    if((access & Opcodes.ACC_PROTECTED) == Opcodes.ACC_PROTECTED) builder.append("protected ");
    if((access & Opcodes.ACC_FINAL) == Opcodes.ACC_FINAL) builder.append("final ");
    if((access & Opcodes.ACC_ABSTRACT) == Opcodes.ACC_ABSTRACT) builder.append("abstract ");
    if((access & Opcodes.ACC_SYNTHETIC) == Opcodes.ACC_SYNTHETIC) builder.append("/*synthetic*/ ");
    if((access & Opcodes.ACC_ENUM) == Opcodes.ACC_ENUM) builder.append("enum ");
    else if((access & Opcodes.ACC_INTERFACE) == Opcodes.ACC_INTERFACE) builder.append("interface ");
    else if((access & Opcodes.ACC_ANNOTATION) == Opcodes.ACC_ANNOTATION) builder.append("@interface ");
    else builder.append("class ");
    return builder.toString();
  }

  /**
   * turns the access flags of a field into a human readable String
   *
   * @param access
   *     the access to stringify
   *
   * @return the resulting String
   */
  public static String stringifyFieldAccess(int access) {
    StringBuilder builder = new StringBuilder();
    if((access & Opcodes.ACC_PUBLIC) == Opcodes.ACC_PUBLIC) builder.append("public ");
    if((access & Opcodes.ACC_PRIVATE) == Opcodes.ACC_PRIVATE) builder.append("private ");
    if((access & Opcodes.ACC_PROTECTED) == Opcodes.ACC_PROTECTED) builder.append("protected ");
    if((access & Opcodes.ACC_STATIC) == Opcodes.ACC_STATIC) builder.append("static ");
    if((access & Opcodes.ACC_FINAL) == Opcodes.ACC_FINAL) builder.append("final ");
    if((access & Opcodes.ACC_VOLATILE) == Opcodes.ACC_VOLATILE) builder.append("volatile ");
    if((access & Opcodes.ACC_TRANSIENT) == Opcodes.ACC_TRANSIENT) builder.append("transient ");
    if((access & Opcodes.ACC_SYNTHETIC) == Opcodes.ACC_SYNTHETIC) builder.append("/*synthetic*/ ");
    if((access & Opcodes.ACC_ENUM) == Opcodes.ACC_ENUM) builder.append("/*enum*/ ");
    return builder.toString();
  }

  /**
   * turns the access flags of a method into a human readable String
   *
   * @param access
   *     the access to stringify
   *
   * @return the resulting String
   */
  public static String stringifyMethodAccess(int access) {
    StringBuilder builder = new StringBuilder();
    if((access & Opcodes.ACC_PUBLIC) == Opcodes.ACC_PUBLIC) builder.append("public ");
    if((access & Opcodes.ACC_PRIVATE) == Opcodes.ACC_PRIVATE) builder.append("private ");
    if((access & Opcodes.ACC_PROTECTED) == Opcodes.ACC_PROTECTED) builder.append("protected ");
    if((access & Opcodes.ACC_STATIC) == Opcodes.ACC_STATIC) builder.append("static ");
    if((access & Opcodes.ACC_FINAL) == Opcodes.ACC_FINAL) builder.append("final ");
    if((access & Opcodes.ACC_SYNCHRONIZED) == Opcodes.ACC_SYNCHRONIZED) builder.append("synchronized ");
    if((access & Opcodes.ACC_BRIDGE) == Opcodes.ACC_BRIDGE) builder.append("/*bridge*/ ");
    if((access & Opcodes.ACC_NATIVE) == Opcodes.ACC_NATIVE) builder.append("native ");
    if((access & Opcodes.ACC_ABSTRACT) == Opcodes.ACC_ABSTRACT) builder.append("abstract ");
    if((access & Opcodes.ACC_STRICT) == Opcodes.ACC_STRICT) builder.append("strictfp ");
    if((access & Opcodes.ACC_SYNTHETIC) == Opcodes.ACC_SYNTHETIC) builder.append("/*synthetic*/ ");
    return builder.toString();
  }


  /**
   * turns the given OpCode into its mnemonic
   *
   * @param opCode
   *     the OpCode to stringify
   *
   * @return the resulting String
   */
  public static String stringifyInsnOp(int opCode) {
    return switch(opCode) {
      case Opcodes.NOP -> "NOP";
      case Opcodes.ACONST_NULL -> "ACONST_NULL";
      case Opcodes.ICONST_M1 -> "ICONST_M1";
      case Opcodes.ICONST_0 -> "ICONST_0";
      case Opcodes.ICONST_1 -> "ICONST_1";
      case Opcodes.ICONST_2 -> "ICONST_2";
      case Opcodes.ICONST_3 -> "ICONST_3";
      case Opcodes.ICONST_4 -> "ICONST_4";
      case Opcodes.ICONST_5 -> "ICONST_5";
      case Opcodes.LCONST_0 -> "LCONST_0";
      case Opcodes.LCONST_1 -> "LCONST_1";
      case Opcodes.FCONST_0 -> "FCONST_0";
      case Opcodes.FCONST_1 -> "FCONST_1";
      case Opcodes.FCONST_2 -> "FCONST_2";
      case Opcodes.DCONST_0 -> "DCONST_0";
      case Opcodes.DCONST_1 -> "DCONST_1";
      case Opcodes.BIPUSH -> "BIPUSH";
      case Opcodes.SIPUSH -> "SIPUSH";
      case Opcodes.LDC -> "LDC";
      case Opcodes.ILOAD -> "ILOAD";
      case Opcodes.LLOAD -> "LLOAD";
      case Opcodes.FLOAD -> "FLOAD";
      case Opcodes.DLOAD -> "DLOAD";
      case Opcodes.ALOAD -> "ALOAD";
      case Opcodes.IALOAD -> "IALOAD";
      case Opcodes.LALOAD -> "LALOAD";
      case Opcodes.FALOAD -> "FALOAD";
      case Opcodes.DALOAD -> "DALOAD";
      case Opcodes.AALOAD -> "AALOAD";
      case Opcodes.BALOAD -> "BALOAD";
      case Opcodes.CALOAD -> "CALOAD";
      case Opcodes.SALOAD -> "SALOAD";
      case Opcodes.ISTORE -> "ISTORE";
      case Opcodes.LSTORE -> "LSTORE";
      case Opcodes.FSTORE -> "FSTORE";
      case Opcodes.DSTORE -> "DSTORE";
      case Opcodes.ASTORE -> "ASTORE";
      case Opcodes.IASTORE -> "IASTORE";
      case Opcodes.LASTORE -> "LASTORE";
      case Opcodes.FASTORE -> "FASTORE";
      case Opcodes.DASTORE -> "DASTORE";
      case Opcodes.AASTORE -> "AASTORE";
      case Opcodes.BASTORE -> "BASTORE";
      case Opcodes.CASTORE -> "CASTORE";
      case Opcodes.SASTORE -> "SASTORE";
      case Opcodes.POP -> "POP";
      case Opcodes.POP2 -> "POP2";
      case Opcodes.DUP -> "DUP";
      case Opcodes.DUP_X1 -> "DUP_X1";
      case Opcodes.DUP_X2 -> "DUP_X2";
      case Opcodes.DUP2 -> "DUP2";
      case Opcodes.DUP2_X1 -> "DUP2_X1";
      case Opcodes.DUP2_X2 -> "DUP2_X2";
      case Opcodes.SWAP -> "SWAP";
      case Opcodes.IADD -> "IADD";
      case Opcodes.LADD -> "LADD";
      case Opcodes.FADD -> "FADD";
      case Opcodes.DADD -> "DADD";
      case Opcodes.ISUB -> "ISUB";
      case Opcodes.LSUB -> "LSUB";
      case Opcodes.FSUB -> "FSUB";
      case Opcodes.DSUB -> "DSUB";
      case Opcodes.IMUL -> "IMUL";
      case Opcodes.LMUL -> "LMUL";
      case Opcodes.FMUL -> "FMUL";
      case Opcodes.DMUL -> "DMUL";
      case Opcodes.IDIV -> "IDIV";
      case Opcodes.LDIV -> "LDIV";
      case Opcodes.FDIV -> "FDIV";
      case Opcodes.DDIV -> "DDIV";
      case Opcodes.IREM -> "IREM";
      case Opcodes.LREM -> "LREM";
      case Opcodes.FREM -> "FREM";
      case Opcodes.DREM -> "DREM";
      case Opcodes.INEG -> "INEG";
      case Opcodes.LNEG -> "LNEG";
      case Opcodes.FNEG -> "FNEG";
      case Opcodes.DNEG -> "DNEG";
      case Opcodes.ISHL -> "ISHL";
      case Opcodes.LSHL -> "LSHL";
      case Opcodes.ISHR -> "ISHR";
      case Opcodes.LSHR -> "LSHR";
      case Opcodes.IUSHR -> "IUSHR";
      case Opcodes.LUSHR -> "LUSHR";
      case Opcodes.IAND -> "IAND";
      case Opcodes.LAND -> "LAND";
      case Opcodes.IOR -> "IOR";
      case Opcodes.LOR -> "LOR";
      case Opcodes.IXOR -> "IXOR";
      case Opcodes.LXOR -> "LXOR";
      case Opcodes.IINC -> "IINC";
      case Opcodes.I2L -> "I2L";
      case Opcodes.I2F -> "I2F";
      case Opcodes.I2D -> "I2D";
      case Opcodes.L2I -> "L2I";
      case Opcodes.L2F -> "L2F";
      case Opcodes.L2D -> "L2D";
      case Opcodes.F2I -> "F2I";
      case Opcodes.F2L -> "F2L";
      case Opcodes.F2D -> "F2D";
      case Opcodes.D2I -> "D2I";
      case Opcodes.D2L -> "D2L";
      case Opcodes.D2F -> "D2F";
      case Opcodes.I2B -> "I2B";
      case Opcodes.I2C -> "I2C";
      case Opcodes.I2S -> "I2S";
      case Opcodes.LCMP -> "LCMP";
      case Opcodes.FCMPL -> "FCMPL";
      case Opcodes.FCMPG -> "FCMPG";
      case Opcodes.DCMPL -> "DCMPL";
      case Opcodes.DCMPG -> "DCMPG";
      case Opcodes.IFEQ -> "IFEQ";
      case Opcodes.IFNE -> "IFNE";
      case Opcodes.IFLT -> "IFLT";
      case Opcodes.IFGE -> "IFGE";
      case Opcodes.IFGT -> "IFGT";
      case Opcodes.IFLE -> "IFLE";
      case Opcodes.IF_ICMPEQ -> "IF_ICMPEQ";
      case Opcodes.IF_ICMPNE -> "IF_ICMPNE";
      case Opcodes.IF_ICMPLT -> "IF_ICMPLT";
      case Opcodes.IF_ICMPGE -> "IF_ICMPGE";
      case Opcodes.IF_ICMPGT -> "IF_ICMPGT";
      case Opcodes.IF_ICMPLE -> "IF_ICMPLE";
      case Opcodes.IF_ACMPEQ -> "IF_ACMPEQ";
      case Opcodes.IF_ACMPNE -> "IF_ACMPNE";
      case Opcodes.GOTO -> "GOTO";
      case Opcodes.JSR -> "JSR";
      case Opcodes.RET -> "RET";
      case Opcodes.TABLESWITCH -> "TABLESWITCH";
      case Opcodes.LOOKUPSWITCH -> "LOOKUPSWITCH";
      case Opcodes.IRETURN -> "IRETURN";
      case Opcodes.LRETURN -> "LRETURN";
      case Opcodes.FRETURN -> "FRETURN";
      case Opcodes.DRETURN -> "DRETURN";
      case Opcodes.ARETURN -> "ARETURN";
      case Opcodes.RETURN -> "RETURN";
      case Opcodes.GETSTATIC -> "GETSTATIC";
      case Opcodes.PUTSTATIC -> "PUTSTATIC";
      case Opcodes.GETFIELD -> "GETFIELD";
      case Opcodes.PUTFIELD -> "PUTFIELD";
      case Opcodes.INVOKEVIRTUAL -> "INVOKEVIRTUAL";
      case Opcodes.INVOKESPECIAL -> "INVOKESPECIAL";
      case Opcodes.INVOKESTATIC -> "INVOKESTATIC";
      case Opcodes.INVOKEINTERFACE -> "INVOKEINTERFACE";
      case Opcodes.INVOKEDYNAMIC -> "INVOKEDYNAMIC";
      case Opcodes.NEW -> "NEW";
      case Opcodes.NEWARRAY -> "NEWARRAY";
      case Opcodes.ANEWARRAY -> "ANEWARRAY";
      case Opcodes.ARRAYLENGTH -> "ARRAYLENGTH";
      case Opcodes.ATHROW -> "ATHROW";
      case Opcodes.CHECKCAST -> "CHECKCAST";
      case Opcodes.INSTANCEOF -> "INSTANCEOF";
      case Opcodes.MONITORENTER -> "MONITORENTER";
      case Opcodes.MONITOREXIT -> "MONITOREXIT";
      case Opcodes.MULTIANEWARRAY -> "MULTIANEWARRAY";
      case Opcodes.IFNULL -> "IFNULL";
      case Opcodes.IFNONNULL -> "IFNONNULL";
      default -> ""; // Labels, for example
    };
  }

  public static String stringifyInstruction(AbstractInsnNode insn) {
    StringBuilder b = new StringBuilder(stringifyInsnOp(insn.getOpcode())).append(' ');
    switch(insn) {
      case MethodInsnNode min -> {
        b.append(min.owner).append(".").append(min.name).append(min.desc);
        if(min.itf) b.append(" (itf)");
      }
      case FieldInsnNode fin -> b.append(fin.owner).append("#").append(fin.name).append(": ").append(fin.desc);
      case TypeInsnNode tin -> b.append(tin.desc);
      default -> {}
    }
    return b.toString();
  }

  /**
   * Turns the descriptor of a given field into a human readable string
   *
   * @param desc the field descriptor
   * @return the resulting String
   */
  public static String stringifyFieldDesc(String desc) {
    StringBuilder builder = new StringBuilder();
    int arrSize = 0;
    while(desc.charAt(arrSize) == '[') arrSize++;

    switch(desc.charAt(arrSize)) {
      case 'I':
        builder.append("int");
        break;
      case 'B':
        builder.append("byte");
        break;
      case 'Z':
        builder.append("boolean");
        break;
      case 'C':
        builder.append("char");
        break;
      case 'J':
        builder.append("long");
        break;
      case 'S':
        builder.append("short");
        break;
      case 'F':
        builder.append("float");
        break;
      case 'D':
        builder.append("double");
        break;
      case 'L':
        builder.append(desc, arrSize + 1, desc.length() - 1);
    }
    return builder.repeat("[]", arrSize).append(" ").toString();
  }
}
