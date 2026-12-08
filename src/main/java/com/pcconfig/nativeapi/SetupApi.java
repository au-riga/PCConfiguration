package com.pcconfig.nativeapi;

import com.pcconfig.nativeapi.structures.Guid;
import com.pcconfig.nativeapi.structures.DeviceInterfaceData;

import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.win32.StdCallLibrary;

public interface SetupApi extends StdCallLibrary {

    // Загружаем библиотеку setupapi.dll
    SetupApi INSTANCE = Native.load("setupapi", SetupApi.class);

    // Получаем только присутствующие устройства
    int DIGCF_PRESENT = 0x00000002;

    // Получаем интерфейсы устройств
    int DIGCF_DEVICEINTERFACE = 0x00000010;

    // В списке больше нет устройств
    int ERROR_NO_MORE_ITEMS = 259;

    // Недостаточный размер буфера
    int ERROR_INSUFFICIENT_BUFFER = 122;

    // Получаем набор устройств
    Pointer SetupDiGetClassDevsW(
            Guid classGuid,
            WString enumerator,
            Pointer hwndParent,
            int flags
    );

    // Получаем интерфейс устройства по индексу
    boolean SetupDiEnumDeviceInterfaces(
            Pointer deviceInfoSet,
            Pointer deviceInfoData,
            Guid interfaceClassGuid,
            int memberIndex,
            DeviceInterfaceData deviceInterfaceData
    );

    // Получаем подробную информацию,
    // включая путь к устройству
    boolean SetupDiGetDeviceInterfaceDetailW(
            Pointer deviceInfoSet,
            DeviceInterfaceData deviceInterfaceData,
            Pointer deviceInterfaceDetailData,
            int deviceInterfaceDetailDataSize,
            IntByReference requiredSize,
            Pointer deviceInfoData
    );

    // Освобождаем набор устройств
    boolean SetupDiDestroyDeviceInfoList(
            Pointer deviceInfoSet
    );
}