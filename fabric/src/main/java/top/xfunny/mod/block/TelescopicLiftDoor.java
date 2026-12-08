package top.xfunny.mod.block;

import org.mtr.mapping.holder.*;
import org.mtr.mapping.mapper.BlockEntityExtension;
import org.mtr.mapping.tool.HolderBase;
import org.mtr.mod.block.BlockLiftDoor;
import org.mtr.mod.block.BlockLiftDoorOdd;
import org.mtr.mod.block.BlockPSDAPGDoorBase;
import top.xfunny.mod.BlockEntityTypes;
import top.xfunny.mod.Items;
import top.xfunny.mod.lift.LiftCabinDoorType;

import java.util.List;

/** Native even/odd hall-door placement, frame, locking and break behaviour. */
public class TelescopicLiftDoor extends BlockLiftDoor {
    public static final BooleanProperty OPENING_LEFT = BooleanProperty.of("opening_left");
    private final boolean centerOpening;

    public TelescopicLiftDoor(boolean centerOpening) { this.centerOpening = centerOpening; }

    @Override public void addBlockProperties(List<HolderBase<?>> properties) {
        super.addBlockProperties(properties);
        properties.add(OPENING_LEFT);
    }

    @Override public BlockEntityExtension createBlockEntity(BlockPos pos, BlockState state) { return new TelescopicLiftDoor.BlockEntity(pos, state); }
    @Override public Item asItem2() { return (centerOpening ? Items.LIFT_DOOR_CENTER_TELESCOPIC_EVEN : Items.LIFT_DOOR_SIDE_TELESCOPIC_EVEN).get(); }

    public static LiftCabinDoorType getDoorType(BlockState state) {
        final Object block = state.getBlock().data;
        final boolean center = block instanceof Odd ? ((Odd)block).centerOpening : ((TelescopicLiftDoor)block).centerOpening;
        return center ? LiftCabinDoorType.CENTER_TELESCOPIC
                : org.mtr.mod.block.IBlock.getStatePropertySafe(state, OPENING_LEFT) ? LiftCabinDoorType.SIDE_LEFT : LiftCabinDoorType.SIDE_RIGHT;
    }

    public static class Odd extends BlockLiftDoorOdd {
        private final boolean centerOpening;
        public Odd(boolean centerOpening) { this.centerOpening = centerOpening; }
        @Override public void addBlockProperties(List<HolderBase<?>> properties) {
            super.addBlockProperties(properties);
            properties.add(OPENING_LEFT);
        }
        // Qualify the name: BlockLiftDoorOdd also declares an inherited BlockEntity.
        @Override public BlockEntityExtension createBlockEntity(BlockPos pos, BlockState state) { return new TelescopicLiftDoor.BlockEntity(pos, state); }
        @Override public Item asItem2() { return (centerOpening ? Items.LIFT_DOOR_CENTER_TELESCOPIC_ODD : Items.LIFT_DOOR_SIDE_TELESCOPIC_ODD).get(); }
    }

    public static class BlockEntity extends BlockPSDAPGDoorBase.BlockEntityBase {
        public BlockEntity(BlockPos pos, BlockState state) { super(BlockEntityTypes.TELESCOPIC_LIFT_DOOR.get(), pos, state); }
    }
}
