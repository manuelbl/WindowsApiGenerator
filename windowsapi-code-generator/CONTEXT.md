# Windows API Code Generator

Domain language for the library that reads the Windows API metadata and generates
Java source code for it. The pipeline is: read metadata → build a type model →
select a scope → generate Java source.

## Language

### Reading metadata

**winmd**:
A binary Windows API metadata file in PE / ECMA-335 form. There are two of them:
`Windows.Win32.winmd` (Win32 API) and `Microsoft.Direct3D.D3D12.winmd` (Direct3D 12).
They reference each other's types.
_Avoid_: assembly, DLL.

**WinmdReader**:
The component that parses the **winmd** binary (PE headers, streams, heaps) and
produces the raw ECMA-335 tables. Knows the file format; knows nothing about types.

**MetadataSource**:
The seam giving typed, row-level access to the ECMA-335 metadata tables and the
string/blob heaps (`getTypeDef`, `getFields`, `getBlob`, …). Format-agnostic: its
consumers depend on this, not on **WinmdReader**. The production adapter is
`WinmdMetadataTables` (backed by **WinmdReader**'s output); tests supply fakes.
_Avoid_: MetadataFile, MetadataTables (the latter names the table-id constants), MetadataReader.

**RawTables**:
The immutable hand-off between **WinmdReader** and `WinmdMetadataTables`: the raw
`Table[]` plus the string and blob heaps.

### The type model

**Metadata**:
The fully built, in-memory model of the Windows API — namespaces, types, methods,
constants — produced by **MetadataBuilder** from the **MetadataSource**s. The result the
rest of the pipeline consumes.

**MetadataBuilder**:
Drives the multi-stage construction of **Metadata**. One instance per **winmd** file
(each with its own **MetadataSource**); all add to the same **Metadata**.

**Scope**:
The user-selected set of types, functions, and constants to generate, plus its
transitive closure (a selected struct pulls in the types it references).

### Generating code

**SourceFileSink**:
The seam between deciding what Java source to emit and where the bytes go
(disk / discarded / captured in memory).

## Relationships

- **WinmdReader** parses one **winmd** file and produces **RawTables**
- `WinmdMetadataTables` adapts **RawTables** to the **MetadataSource** seam
- **MetadataBuilder** reads a **MetadataSource** per **winmd** file and produces a single **Metadata**
- A **Scope** selects from **Metadata**; the code writers emit it through a **SourceFileSink**

## Example dialogue

> **Dev:** "Does `StructLayouter` need a **MetadataSource** to compute field offsets?"
> **Author:** "No — it's a pure function of the type model. Hand it a **Struct** with its
> members and it computes offsets, padding, and size; no winmd, no source, no fake."

## Flagged ambiguities

- "MetadataTables" already names the table-id constants in `winmd.tables`; the typed
  access seam is **MetadataSource**, not `MetadataTables`.
