package top.xfunny.mod.packet;

import org.mtr.core.data.Lift;
import org.mtr.core.data.Vehicle;
import org.mtr.mapping.registry.PacketHandler;
import org.mtr.mapping.tool.PacketBufferReceiver;
import org.mtr.mapping.tool.PacketBufferSender;
import org.mtr.mod.client.MinecraftClientData;
import top.xfunny.mixin.MixinLiftSchema;

public final class PacketLiftAdoStart extends PacketHandler {

    private final long liftId;
    private final long stoppingCoolDown;

    public PacketLiftAdoStart(PacketBufferReceiver packetBufferReceiver) {
        liftId = packetBufferReceiver.readLong();
        stoppingCoolDown = packetBufferReceiver.readLong();
    }

    public PacketLiftAdoStart(long liftId, long stoppingCoolDown) {
        this.liftId = liftId;
        this.stoppingCoolDown = stoppingCoolDown;
    }

    @Override
    public void write(PacketBufferSender packetBufferSender) {
        packetBufferSender.writeLong(liftId);
        packetBufferSender.writeLong(stoppingCoolDown);
    }

    @Override
    public void runClient() {
        final Lift lift = MinecraftClientData.getLift(liftId);
        if (lift != null) {
            final MixinLiftSchema schema = (MixinLiftSchema) lift;
            final long fullOpenCoolDown = Vehicle.DOOR_MOVE_TIME / 2 + 2500;
            // A regular snapshot may have already started this opening cycle.
            // Receiving its ADO event afterwards must not restart the doors.
            if (schema.getStoppingCoolDown() < fullOpenCoolDown) {
                schema.setStoppingCoolDown(stoppingCoolDown);
            }
        }
    }
}
