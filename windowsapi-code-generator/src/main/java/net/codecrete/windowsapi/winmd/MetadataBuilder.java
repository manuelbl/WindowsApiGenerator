//
// Windows API Generator for Java
// Copyright (c) 2025 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.windowsapi.winmd;

import net.codecrete.windowsapi.metadata.Array;
import net.codecrete.windowsapi.metadata.ComInterface;
import net.codecrete.windowsapi.metadata.ConstantValue;
import net.codecrete.windowsapi.metadata.Delegate;
import net.codecrete.windowsapi.metadata.EnumType;
import net.codecrete.windowsapi.metadata.Member;
import net.codecrete.windowsapi.metadata.Metadata;
import net.codecrete.windowsapi.metadata.Method;
import net.codecrete.windowsapi.metadata.Namespace;
import net.codecrete.windowsapi.metadata.Parameter;
import net.codecrete.windowsapi.metadata.Pointer;
import net.codecrete.windowsapi.metadata.Primitive;
import net.codecrete.windowsapi.metadata.PrimitiveKind;
import net.codecrete.windowsapi.metadata.QualifiedName;
import net.codecrete.windowsapi.metadata.Struct;
import net.codecrete.windowsapi.metadata.Type;
import net.codecrete.windowsapi.metadata.TypeAlias;
import net.codecrete.windowsapi.metadata.TypeKind;
import net.codecrete.windowsapi.winmd.tables.CodedIndex;
import net.codecrete.windowsapi.winmd.tables.CodedIndexes;
import net.codecrete.windowsapi.winmd.tables.Field;
import net.codecrete.windowsapi.winmd.tables.TypeDef;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import static net.codecrete.windowsapi.metadata.Architecture.ALL;
import static net.codecrete.windowsapi.winmd.tables.ImplMap.SUPPORTS_LAST_ERROR;
import static net.codecrete.windowsapi.winmd.tables.MetadataTables.ASSEMBLY_REF;
import static net.codecrete.windowsapi.winmd.tables.MetadataTables.FIELD;
import static net.codecrete.windowsapi.winmd.tables.MetadataTables.METHOD_DEF;
import static net.codecrete.windowsapi.winmd.tables.MetadataTables.MODULE;
import static net.codecrete.windowsapi.winmd.tables.MetadataTables.TYPE_REF;
import static net.codecrete.windowsapi.winmd.tables.TypeDef.ABSTRACT;
import static net.codecrete.windowsapi.winmd.tables.TypeDef.CLASS_SEMANTICS_INTERFACE;
import static net.codecrete.windowsapi.winmd.tables.TypeDef.LAYOUT_EXPLICIT;
import static net.codecrete.windowsapi.winmd.tables.TypeDef.LAYOUT_MASK;
import static net.codecrete.windowsapi.winmd.tables.TypeDef.VISIBILITY_MASK;
import static net.codecrete.windowsapi.winmd.tables.TypeDef.VISIBILITY_NESTED_PUBLIC;
import static net.codecrete.windowsapi.winmd.tables.TypeDef.VISIBILITY_PUBLIC;

/**
 * Processes the .winmd files and creates the connected data structure described the types, methods, etc.
 * <p>
 * Each instance processes a single .winmd file. All instances add to the same {@link Metadata} instance.
 * The files reference each other's types (by namespace and name). Therefore, each build stage is run
 * for all files before the next stage starts.
 * </p>
 * <p>
 * The {@code TypeDef} and {@code MethodDef} indexes are only unique within a file. In the metadata,
 * they are made unique by adding an offset per file (see {@link #globalIndex(int)}).
 * Indexes passed to the {@link MetadataSource} are always the file-local indexes.
 * </p>
 */
@SuppressWarnings("java:S4274")
public class MetadataBuilder implements TypeLookup {
    private static final String APIS = "Apis";

    /**
     * Built-in .winmd files (resource names).
     * <p>
     * Direct3D 12 is not part of the Win32 metadata but published separately.
     * </p>
     */
    private static final List<String> WINMD_FILES = List.of("Windows.Win32.winmd", "Microsoft.Direct3D.D3D12.winmd");

    /**
     * Offset between the global definition indexes of consecutive .winmd files.
     */
    private static final int FILE_INDEX_OFFSET = 10_000_000;

    private final MetadataSource metadataSource;
    private final int indexOffset;
    private final Metadata metadata;
    private final VariantTransformation variantTransformation;
    private final Primitive[] primitiveTypes = new Primitive[15];
    private final CustomAttributeDecoder customAttributeDecoder;
    private final Map<Integer, Namespace> apiTypes = new HashMap<>();
    private final SignatureDecoder signatureDecoder;
    private final Primitive intPtrType;
    private final Primitive uintPtrType;
    private final Pointer voidPointerType;
    private final Struct systemGuidType;

    /**
     * Loads the metadata from the built-in .winmd files.
     *
     * @return the loaded metadata
     */
    public static Metadata load() {
        var metadata = new Metadata();
        var variantTransformation = new VariantTransformation(metadata);
        var builders = new ArrayList<MetadataBuilder>();
        for (int i = 0; i < WINMD_FILES.size(); i += 1)
            builders.add(new MetadataBuilder(readWinmd(WINMD_FILES.get(i)), i * FILE_INDEX_OFFSET, metadata,
                    variantTransformation));

        builders.forEach(MetadataBuilder::buildTypes);
        builders.forEach(MetadataBuilder::buildMethodsAndConstants);
        builders.forEach(MetadataBuilder::buildTypeFields);
        builders.forEach(MetadataBuilder::convertGuidConstants);
        builders.forEach(MetadataBuilder::buildMethodParameters);
        builders.forEach(MetadataBuilder::buildDelegateSignatures);
        variantTransformation.splitCombinedVariants();
        calculateTypeLayout(metadata);
        return metadata;
    }

    private static MetadataSource readWinmd(String resourceName) {
        try (var stream = MetadataBuilder.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (stream == null)
                throw new WinmdException("Resource '" + resourceName + "' not found");
            return new WinmdMetadataTables(new WinmdReader(stream).rawTables());
        } catch (IOException e) {
            throw new WinmdException("Cannot open resource '" + resourceName + "'", e);
        }
    }

    private MetadataBuilder(MetadataSource metadataSource, int indexOffset, Metadata metadata,
                            VariantTransformation variantTransformation) {
        this.metadataSource = metadataSource;
        this.indexOffset = indexOffset;
        this.metadata = metadata;
        this.variantTransformation = variantTransformation;

        primitiveTypes[ElementTypes.VOID] = metadata.getPrimitive(PrimitiveKind.VOID);
        primitiveTypes[ElementTypes.BOOLEAN] = metadata.getPrimitive(PrimitiveKind.BOOL);
        primitiveTypes[ElementTypes.CHAR] = metadata.getPrimitive(PrimitiveKind.CHAR);
        primitiveTypes[ElementTypes.I1] = metadata.getPrimitive(PrimitiveKind.SBYTE);
        primitiveTypes[ElementTypes.U1] = metadata.getPrimitive(PrimitiveKind.BYTE);
        primitiveTypes[ElementTypes.I2] = metadata.getPrimitive(PrimitiveKind.INT16);
        primitiveTypes[ElementTypes.U2] = metadata.getPrimitive(PrimitiveKind.UINT16);
        primitiveTypes[ElementTypes.I4] = metadata.getPrimitive(PrimitiveKind.INT32);
        primitiveTypes[ElementTypes.U4] = metadata.getPrimitive(PrimitiveKind.UINT32);
        primitiveTypes[ElementTypes.I8] = metadata.getPrimitive(PrimitiveKind.INT64);
        primitiveTypes[ElementTypes.U8] = metadata.getPrimitive(PrimitiveKind.UINT64);
        primitiveTypes[ElementTypes.R4] = metadata.getPrimitive(PrimitiveKind.SINGLE);
        primitiveTypes[ElementTypes.R8] = metadata.getPrimitive(PrimitiveKind.DOUBLE);
        primitiveTypes[ElementTypes.STRING] = metadata.getPrimitive(PrimitiveKind.STRING);
        intPtrType = metadata.getPrimitive(PrimitiveKind.INT_PTR);
        uintPtrType = metadata.getPrimitive(PrimitiveKind.UINT_PTR);
        voidPointerType = metadata.makePointerFor(primitiveTypes[ElementTypes.VOID]);

        signatureDecoder = new SignatureDecoder(this);
        customAttributeDecoder = new CustomAttributeDecoder(this, metadataSource);
        systemGuidType = ((Struct) metadata.getType("System", "Guid"));
    }

    /**
     * Converts a file-local definition index into the index used in the metadata.
     *
     * @param localIndex the file-local index
     * @return the global index
     */
    private int globalIndex(int localIndex) {
        return localIndex + indexOffset;
    }

    /**
     * Converts a definition index used in the metadata into the file-local index.
     *
     * @param globalIndex the global index
     * @return the file-local index
     */
    private int localIndex(int globalIndex) {
        return globalIndex - indexOffset;
    }

    /**
     * Indicates if the definition index belongs to this builder's .winmd file.
     *
     * @param globalIndex the global index
     * @return {@code true} if it belongs to this file
     */
    private boolean isOwnIndex(int globalIndex) {
        return globalIndex >= indexOffset && globalIndex < indexOffset + FILE_INDEX_OFFSET;
    }

    private Stream<Type> ownTypes() {
        return metadata.types().filter(type -> isOwnIndex(type.typeDefIndex()));
    }

    private Stream<Method> ownMethods() {
        return metadata.methods().filter(method -> isOwnIndex(method.methodDefIndex()));
    }

    /**
     * Builds all types (without the fields)
     */
    private void buildTypes() {
        // create types without fields and functions without parameters
        for (int typeDefIndex = 2; typeDefIndex <= metadataSource.getTypeDefinitionCount(); typeDefIndex += 1) {
            buildType(typeDefIndex);
        }
    }

    @SuppressWarnings({"java:S3776", "java:S9435"})
    private void buildType(int typeDefIndex) {
        assert metadata.getTypeByTypeDefIndex(globalIndex(typeDefIndex)) == null;

        var typeDef = metadataSource.getTypeDef(typeDefIndex);
        var typeName = metadataSource.getString(typeDef.typeName());
        var namespaceName = metadataSource.getString(typeDef.typeNamespace());

        int visibility = typeDef.typeAttributes() & VISIBILITY_MASK;
        assert visibility == VISIBILITY_PUBLIC || visibility == VISIBILITY_NESTED_PUBLIC;
        boolean isNested = visibility == VISIBILITY_NESTED_PUBLIC;

        Namespace namespace = null;
        if (!isNested)
            namespace = metadata.getOrCreateNamespace(namespaceName);

        if (typeName.equals(APIS)) {
            apiTypes.put(typeDefIndex, namespace);
            return; // pseudo type for functions
        }

        var typeKind = getTypeKind(typeDef);
        var customAttributesData = customAttributeDecoder.getTypeDefAttributes(typeDefIndex);
        if (customAttributesData.isTypedef)
            typeKind = TypeKind.ALIAS;

        var classLayout = (typeDef.typeAttributes() & LAYOUT_MASK) != 0 ? metadataSource.getClassLayout(typeDefIndex) :
                null;
        var isUnion = (typeDef.typeAttributes() & LAYOUT_MASK) == LAYOUT_EXPLICIT;
        var packageSize = classLayout != null ? classLayout.packingSize() : 0;
        var classSize = classLayout != null ? classLayout.classSize() : 0;

        Struct enclosingType = null;
        if (isNested) {
            var nestedClass = metadataSource.getNestedClass(typeDefIndex);
            assert nestedClass != null;
            // The spec guarantees that the enclosing type precedes the nested type.
            // So the type must already exist.
            if (variantTransformation.isUnsupportedVariant(globalIndex(nestedClass.enclosingClass())))
                return;
            var enclosingTypeCandidate = metadata.getTypeByTypeDefIndex(globalIndex(nestedClass.enclosingClass()));
            assert enclosingTypeCandidate instanceof Struct;
            enclosingType = (Struct) enclosingTypeCandidate;
        }

        assert enclosingType == null || typeKind == TypeKind.STRUCT;

        assert typeKind != null;
        var type = switch (typeKind) {
            case TypeKind.STRUCT -> new Struct(
                    typeName, namespace, globalIndex(typeDefIndex),
                    isUnion, packageSize, classSize,
                    enclosingType, customAttributesData.structSizeField, customAttributesData.guidConstant
            );
            case TypeKind.ENUM ->
                    new EnumType(typeName, namespace, globalIndex(typeDefIndex), customAttributesData.isEnumFlags);
            case TypeKind.DELEGATE -> new Delegate(typeName, namespace, globalIndex(typeDefIndex));
            case TypeKind.COM_INTERFACE ->
                    new ComInterface(typeName, namespace, globalIndex(typeDefIndex), customAttributesData.guidConstant);
            case TypeKind.ATTRIBUTE -> null;
            case TypeKind.ALIAS -> metadata.makeAliasFor(globalIndex(typeDefIndex), typeName, namespace);

            default -> throw new AssertionError("Unsupported type: " + typeKind);
        };

        if (type == null)
            return;

        if (variantTransformation.preprocessType(type, customAttributesData.supportedArchitecture))
            return;

        type.setDocumentationUrl(customAttributesData.documentationUrl);

        metadata.addType(type, customAttributesData.supportedArchitecture == ALL);

        if (type.namespace() != null && type.name().equals("Architecture") && type.namespace().name().equals("Windows" +
                ".Win32.Foundation.Metadata"))
            buildFields(type);
    }

    /**
     * Adds the field details to each type.
     */
    private void buildTypeFields() {
        ownTypes().forEach(this::buildFields);
    }

    /**
     * Adds the field details to the given type.
     *
     * @param type the type
     */
    private void buildFields(Type type) {
        if (type instanceof Struct struct && struct.members() != null)
            return;
        if (type instanceof EnumType enumType && enumType.members() != null)
            return;

        var fields = getFields(localIndex(type.typeDefIndex()),
                type instanceof Struct struct ? struct : null,
                type instanceof EnumType enumType ? enumType.namespace().name() : null);

        switch (type) {
            case Struct struct -> {
                struct.setMembers(fields);
                if (struct.hasNestedTypes()) {
                    for (var nestedType : struct.nestedTypes())
                        buildFields(nestedType);
                }
            }
            case EnumType enumType -> {
                assert !fields.isEmpty() && fields.getFirst().name().equals("value__");
                var enumBaseType = fields.getFirst().type();
                assert enumBaseType instanceof Primitive;
                enumType.setBaseType((Primitive) enumBaseType);
                fields.removeFirst();
                enumType.setMembers(fields);
            }
            case TypeAlias typeAlias -> {
                assert !fields.isEmpty() && fields.getFirst().name().equals("Value");
                var member = fields.getFirst();
                typeAlias.setAliasedType(member.type());
            }
            default -> {
                assert fields.isEmpty();
            }
        }
    }

    /**
     * Gets the fields of the specified type definition.
     *
     * @param typeDefIndex the type definition index
     * @param parentType   the parent type
     * @param currentNamespace the current namespace
     */
    private List<Member> getFields(int typeDefIndex, Struct parentType, String currentNamespace) {
        var fields = new ArrayList<Member>();
        for (var field : metadataSource.getFields(typeDefIndex)) {
            var name = metadataSource.getString(field.name());
            var fieldType = signatureDecoder.decodeFieldSignature(metadataSource.getBlob(field.signature()), parentType, currentNamespace);
            Object value = null;
            if (field.flags() == (Field.PUBLIC | Field.STATIC | Field.LITERAL | Field.HAS_DEFAULT)) {
                var parentIndex = CodedIndex.encode(FIELD, field.index(), CodedIndexes.HAS_CONSTANT_TABLES);
                var constant = metadataSource.getConstant(parentIndex);
                assert constant.type() != ElementTypes.CLASS;
                var valueBlob = metadataSource.getBlob(constant.value());
                value = Decoder.readConstantVal(valueBlob, constant.type());
                assert valueBlob.isAtEnd();
            } else if (fieldType instanceof Array array) {
                var customAttributesData = customAttributeDecoder.getFieldAttributes(field.index());
                if (customAttributesData != null && customAttributesData.isFlexibleArray) {
                    array.setFlexible(true);
                    adjustArraySizes(array, name, parentType);
                }
            }
            if (parentType != null && parentType.isUnion()) {
                // union members are laid out at offset 0 (see StructLayouter.layoutUnion); guard the winmd agrees
                var fieldLayout = metadataSource.getFieldLayout(field.index());
                assert fieldLayout.offset() == 0;
            }
            var member = new Member(name, field.index(), fieldType, value);
            fields.add(member);
        }
        return fields;
    }

    private void adjustArraySizes(Array array, String memberName, Struct parentType) {
        if (memberName.equals("CachePaths") && parentType.enclosingType() != null
                && parentType.enclosingType().name().startsWith("INTERNET_CACHE_CONFIG_INFO")) {
            // These are actually overlays of an array with a fixed length of 260 characters
            array.setFlexible(false);
        }
    }

    /**
     * Convert structs with just a GUID constant into a constant.
     */
    private void convertGuidConstants() {
        // Some structs have no fields but a GUID value.
        // They are converted to GUID constants.
        var guidConstants = ownTypes()
                .filter(this::isGuidConstant)
                .map(Struct.class::cast)
                .toList();
        for (var struct : guidConstants) {
            metadata.removeType(struct, true);
            var constant = new ConstantValue(struct.name(), struct.namespace(), systemGuidType, struct.guid(), false, struct.documentationUrl());
            struct.namespace().addConstant(constant);
        }
    }

    private boolean isGuidConstant(Type type) {
        return type instanceof Struct struct
                && struct.members().isEmpty()
                && struct.guid() != null;
    }

    private List<ComInterface> getInterfaces(int typeDefIndex) {
        return StreamSupport.stream(metadataSource.getInterfaceImpl(typeDefIndex).spliterator(), false)
                .map(interfaceImpl -> {
                    var typeDefOrRef = interfaceImpl.interfaceTypeDefOrRef();
                    assert typeDefOrRef.table() == TYPE_REF;
                    var interfaceType = getTypeByTypeRef(typeDefOrRef.index(), null, null, false);
                    return (ComInterface) interfaceType;
                })
                .toList();
    }

    /**
     * Calculates the layouts of all types
     */
    private static void calculateTypeLayout(Metadata metadata) {
        var calculator = new StructLayouter();
        metadata.types().forEach(type -> {
            if (type instanceof Struct struct)
                calculator.layout(struct);
        });
    }

    /**
     * Builds the method metadata.
     */
    private void buildMethodsAndConstants() {
        for (var entry : apiTypes.entrySet()) {
            buildMethods(entry.getKey(), entry.getValue());
            buildConstants(entry.getKey(), entry.getValue());
        }
    }

    /**
     * Builds the method metadata for the specified type and namespace.
     *
     * @param typeDefIndex    type definition index
     * @param parentNamespace namespace
     */
    private void buildMethods(int typeDefIndex, Namespace parentNamespace) {
        createMethods(typeDefIndex, parentNamespace)
                .forEach(method -> {
                    var customAttributesData = customAttributeDecoder.getMethodDefAttributes(method.methodDefIndex());
                    method.setConstantValue(customAttributesData.constantValue);
                    method.setDocumentationUrl(customAttributesData.documentationUrl);

                    if (!variantTransformation.preprocessMethod(method, customAttributesData.supportedArchitecture))
                        metadata.addMethod(method);
                });
    }

    private static final Set<String> STATIC_INITIALIZER_CONSTANT_TYPES = Set.of(
            "PROPERTYKEY",
            "DEVPROPKEY",
            "SID_IDENTIFIER_AUTHORITY",
            "CONDITION_VARIABLE",
            "SRWLOCK",
            "INIT_ONCE"
    );

    private void buildConstants(int typeDefIndex, Namespace namespace) {
        var fields = getFields(typeDefIndex, null, null);
        for (var field : fields) {
            var name = field.name();
            var value = field.value();
            var type = field.type();
            var typeName = type.name();

            ConstantValue constant;
            var customData = customAttributeDecoder.getFieldAttributes(field.fieldIndex());
            if (value instanceof Number) {
                constant = new ConstantValue(name, namespace, type, value, false, customData.documentationUrl);
            } else {
                if (value instanceof String) {
                    constant = new ConstantValue(name, namespace, type, value, customData.isAnsiEncoding, customData.documentationUrl);
                } else if (type == systemGuidType) {
                    constant = new ConstantValue(name, namespace, type, customData.guidConstant, false, customData.documentationUrl);
                } else if (STATIC_INITIALIZER_CONSTANT_TYPES.contains(typeName)) {
                    constant = new ConstantValue(name, namespace, type, customData.constantValue, false, customData.documentationUrl);
                } else {
                    throw new AssertionError("Unsupported constant type: " + typeName + " / " + customData.constantValue);
                }
            }

            namespace.addConstant(constant);
        }
    }

    private Stream<Method> createMethods(int typeDefIndex, Namespace parentNamespace) {
        return StreamSupport.stream(metadataSource.getMethodDefs(typeDefIndex).spliterator(), false)
                .map(methodDef -> {
                    var methodName = metadataSource.getString(methodDef.name());
                    return new Method(methodName, parentNamespace, globalIndex(methodDef.index()));
                });
    }

    /**
     * Adds the method parameters to the methods.
     */
    private void buildMethodParameters() {
        ownMethods().forEach(this::buildMethodParameters);
    }

    /**
     * Adds the method parameters to the given method.
     *
     * @param method the method
     */
    private void buildMethodParameters(Method method) {
        assert method.methodDefIndex() != 0;
        var methodDefIndex = localIndex(method.methodDefIndex());
        var memberForwarded = CodedIndex.encode(METHOD_DEF, methodDefIndex,
                CodedIndexes.MEMBER_FORWARDED_TABLES);
        var implMap = metadataSource.getImplMap(memberForwarded);
        if (implMap != null) {
            var nameIndex = metadataSource.getModuleRefName(implMap.importScope());
            method.setDll(metadataSource.getString(nameIndex));
            if (method.dll().equals("FORCEINLINE")) {
                assert method.constantValue() != null;
                method.setDll(null);
            }
            method.setSupportsLastError((implMap.flags() & SUPPORTS_LAST_ERROR) != 0);
        }

        var methodDef = metadataSource.getMethodDef(methodDefIndex);
        var methodSignature =
                signatureDecoder.decodeMethodDefSignature(metadataSource.getBlob(methodDef.signature()));
        var returnType = methodSignature.returnType();
        method.setReturnType(returnType);
        method.setSupportsAllocator(returnType instanceof Struct);

        var parameters = new Parameter[methodSignature.paramTypes().length];
        int index = 0;
        for (var param : metadataSource.getParameters(methodDefIndex)) {
            String paramName = metadataSource.getString(param.name());
            if (param.sequence() < 1) {
                // return type
                assert paramName == null;
            } else {
                // positional parameter
                assert paramName != null;
                var attributes = customAttributeDecoder.getParamAttributes(param.index());
                EnumType associatedEnumType = null;
                if (attributes.associatedEnumType != null)
                    associatedEnumType = metadata.getEnumType(attributes.associatedEnumType);
                parameters[index] = new Parameter(paramName, methodSignature.paramTypes()[index], associatedEnumType);
                index += 1;
            }
        }
        assert index == parameters.length;
        method.setParameters(parameters);
    }

    private void buildDelegateSignatures() {
        ownTypes().forEach(type -> {
            if (type instanceof Delegate delegate)
                buildDelegateSignature(delegate);
            if (type instanceof ComInterface comInterface)
                buildComInterfaceMethods(comInterface);
        });
    }

    private void buildDelegateSignature(Delegate delegate) {
        var invoke = createMethods(localIndex(delegate.typeDefIndex()), delegate.namespace())
                .filter(method -> method.name().equals("Invoke"))
                .findFirst();
        invoke.ifPresentOrElse(method -> {
            buildMethodParameters(method);
            delegate.setSignature(method);
        }, () -> {
            throw new AssertionError("Delegate has no method called 'Invoke'");
        });
    }

    private void buildComInterfaceMethods(ComInterface comInterface) {
        var typeDefIndex = localIndex(comInterface.typeDefIndex());
        comInterface.setImplementedInterfaces(getInterfaces(typeDefIndex));
        comInterface.setMethods(createMethods(typeDefIndex, comInterface.namespace()).toList());
        comInterface.methods().forEach(this::buildMethodParameters);
    }

    private TypeKind getTypeKind(TypeDef typeDef) {

        var baseClassTypeDefOrRef = typeDef.extendsTypeIndex();
        if (baseClassTypeDefOrRef.isNull()) {
            if (typeDef.typeAttributes() == (VISIBILITY_PUBLIC | CLASS_SEMANTICS_INTERFACE | ABSTRACT))
                return TypeKind.COM_INTERFACE;

            assert false : "Unexpected attributes for type definition without base type";
            return null;
        }

        var baseClass = getTypeName(baseClassTypeDefOrRef);

        if (baseClass.namespace().equals("System")) {
            return switch (baseClass.name()) {
                case "Enum" -> TypeKind.ENUM;
                case "ValueType" -> TypeKind.STRUCT;
                case "Attribute" -> TypeKind.ATTRIBUTE;
                case "MulticastDelegate" -> TypeKind.DELEGATE;
                default -> throw new AssertionError("Unknown base type " + baseClass.name());
            };
        }
        assert false : "Unexpected base type";
        return null;
    }

    private QualifiedName getTypeName(CodedIndex typeDefOrRefIndex) {
        String namespace = "";
        String name = "";
        if (typeDefOrRefIndex.table() == TYPE_REF) {
            var typeRef = metadataSource.getTypeRef(typeDefOrRefIndex.index());
            var resolutionScopeIndex = typeRef.resolutionScopeIndex();
            if (resolutionScopeIndex.table() == ASSEMBLY_REF) {
                namespace = metadataSource.getString(typeRef.typeNamespace());
                name = metadataSource.getString(typeRef.typeName());
            } else {
                assert false : "Unexpected resolution scope for base type reference";
            }
        } else {
            assert false : "Unexpected table for base type";
        }

        return new QualifiedName(namespace, name);
    }

    @Override
    public Primitive getPrimitiveType(int elementType) {
        if (elementType < primitiveTypes.length)
            return primitiveTypes[elementType];
        if (elementType == ElementTypes.I)
            return intPtrType;
        if (elementType == ElementTypes.U)
            return uintPtrType;
        return null;
    }

    @Override
    public Type getTypeByTypeDef(int typeDefIndex) {
        return metadata.getTypeByTypeDefIndex(globalIndex(typeDefIndex));
    }

    @Override
    public Type getTypeByTypeRef(int typeRefIndex, Struct parentType, String currentNamespace, boolean externalTypeAllowed) {
        var typeRef = metadataSource.getTypeRef(typeRefIndex);
        var namespace = metadataSource.getString(typeRef.typeNamespace());
        var name = metadataSource.getString(typeRef.typeName());
        var resolutionScopeIndex = typeRef.resolutionScopeIndex();
        return switch (resolutionScopeIndex.table()) {
            case TYPE_REF -> {
                if (parentType != null)
                    yield parentType.getNestedType(name);
                else
                    yield metadata.getType(currentNamespace, name);
            }
            case MODULE -> metadata.getType(namespace, name);
            case ASSEMBLY_REF -> {
                // Types of the other .winmd files and System.Guid are part of the metadata.
                // Other external types are only supported as pointers.
                var type = metadata.getType(namespace, name);
                if (type == null) {
                    assert externalTypeAllowed;
                    type = voidPointerType;
                }
                yield type;
            }
            default -> throw new AssertionError("Resolution scope MODULE is not supported");
        };
    }

    @Override
    public int getElementType(Primitive primitiveType) {
        assert primitiveType != null;
        for (int i = 1; i < primitiveTypes.length; i += 1) {
            if (primitiveTypes[i] == primitiveType)
                return i;
        }
        throw new AssertionError("Unexpected primitive type: " + primitiveType);
    }

    @Override
    public Pointer makePointerFor(Type type) {
        return metadata.makePointerFor(type);
    }
}
