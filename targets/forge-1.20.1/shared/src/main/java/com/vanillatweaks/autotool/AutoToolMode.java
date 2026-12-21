package com.vanillatweaks.autotool;
public enum AutoToolMode { OFF,HOTBAR,INVENTORY; public AutoToolMode next(){return values()[(ordinal()+1)%values().length];} }
