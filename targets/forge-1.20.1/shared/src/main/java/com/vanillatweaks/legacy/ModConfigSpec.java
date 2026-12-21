package com.vanillatweaks.legacy;
import java.nio.file.*;
import java.io.*;
import java.util.*;
import java.util.function.*;
/** Loader-independent persisted settings shared by the 1.20.1 editions. */
public final class ModConfigSpec {
    private final Map<String, ConfigValue<?>> values;
    private ModConfigSpec(Map<String,ConfigValue<?>> values){this.values=Map.copyOf(values);}
    public void load(Path file){
        Properties properties=new Properties();
        try {
            if(Files.isRegularFile(file)) try(Reader reader=Files.newBufferedReader(file)){properties.load(reader);}
            values.forEach((key,value)->{
                value.read(properties.getProperty(key));
                properties.setProperty(key,value.encoded());
            });
            Files.createDirectories(file.getParent());
            try(Writer writer=Files.newBufferedWriter(file)){properties.store(writer,"The Vanilla Tweaks");}
        } catch(IOException e){System.err.println("Vanilla Tweaks config: "+e);}
    }
    public static class ConfigValue<T>{
        private final T defaultValue;
        private final Function<String,T> decode;
        private final Function<T,String> encode;
        private volatile T value;
        ConfigValue(T defaultValue,Function<String,T> decode,Function<T,String> encode){
            this.defaultValue=defaultValue;this.value=defaultValue;this.decode=decode;this.encode=encode;
        }
        public T get(){return value;}
        public void set(T value){this.value=value;}
        private void read(String text){try{value=text==null?defaultValue:decode.apply(text);}catch(RuntimeException e){value=defaultValue;}}
        private String encoded(){return encode.apply(value);}
    }
    public static final class BooleanValue extends ConfigValue<Boolean>{BooleanValue(boolean v){super(v,Boolean::parseBoolean,Object::toString);}}
    public static final class IntValue extends ConfigValue<Integer>{IntValue(int v,int min,int max){super(v,s->Math.max(min,Math.min(max,Integer.parseInt(s))),Object::toString);}}
    public static final class DoubleValue extends ConfigValue<Double>{DoubleValue(double v,double min,double max){super(v,s->Math.max(min,Math.min(max,Double.parseDouble(s))),Object::toString);}}
    public static final class EnumValue<T extends Enum<T>> extends ConfigValue<T>{EnumValue(T v){super(v,s->Enum.valueOf(v.getDeclaringClass(),s),Enum::name);}}
    public static final class Builder {
        private final Map<String,ConfigValue<?>> entries=new LinkedHashMap<>();
        public Builder comment(String... text){return this;}
        private <T extends ConfigValue<?>> T add(String n,T v){entries.put(n,v);return v;}
        public BooleanValue define(String n,boolean v){return add(n,new BooleanValue(v));}
        public IntValue defineInRange(String n,int v,int min,int max){return add(n,new IntValue(v,min,max));}
        public DoubleValue defineInRange(String n,double v,double min,double max){return add(n,new DoubleValue(v,min,max));}
        public <T extends Enum<T>> EnumValue<T> defineEnum(String n,T v){return add(n,new EnumValue<>(v));}
        public ConfigValue<List<? extends String>> defineListAllowEmpty(String n,List<? extends String> v,Predicate<Object> valid){
            return add(n,new ConfigValue<>(v,s->Arrays.stream(s.split(",")).map(String::trim).filter(valid::test).toList(),list->String.join(",",list)));
        }
        public ModConfigSpec build(){return new ModConfigSpec(entries);}
    }
}
