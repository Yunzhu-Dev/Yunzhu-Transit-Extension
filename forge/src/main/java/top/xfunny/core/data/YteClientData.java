package top.xfunny.core.data;

public class YteClientData extends YteData {
    @Override
    protected boolean isClientSide() {
        return true;
    }

    @Override
    public void sync() {
        super.sync();
    }
}
