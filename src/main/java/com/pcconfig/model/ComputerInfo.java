package com.pcconfig.model;

import java.util.List;

public record ComputerInfo(
        String computerName,

        String processorName,
        int physicalCoreCount,
        int logicalProcessorCount,
        int processorFrequency,

        long totalMemory,
        long availableMemory,
        int memoryLoad,

        List<PhysicalDiskInfo> disk,

        List<GpuInfo> gpus,

        String osName,
        String osVersion,
        String osBuild

) {
}




