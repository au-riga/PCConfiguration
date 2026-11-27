package com.pcconfig.nativeapi;
import com.sun.jna.Native;
import com.sun.jna.win32.StdCallLibrary;
import com.sun.jna.ptr.IntByReference;

public interface Kernel32 extends StdCallLibrary{

    Kernel32 INSTANCE = Native.load("kernel32", Kernel32.class);

    boolean GetComputerNameW(char[] buffer, IntByReference size);

}
