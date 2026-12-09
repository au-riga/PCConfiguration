package com.pcconfig.service;

import com.pcconfig.model.GpuInfo;
import com.pcconfig.nativeapi.Dxgi;
import com.pcconfig.nativeapi.structures.AdapterDesc;
import com.pcconfig.nativeapi.structures.Guid;

import com.sun.jna.Function;
import com.sun.jna.Native;
import com.sun.jna.Pointer;
import com.sun.jna.ptr.PointerByReference;

import java.util.ArrayList;
import java.util.List;

public class GpuInfoService {

    // Код окончания списка видеокарт
    private static final int DXGI_ERROR_NOT_FOUND =
            0x887A0002;

    // Флаг программного графического адаптера
    private static final int DXGI_ADAPTER_FLAG_SOFTWARE = 2;

    // Номера методов в таблицах COM-интерфейсов
    private static final int RELEASE = 2;
    private static final int ENUM_ADAPTERS_1 = 12;
    private static final int GET_DESC_1 = 10;


    // Создаём идентификатор интерфейса IDXGIFactory1
    private Guid createFactoryGuid() {

        Guid guid = new Guid();

        guid.Data1 = 0x770AAE78;
        guid.Data2 = (short) 0xF26F;
        guid.Data3 = (short) 0x4DBA;

        guid.Data4 = new byte[]{
                (byte) 0xA8,
                (byte) 0x29,
                (byte) 0x25,
                (byte) 0x3C,
                (byte) 0x83,
                (byte) 0xD1,
                (byte) 0xB3,
                (byte) 0x87
        };

        return guid;
    }


    // Получаем функцию из таблицы методов COM-объекта
    private Function getFunction(Pointer object, int index) {

        Pointer vTable = object.getPointer(0);

        Pointer functionAddress = vTable.getPointer(
                (long) index * Native.POINTER_SIZE
        );

        return Function.getFunction(
                functionAddress,
                Function.ALT_CONVENTION
        );
    }


    // Освобождаем COM-объект
    private void release(Pointer object) {

        getFunction(object, RELEASE)
                .invokeInt(new Object[]{object});
    }


    // Получаем список всех видеокарт
    public List<GpuInfo> getAllGpus() {

        List<GpuInfo> gpus = new ArrayList<>();

        PointerByReference factoryRef =
                new PointerByReference();

        // Создаём объект для поиска видеокарт
        int result = Dxgi.INSTANCE.CreateDXGIFactory1(
                createFactoryGuid(),
                factoryRef
        );

        // Отрицательное значение означает ошибку
        if (result < 0) {
            throw new IllegalStateException(
                    "Ошибка создания DXGI Factory: "
                            + Integer.toHexString(result)
            );
        }

        // Получаем указатель на созданный объект
        Pointer factory = factoryRef.getValue();

        try {

            // Получаем функцию перечисления видеокарт
            Function enumAdapters =
                    getFunction(factory, ENUM_ADAPTERS_1);

            int index = 0;

            while (true) {

                PointerByReference adapterRef =
                        new PointerByReference();

                // Получаем очередную видеокарту
                result = enumAdapters.invokeInt(
                        new Object[]{
                                factory,
                                index,
                                adapterRef
                        }
                );

                // Если видеокарты закончились
                if (result == DXGI_ERROR_NOT_FOUND) {
                    break;
                }

                // Проверяем наличие других ошибок
                if (result < 0) {
                    throw new IllegalStateException(
                            "Ошибка поиска видеокарты: "
                                    + Integer.toHexString(result)
                    );
                }

                Pointer adapter = adapterRef.getValue();

                try {

                    // Создаём структуру характеристик
                    AdapterDesc desc = new AdapterDesc();
                    // Получаем функцию GetDesc1
                    Function getDesc =
                            getFunction(adapter, GET_DESC_1);

                    // Запрашиваем характеристики видеокарты
                    result = getDesc.invokeInt(
                            new Object[]{
                                    adapter,
                                    desc.getPointer()
                            }
                    );

                    if (result < 0) {
                        throw new IllegalStateException(
                                "Ошибка получения характеристик GPU: "
                                        + Integer.toHexString(result)
                        );
                    }

                    // Читаем данные из нативной памяти
                    desc.read();

                    // Пропускаем программные адаптеры
                    if ((desc.Flags &
                            DXGI_ADAPTER_FLAG_SOFTWARE) == 0) {

                        // Сохраняем информацию о видеокарте
                        gpus.add(new GpuInfo(
                                desc.getName(),
                                desc.getVideoMemory()
                        ));
                    }

                } finally {

                    // Освобождаем объект видеокарты
                    release(adapter);
                }

                index++;
            }

            return gpus;

        } finally {

            // Освобождаем объект поиска видеокарт
            release(factory);
        }
    }
}