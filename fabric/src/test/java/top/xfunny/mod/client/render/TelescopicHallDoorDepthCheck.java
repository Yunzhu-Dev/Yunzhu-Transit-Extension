package top.xfunny.mod.client.render;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import org.mtr.mapping.holder.Vector3d;
import org.mtr.mapping.mapper.GraphicsHolder;
import org.mtr.mod.render.RenderPSDAPGDoor;
import org.mtr.mod.render.StoredMatrixTransformations;
import top.xfunny.mod.lift.LiftCabinDoorPanels;
import top.xfunny.mod.lift.LiftCabinDoorType;

/** Records real native and new leaf vertices without starting a game or GPU. */
public final class TelescopicHallDoorDepthCheck {
    private static final List<Position> vertices = new ArrayList<>();
    private static final List<float[]> uvs = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        // 通过 MTR 包装层发现记录器类型，不直接依赖某个 loader 的 MC 类名。
        final Constructor<?> constructor = java.util.Arrays.stream(GraphicsHolder.class.getDeclaredConstructors())
                .filter(c -> c.getParameterTypes().length == 2).findFirst().orElseThrow(IllegalStateException::new);
        constructor.setAccessible(true);
        final Object matrices = constructor.getParameterTypes()[0].getDeclaredConstructor().newInstance();
        final GraphicsHolder graphics = (GraphicsHolder) constructor.newInstance(matrices, null);
        final Field consumer = GraphicsHolder.class.getDeclaredField("vertexConsumer");
        consumer.setAccessible(true);
        final Class<?> vertexType = consumer.getType();
        consumer.set(graphics, Proxy.newProxyInstance(vertexType.getClassLoader(), new Class<?>[]{vertexType},
                (proxy, method, values) -> {
                    if (method.getName().equals("vertex")) {
                        if(values.length==14) uvs.add(new float[]{((Number)values[7]).floatValue(),((Number)values[8]).floatValue()});
                        if (!(values[0] instanceof Number)) {
                            vertices.add(new Position(((Number)values[1]).floatValue(), ((Number)values[2]).floatValue(),
                                    ((Number)values[3]).floatValue(), 1).mul(values[0]));
                        } else {
                            vertices.add(new Position(((Number)values[0]).floatValue(), ((Number)values[1]).floatValue(),
                                    ((Number)values[2]).floatValue(), 1));
                        }
                    }
                    if(method.getName().equals("texture")) uvs.add(new float[]{((Number)values[0]).floatValue(),((Number)values[1]).floatValue()});
                    return method.getReturnType() == vertexType ? proxy : null;
                }));
        final Object nativeLeaf = field(RenderPSDAPGDoor.class, "MODEL_LIFT_LEFT");
        for (float rotation : new float[]{0,90,180,270}) {
            final StoredMatrixTransformations nativeTransform = new StoredMatrixTransformations(.5,0,.5);
            nativeTransform.add(g -> { g.rotateYDegrees(-rotation); g.rotateXDegrees(180); });
            final double[] nativeDepth = bounds(nativeLeaf, nativeTransform, graphics, rotation);
            close(nativeDepth[0], -8/16.0, "native back surface");
            close(nativeDepth[1], -6/16.0, "native hall-facing surface");
            for (boolean odd : new boolean[]{false,true}) {
                for (LiftCabinDoorType type : new LiftCabinDoorType[]{LiftCabinDoorType.SIDE_LEFT,
                        LiftCabinDoorType.SIDE_RIGHT,LiftCabinDoorType.CENTER_TELESCOPIC}) {
                    for (float progress : new float[]{0,.5F,1}) {
                        for (LiftCabinDoorPanels.Panel panel : LiftCabinDoorPanels.at(type,progress)) {
                            final Object leaf = field(RenderTelescopicLiftDoor.class, panel.left ? "LEFT" : "RIGHT");
                            final double[] actual = bounds(leaf, RenderTelescopicLiftDoor.leafTransforms(rotation,odd,panel), graphics,rotation);
                            close(actual[1]-actual[0],1/16.0,"one-pixel leaf thickness");
                            if (panel.inward > 0) {
                                close(actual[1],nativeDepth[1],"hall slow/opening-side leaf is outermost on the native front plane");
                            } else {
                                close(actual[1],nativeDepth[1]-LiftCabinDoorPanels.TRACK_SPACING/16.0,
                                        "hall fast leaf is behind the opening-side leaf");
                            }
                            if (actual[0]<nativeDepth[0]-.011/16) throw new AssertionError("Door assembly recessed behind native back surface");
                        }
                    }
                }
            }
        }
        for (LiftCabinDoorType type:LiftCabinDoorType.values()) for(boolean front:new boolean[]{false,true}) {
            final org.mtr.mod.model.ModelLift1 nativeCabin = new org.mtr.mod.model.ModelLift1(6,5,3,true);
            final Field jambField=org.mtr.mod.model.ModelLift1.class.getDeclaredField("door");
            jambField.setAccessible(true);
            final org.mtr.mapping.mapper.ModelPartExtension nativeJamb=(org.mtr.mapping.mapper.ModelPartExtension)jambField.get(nativeCabin);
            vertices.clear();uvs.clear();
            nativeJamb.render(graphics,0,front?-16:16,front?(float)Math.PI:0,15728880,0);
            final List<Position> before=new ArrayList<>(vertices);
            final List<float[]> beforeUv=new ArrayList<>(uvs);
            final boolean side=type==LiftCabinDoorType.SIDE_LEFT || type==LiftCabinDoorType.SIDE_RIGHT;
            if(LiftCabinJambUv.remap(nativeJamb,type)!=(side?1:0)) throw new AssertionError("Must remap exactly the non-opening jamb face");
            vertices.clear();uvs.clear();
            nativeJamb.render(graphics,0,front?-16:16,front?(float)Math.PI:0,15728880,0);
            if(vertices.size()!=before.size() || uvs.size()!=vertices.size()) throw new AssertionError("Remapping must not add geometry");
            int changed=0;
            for(int i=0;i<vertices.size();i++) {
                if(!vertices.get(i).equals(before.get(i))) throw new AssertionError("Native wall vertices moved");
                close(uvs.get(i)[1],beforeUv.get(i)[1],"V coordinates remain native");
                if(Math.abs(uvs.get(i)[0]-beforeUv.get(i)[0])>1E-6) {
                    changed++;
                    close(beforeUv.get(i)[0],(type==LiftCabinDoorType.SIDE_RIGHT?100:14)/128.0,"only transparent-edge UV endpoint changes");
                    close(uvs.get(i)[0],(type==LiftCabinDoorType.SIDE_RIGHT?99:15)/128.0,"use adjacent texture column");
                }
            }
            if(changed!=(side?2:0)) throw new AssertionError("Opening side or other wall faces changed");
            if(LiftCabinJambUv.remap(nativeJamb,type)!=0) throw new AssertionError("UV remapping must be idempotent");
        }
        System.out.println("Hall door geometry passed. Side-opening cabin doors remap only the non-opening jamb UV edge; native geometry, opening-side UVs and center doors stay unchanged.");
    }

    private static Object field(Class<?> type,String name) throws Exception {
        final Field field=type.getDeclaredField(name);field.setAccessible(true);return field.get(null);
    }

    private static double[] bounds(Object model,StoredMatrixTransformations transforms,GraphicsHolder graphics,float rotation) throws Exception {
        vertices.clear();
        transforms.transform(graphics,new Vector3d(0,0,0));
        final Method render=model.getClass().getDeclaredMethod("render",GraphicsHolder.class,int.class,int.class,float.class,float.class,float.class,float.class);
        render.setAccessible(true);render.invoke(model,graphics,15728880,0,1F,1F,1F,1F);
        graphics.pop();
        if(vertices.isEmpty()) throw new AssertionError("No rendered vertices");
        double min=Double.POSITIVE_INFINITY,max=Double.NEGATIVE_INFINITY;
        final double sin=Math.sin(Math.toRadians(rotation)),cos=Math.cos(Math.toRadians(rotation));
        for(Position v:vertices){double depth=(v.x-.5)*sin-(v.z-.5)*cos;min=Math.min(min,depth);max=Math.max(max,depth);}
        return new double[]{min,max};
    }

    private static void close(double actual,double expected,String message) {
        if(Math.abs(actual-expected)>1E-5) throw new AssertionError(message+": actual="+actual+" expected="+expected);
    }

    private static final class Position {
        private float x,y,z;
        Position(float x,float y,float z,float w) { this.x=x;this.y=y;this.z=z; }
        Position mul(Object matrix) throws ReflectiveOperationException {
            final float[] source={x,y,z,1};
            final float[] result=new float[3];
            for(int row=0;row<3;row++) for(int column=0;column<4;column++) {
                final Method getter=matrix.getClass().getMethod("m"+column+row);
                result[row]+=((Number)getter.invoke(matrix)).floatValue()*source[column];
            }
            x=result[0];y=result[1];z=result[2];return this;
        }
        @Override public boolean equals(Object other) {
            if(!(other instanceof Position)) return false;
            final Position p=(Position)other;
            return Float.compare(x,p.x)==0 && Float.compare(y,p.y)==0 && Float.compare(z,p.z)==0;
        }
        @Override public int hashCode() { return java.util.Arrays.hashCode(new float[]{x,y,z}); }
    }
}
