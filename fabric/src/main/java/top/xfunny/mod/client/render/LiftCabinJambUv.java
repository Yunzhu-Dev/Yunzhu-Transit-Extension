package top.xfunny.mod.client.render;

import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import org.mtr.mapping.mapper.ModelPartExtension;
import top.xfunny.mod.lift.LiftCabinDoorType;

/** Changes one native jamb face's UVs, without adding faces or changing the texture. */
public final class LiftCabinJambUv {
    private static final Field BAKED_PART = namedField(ModelPartExtension.class,"modelPart");
    // MTR's mapping layer exposes neither baked quads nor UV setters. Discover
    // mesh fields by type so this works with both loader mappings and MC names.
    private static final ClassValue<Field> CUBOIDS = typedField(List.class);
    private static final ClassValue<Field> CHILDREN = typedField(Map.class);
    private static final ClassValue<Field> ARRAY = new ClassValue<Field>() {
        @Override protected Field computeValue(Class<?> type) {
            for(Field field:type.getDeclaredFields()) if(field.getType().isArray() && !field.getType().getComponentType().isPrimitive()) return accessible(field);
            throw new IllegalStateException("No mesh array in "+type.getName());
        }
    };
    private static final ClassValue<VertexUv> VERTEX = new ClassValue<VertexUv>() {
        @Override protected VertexUv computeValue(Class<?> type) { return new VertexUv(type); }
    };

    private LiftCabinJambUv() {}

    public static int remap(ModelPartExtension jamb,LiftCabinDoorType type) {
        if(type!=LiftCabinDoorType.SIDE_LEFT && type!=LiftCabinDoorType.SIDE_RIGHT) return 0;
        // Left opening leaves the right jamb exposed, and vice versa.
        final boolean leftJamb=type==LiftCabinDoorType.SIDE_RIGHT;
        try {
            return remapPart(BAKED_PART.get(jamb),leftJamb?97:14,leftJamb?69:87,leftJamb?97:15);
        } catch(ReflectiveOperationException e) {
            throw new IllegalStateException("Unable to remap native cabin jamb UVs",e);
        }
    }

    private static int remapPart(Object part,int oldU,int v,int newU) throws ReflectiveOperationException {
        int count=0;
        for(Object cuboid:(List<?>)CUBOIDS.get(part.getClass()).get(part)) {
            final Object faces=ARRAY.get(cuboid.getClass()).get(cuboid);
            for(int i=0;i<Array.getLength(faces);i++) {
                final Object face=Array.get(faces,i);
                if(face==null) continue;
                final Object vertices=ARRAY.get(face.getClass()).get(face);
                final VertexUv uv=VERTEX.get(Array.get(vertices,0).getClass());
                for(int uIndex=0;uIndex<2;uIndex++) {
                    if(!matches(vertices,uv.fields[uIndex],oldU,oldU+3)
                            || !matches(vertices,uv.fields[1-uIndex],v,v+32)) continue;
                    for(int j=0;j<Array.getLength(vertices);j++) {
                        final Object vertex=Array.get(vertices,j);
                        final float old=uv.fields[uIndex].getFloat(vertex);
                        final float newValue=newU/128F+(old-oldU/128F)*2/3;
                        final float originalV=uv.fields[1-uIndex].getFloat(vertex);
                        Array.set(vertices,j,uv.remap.invoke(vertex,newValue,originalV));
                    }
                    count++;
                    break;
                }
            }
        }
        for(Object child:((Map<?,?>)CHILDREN.get(part.getClass()).get(part)).values()) count+=remapPart(child,oldU,v,newU);
        return count;
    }

    private static boolean matches(Object vertices,Field field,int low,int high) throws IllegalAccessException {
        float min=Float.POSITIVE_INFINITY,max=Float.NEGATIVE_INFINITY;
        for(int i=0;i<Array.getLength(vertices);i++) {
            float value=field.getFloat(Array.get(vertices,i));min=Math.min(min,value);max=Math.max(max,value);
        }
        return Math.abs(min-low/128F)<1E-6F && Math.abs(max-high/128F)<1E-6F;
    }

    private static final class VertexUv {
        final Field[] fields;
        final Method remap;
        VertexUv(Class<?> type) {
            fields=Arrays.stream(type.getDeclaredFields()).filter(f->f.getType()==float.class)
                    .map(LiftCabinJambUv::accessible).toArray(Field[]::new);
            if(fields.length!=2) throw new IllegalStateException("Unexpected vertex UV fields");
            remap=Arrays.stream(type.getDeclaredMethods()).filter(m->m.getReturnType()==type
                    && Arrays.equals(m.getParameterTypes(),new Class<?>[]{float.class,float.class})).findFirst()
                    .orElseThrow(()->new IllegalStateException("Missing vertex UV remapping method"));
            remap.setAccessible(true);
        }
    }

    private static ClassValue<Field> typedField(Class<?> fieldType) {
        return new ClassValue<Field>() {
            @Override protected Field computeValue(Class<?> type) {
                for(Field field:type.getDeclaredFields()) if(fieldType.isAssignableFrom(field.getType())) return accessible(field);
                throw new IllegalStateException("Missing mesh field of type "+fieldType.getName());
            }
        };
    }

    private static Field accessible(Field field) { field.setAccessible(true);return field; }
    private static Field namedField(Class<?> type,String name) {
        try { return accessible(type.getDeclaredField(name)); }
        catch(NoSuchFieldException e) { throw new IllegalStateException(e); }
    }
}
