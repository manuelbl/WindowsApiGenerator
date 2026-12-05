//
// Windows API Generator for Java
// Copyright (c) 2025 Manuel Bleichenbacher
// Licensed under MIT License
// https://opensource.org/licenses/MIT
//
package net.codecrete.windowsapi.winmd;

import net.codecrete.windowsapi.metadata.ComInterface;
import net.codecrete.windowsapi.metadata.Metadata;
import net.codecrete.windowsapi.metadata.Method;
import net.codecrete.windowsapi.metadata.Struct;
import net.codecrete.windowsapi.metadata.Type;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class MetadataBuilderTest {
    private final Metadata metadata = MetadataBuilder.load();

    @Test
    void shouldContainSystemGuid() {
        assertThat(metadata.namespaces()).containsKey("System");
        assertThat(metadata.namespaces().get("System").types()).containsKey("Guid");
    }

    @Test
    void shouldHaveSplitArchitectureSpecificTypes() {
        assertThat(metadata.types()
                .map(Type::name)
                .filter(name -> name.endsWith("_X64")))
                .containsExactlyInAnyOrder(
                        "ARM64_NT_CONTEXT_X64",
                        "CONTEXT_X64",
                        "DISPATCHER_CONTEXT_X64",
                        "KNONVOLATILE_CONTEXT_POINTERS_X64",
                        "MINIDUMP_CALLBACK_INPUT_X64",
                        "MINIDUMP_THREAD_CALLBACK_X64",
                        "MINIDUMP_THREAD_EX_CALLBACK_X64",
                        "PGET_RUNTIME_FUNCTION_CALLBACK_X64",
                        "POUT_OF_PROCESS_FUNCTION_TABLE_CALLBACK_X64",
                        "PTERMINATION_HANDLER_X64",
                        "SLIST_HEADER_X64",
                        "UNWIND_HISTORY_TABLE_ENTRY_X64",
                        "UNWIND_HISTORY_TABLE_X64",
                        "VBS_BASIC_ENCLAVE_BASIC_CALL_RETURN_FROM_EXCEPTION_X64",
                        "VBS_BASIC_ENCLAVE_SYSCALL_PAGE_X64",
                        "WER_RUNTIME_EXCEPTION_INFORMATION_X64",
                        "WHV_CACHE_TYPE_X64",
                        "WHV_CAPABILITY_CODE_X64",
                        "WHV_CAPABILITY_X64",
                        "WHV_CPUID_OUTPUT_X64",
                        "WHV_EMULATOR_CALLBACKS_X64",
                        "WHV_EMULATOR_GET_VIRTUAL_PROCESSOR_REGISTERS_CALLBACK_X64",
                        "WHV_EMULATOR_IO_ACCESS_INFO_X64",
                        "WHV_EMULATOR_IO_PORT_CALLBACK_X64",
                        "WHV_EMULATOR_MEMORY_ACCESS_INFO_X64",
                        "WHV_EMULATOR_MEMORY_CALLBACK_X64",
                        "WHV_EMULATOR_SET_VIRTUAL_PROCESSOR_REGISTERS_CALLBACK_X64",
                        "WHV_EMULATOR_STATUS_X64",
                        "WHV_EMULATOR_TRANSLATE_GVA_PAGE_CALLBACK_X64",
                        "WHV_EXCEPTION_TYPE_X64",
                        "WHV_INITIAL_VP_CONTEXT_X64",
                        "WHV_INTERRUPT_CONTROL_X64",
                        "WHV_INTERRUPT_DESTINATION_MODE_X64",
                        "WHV_INTERRUPT_TRIGGER_MODE_X64",
                        "WHV_INTERRUPT_TYPE_X64",
                        "WHV_MEMORY_ACCESS_CONTEXT_X64",
                        "WHV_MEMORY_ACCESS_INFO_X64",
                        "WHV_MSR_ACTION_ENTRY_X64",
                        "WHV_MSR_ACTION_X64",
                        "WHV_PARTITION_PROPERTY_CODE_X64",
                        "WHV_PARTITION_PROPERTY_X64",
                        "WHV_PROCESSOR_APIC_COUNTERS_X64",
                        "WHV_PROCESSOR_COUNTER_SET_X64",
                        "WHV_PROCESSOR_FEATURES_BANKS_X64",
                        "WHV_PROCESSOR_INTERCEPT_COUNTERS_X64",
                        "WHV_PROCESSOR_PERFMON_FEATURES_X64",
                        "WHV_PROCESSOR_XSAVE_FEATURES_X64",
                        "WHV_REGISTER_NAME_X64",
                        "WHV_REGISTER_VALUE_X64",
                        "WHV_RUN_VP_EXIT_CONTEXT_X64",
                        "WHV_RUN_VP_EXIT_REASON_X64",
                        "WHV_SYNIC_SINT_DELIVERABLE_CONTEXT_X64",
                        "WHV_TRANSLATE_GVA_FLAGS_X64",
                        "WHV_TRIGGER_PARAMETERS_X64",
                        "WHV_TRIGGER_TYPE_X64",
                        "WHV_VIRTUAL_PROCESSOR_STATE_TYPE_X64",
                        "WHV_VP_EXCEPTION_CONTEXT_X64",
                        "WHV_VP_EXCEPTION_INFO_X64",
                        "WHV_X64_APIC_EOI_CONTEXT_X64",
                        "WHV_X64_APIC_INIT_SIPI_CONTEXT_X64",
                        "WHV_X64_APIC_SMI_CONTEXT_X64",
                        "WHV_X64_APIC_WRITE_CONTEXT_X64",
                        "WHV_X64_APIC_WRITE_TYPE_X64",
                        "WHV_X64_CPUID_ACCESS_CONTEXT_X64",
                        "WHV_X64_CPUID_RESULT2_FLAGS_X64",
                        "WHV_X64_CPUID_RESULT2_X64",
                        "WHV_X64_CPUID_RESULT_X64",
                        "WHV_X64_FP_CONTROL_STATUS_REGISTER_X64",
                        "WHV_X64_FP_REGISTER_X64",
                        "WHV_X64_HYPERCALL_CONTEXT_X64",
                        "WHV_X64_INTERRUPTION_DELIVERABLE_CONTEXT_X64",
                        "WHV_X64_INTERRUPT_STATE_REGISTER_X64",
                        "WHV_X64_IO_PORT_ACCESS_CONTEXT_X64",
                        "WHV_X64_IO_PORT_ACCESS_INFO_X64",
                        "WHV_X64_LOCAL_APIC_EMULATION_MODE_X64",
                        "WHV_X64_MSR_ACCESS_CONTEXT_X64",
                        "WHV_X64_MSR_ACCESS_INFO_X64",
                        "WHV_X64_MSR_EXIT_BITMAP_X64",
                        "WHV_X64_NESTED_GUEST_STATE_X64",
                        "WHV_X64_NESTED_INVEPT_REGISTER_X64",
                        "WHV_X64_NESTED_INVVPID_REGISTER_X64",
                        "WHV_X64_PENDING_DEBUG_EXCEPTION_X64",
                        "WHV_X64_PENDING_EVENT_TYPE_X64",
                        "WHV_X64_PENDING_EXCEPTION_EVENT_X64",
                        "WHV_X64_PENDING_EXT_INT_EVENT_X64",
                        "WHV_X64_PENDING_INTERRUPTION_REGISTER_X64",
                        "WHV_X64_PENDING_INTERRUPTION_TYPE_X64",
                        "WHV_X64_PENDING_SVM_NESTED_EXIT_EVENT0_X64",
                        "WHV_X64_PENDING_SVM_NESTED_EXIT_EVENT1_X64",
                        "WHV_X64_PENDING_SVM_NESTED_EXIT_EVENT2_X64",
                        "WHV_X64_PENDING_SVM_NESTED_EXIT_EVENT3_X64",
                        "WHV_X64_PENDING_VMX_NESTED_EXIT_EVENT0_X64",
                        "WHV_X64_PENDING_VMX_NESTED_EXIT_EVENT1_X64",
                        "WHV_X64_PENDING_VMX_NESTED_EXIT_EVENT2_X64",
                        "WHV_X64_PENDING_VMX_NESTED_EXIT_EVENT3_X64",
                        "WHV_X64_PROCESSOR_FEATURES1_X64",
                        "WHV_X64_PROCESSOR_FEATURES_X64",
                        "WHV_X64_RDTSC_CONTEXT_X64",
                        "WHV_X64_RDTSC_INFO_X64",
                        "WHV_X64_SEGMENT_REGISTER_X64",
                        "WHV_X64_TABLE_REGISTER_X64",
                        "WHV_X64_UNSUPPORTED_FEATURE_CODE_X64",
                        "WHV_X64_UNSUPPORTED_FEATURE_CONTEXT_X64",
                        "WHV_X64_VP_EXECUTION_STATE_X64",
                        "WHV_X64_VP_EXIT_CONTEXT_X64",
                        "WHV_X64_XMM_CONTROL_STATUS_REGISTER_X64"
                );
        assertThat(metadata.types()
                .map(Type::name)
                .filter(name -> name.endsWith("_ARM64")))
                .containsExactlyInAnyOrder(
                        "CONTEXT_ARM64",
                        "DEBUG_PROCESSOR_IDENTIFICATION_ARM64",
                        "DISPATCHER_CONTEXT_ARM64",
                        "DISPATCHER_CONTEXT_NONVOLREG_ARM64",
                        "KNONVOLATILE_CONTEXT_POINTERS_ARM64",
                        "MINIDUMP_CALLBACK_INPUT_ARM64",
                        "MINIDUMP_THREAD_CALLBACK_ARM64",
                        "MINIDUMP_THREAD_EX_CALLBACK_ARM64",
                        "PGET_RUNTIME_FUNCTION_CALLBACK_ARM64",
                        "POUT_OF_PROCESS_FUNCTION_TABLE_CALLBACK_ARM64",
                        "PTERMINATION_HANDLER_ARM64",
                        "SCOPE_TABLE_ARM64",
                        "SLIST_HEADER_ARM64",
                        "UNWIND_HISTORY_TABLE_ARM64",
                        "UNWIND_HISTORY_TABLE_ENTRY_ARM64",
                        "VBS_BASIC_ENCLAVE_BASIC_CALL_RETURN_FROM_EXCEPTION_ARM64",
                        "VBS_BASIC_ENCLAVE_SYSCALL_PAGE_ARM64",
                        "WER_RUNTIME_EXCEPTION_INFORMATION_ARM64",
                        "WHV_ARM64_GLOBAL_INTERRUPT_CONTROLLER_STATE_ARM64",
                        "WHV_ARM64_GLOBAL_INTERRUPT_STATE_ARM64",
                        "WHV_ARM64_HYPERCALL_CONTEXT_ARM64",
                        "WHV_ARM64_IC_EMULATION_MODE_ARM64",
                        "WHV_ARM64_IC_GIC_V3_PARAMETERS_ARM64",
                        "WHV_ARM64_IC_PARAMETERS_ARM64",
                        "WHV_ARM64_INTERRUPT_STATE_ARM64",
                        "WHV_ARM64_LOCAL_INTERRUPT_CONTROLLER_STATE_ARM64",
                        "WHV_ARM64_PENDING_EVENT_ARM64",
                        "WHV_ARM64_PENDING_EVENT_TYPE_ARM64",
                        "WHV_ARM64_PENDING_EXCEPTION_EVENT_ARM64",
                        "WHV_ARM64_PENDING_SYNTHETIC_EXCEPTION_EVENT_ARM64",
                        "WHV_ARM64_PROCESSOR_FEATURES1_ARM64",
                        "WHV_ARM64_PROCESSOR_FEATURES_ARM64",
                        "WHV_ARM64_RESET_CONTEXT_ARM64",
                        "WHV_ARM64_RESET_TYPE_ARM64",
                        "WHV_ARM64_SYNTHETIC_EXCEPTION_TYPE_ARM64",
                        "WHV_ARM64_VP_STATE_SME_ARM64",
                        "WHV_ARM64_VP_STATE_SVE_ARM64",
                        "WHV_CACHE_TYPE_ARM64",
                        "WHV_CAPABILITY_ARM64",
                        "WHV_CAPABILITY_CODE_ARM64",
                        "WHV_INITIAL_VP_CONTEXT_ARM64",
                        "WHV_INTERCEPT_MESSAGE_HEADER_ARM64",
                        "WHV_INTERRUPT_CONTROL2_ARM64",
                        "WHV_INTERRUPT_CONTROL_ARM64",
                        "WHV_INTERRUPT_TYPE_ARM64",
                        "WHV_INVALID_VP_REGISTER_CONTEXT_ARM64",
                        "WHV_MEMORY_ACCESS_CONTEXT_ARM64",
                        "WHV_MEMORY_ACCESS_INFO_ARM64",
                        "WHV_PARTITION_PROPERTY_ARM64",
                        "WHV_PARTITION_PROPERTY_CODE_ARM64",
                        "WHV_PROCESSOR_COUNTER_SET_ARM64",
                        "WHV_PROCESSOR_FEATURES_BANKS_ARM64",
                        "WHV_PROCESSOR_INTERCEPT_COUNTERS_ARM64",
                        "WHV_REGISTER_ACCESS_INFO_ARM64",
                        "WHV_REGISTER_CONTEXT_ARM64",
                        "WHV_REGISTER_NAME_ARM64",
                        "WHV_REGISTER_VALUE_ARM64",
                        "WHV_RUN_VP_EXIT_CONTEXT_ARM64",
                        "WHV_RUN_VP_EXIT_REASON_ARM64",
                        "WHV_SYNIC_SINT_DELIVERABLE_CONTEXT_ARM64",
                        "WHV_TRANSLATE_GVA_FLAGS_ARM64",
                        "WHV_TRIGGER_PARAMETERS_ARM64",
                        "WHV_TRIGGER_TYPE_ARM64",
                        "WHV_UNRECOVERABLE_EXCEPTION_CONTEXT_ARM64",
                        "WHV_VIRTUAL_PROCESSOR_STATE_TYPE_ARM64",
                        "WHV_VP_EXECUTION_STATE_ARM64"
                );
    }

    @Test
    void shouldHaveSplitArchitectureSpecificMethods() {
        assertThat(metadata.methods()
                .map(Method::name)
                .filter(name -> name.endsWith("_X64")))
                .containsExactlyInAnyOrder(
                        "RtlAddFunctionTable_X64",
                        "RtlAddGrowableFunctionTable_X64",
                        "RtlDeleteFunctionTable_X64",
                        "RtlInstallFunctionTableCallback_X64",
                        "RtlLookupFunctionEntry_X64",
                        "RtlVirtualUnwind2_X64",
                        "RtlVirtualUnwind_X64",
                        "WHvEmulatorCreateEmulator_X64",
                        "WHvEmulatorDestroyEmulator_X64",
                        "WHvEmulatorTryIoEmulation_X64",
                        "WHvEmulatorTryMmioEmulation_X64",
                        "WHvGetInterruptTargetVpSet_X64",
                        "WHvGetVirtualProcessorCpuidOutput_X64",
                        "WHvGetVirtualProcessorInterruptControllerState2_X64",
                        "WHvGetVirtualProcessorInterruptControllerState_X64",
                        "WHvGetVirtualProcessorXsaveState_X64",
                        "WHvSetVirtualProcessorInterruptControllerState2_X64",
                        "WHvSetVirtualProcessorInterruptControllerState_X64",
                        "WHvSetVirtualProcessorXsaveState_X64"
                );
        assertThat(metadata.methods()
                .map(Method::name)
                .filter(name -> name.endsWith("_ARM64")))
                .containsExactlyInAnyOrder(
                        "RtlAddFunctionTable_ARM64",
                        "RtlAddGrowableFunctionTable_ARM64",
                        "RtlDeleteFunctionTable_ARM64",
                        "RtlInstallFunctionTableCallback_ARM64",
                        "RtlLookupFunctionEntry_ARM64",
                        "RtlVirtualUnwind2_ARM64",
                        "RtlVirtualUnwind_ARM64"
                );
    }

    @Test
    void shouldResolveTypesAcrossWinmdFiles() {
        // Win32 metadata referencing Direct3D 12 metadata
        var bindingTableDesc = (Struct) metadata.getType("Windows.Win32.AI.MachineLearning.DirectML",
                "DML_BINDING_TABLE_DESC");
        assertThat(bindingTableDesc.members())
                .filteredOn(member -> member.name().equals("CPUDescriptorHandle"))
                .singleElement()
                .satisfies(member -> {
                    assertThat(member.type()).isInstanceOf(Struct.class);
                    assertThat(member.type().name()).isEqualTo("D3D12_CPU_DESCRIPTOR_HANDLE");
                    assertThat(member.type().namespace().name()).isEqualTo("Windows.Win32.Graphics.Direct3D12");
                });

        // Direct3D 12 metadata referencing Direct3D 12 and Win32 metadata
        var resource = (ComInterface) metadata.getType("Windows.Win32.Graphics.Direct3D12", "ID3D12Resource");
        assertThat(resource.implementedInterface().name()).isEqualTo("ID3D12Pageable");
        var unknown = metadata.getType("Windows.Win32.System.Com", "IUnknown");
        ComInterface baseInterface = resource;
        while (baseInterface.implementedInterface() != null)
            baseInterface = baseInterface.implementedInterface();
        assertThat(baseInterface).isSameAs(unknown);
    }

    @Test
    void shouldReferenceVariantOfSameArchitecture() {
        var registerContext = (Struct) metadata.getType("Windows.Win32.System.Hypervisor", "WHV_REGISTER_CONTEXT_ARM64");
        assertThat(registerContext.referencedTypes().map(Type::name))
                .contains("WHV_REGISTER_NAME_ARM64")
                .doesNotContain("WHV_REGISTER_NAME_X64");
    }
}
