package com.pcconfig.nativeapi;

import com.pcconfig.nativeapi.structures.Guid;
import com.sun.jna.ptr.PointerByReference;
import com.sun.jna.win32.StdCallLibrary;

import com.sun.jna.Native;

public interface Dxgi extends StdCallLibrary{

    //Загружаем системную библиотеку
    Dxgi INSTANCE = Native.load("dxgi", Dxgi.class);

    //Создаем объект для поиска графического адаптера
    int CreateDXGIFactory1(
            Guid riid,
            PointerByReference factory
    );
}
