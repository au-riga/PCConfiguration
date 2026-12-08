package com.pcconfig.service;

import com.pcconfig.nativeapi.Kernel32;
import com.sun.jna.WString;
import com.sun.jna.ptr.LongByReference;

public class DiskInfoService {

    public int getLogicalDrivesMask() {
        int mask = Kernel32.INSTANCE.GetLogicalDrives();

        if (mask == 0) {
            throw new IllegalStateException("Не удалось получить список дисков");
        }
        return mask;
    }


    public long getTotalDiskSpace(String diskPath) {

        LongByReference freeBytesAvailable = new LongByReference();
        LongByReference totalBytes = new LongByReference();
        LongByReference totalFreeBytes = new LongByReference();

        boolean success = Kernel32.INSTANCE.GetDiskFreeSpaceExW(
                new WString(diskPath),
                freeBytesAvailable,
                totalBytes,
                totalFreeBytes
        );

        if (success) {
            return totalBytes.getValue();
        }

        throw new IllegalStateException(
                "Не удалось получить информацию о диске: " + diskPath
        );
    }
}
