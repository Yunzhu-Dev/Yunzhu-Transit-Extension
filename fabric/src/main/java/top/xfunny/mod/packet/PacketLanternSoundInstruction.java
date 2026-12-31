package top.xfunny.mod.packet;

import org.jetbrains.annotations.NotNull;
import org.mtr.mapping.holder.BlockPos;
import org.mtr.mapping.holder.Identifier;
import org.mtr.mapping.holder.MinecraftServer;
import org.mtr.mapping.holder.ServerPlayerEntity;
import org.mtr.mapping.holder.World;
import org.mtr.mapping.mapper.MinecraftServerHelper;
import org.mtr.mapping.registry.PacketHandler;
import org.mtr.mapping.tool.PacketBufferReceiver;
import org.mtr.mapping.tool.PacketBufferSender;
import org.mtr.mod.Init;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class PacketLanternSoundInstruction extends PacketHandler {
    private static final long SOUND_COOLDOWN_MS = 300L;
    private static final int MAX_COOLDOWN_ENTRIES = 4096;
    private static final Map<String, Long> LAST_PLAYED_MILLIS = new ConcurrentHashMap<>();

    private final String soundInstruction;
    private final BlockPos blockPos;

    public PacketLanternSoundInstruction(PacketBufferReceiver packetBufferReceiver) {
        blockPos = BlockPos.fromLong(packetBufferReceiver.readLong());
        soundInstruction = packetBufferReceiver.readString();
    }

    public PacketLanternSoundInstruction(BlockPos blockPos, String soundInstruction) {
        this.blockPos = blockPos;
        this.soundInstruction = soundInstruction;
    }

    public static void clearServerCooldowns() {
        LAST_PLAYED_MILLIS.clear();
    }

    @Override
    public void write(PacketBufferSender packetBufferSender) {
        packetBufferSender.writeLong(blockPos.asLong());
        packetBufferSender.writeString(soundInstruction);
    }

    @Override
    public void runServer(@NotNull MinecraftServer minecraftServer, ServerPlayerEntity serverPlayerEntity) {
        final World world = serverPlayerEntity.getEntityWorld();
        if (soundInstruction == null || soundInstruction.isEmpty() || !Init.isChunkLoaded(world, blockPos)) {
            return;
        }
        if (!tryAcquireCooldown(world, blockPos, soundInstruction)) {
            return;
        }
        SoundsHelper.playSound(blockPos, serverPlayerEntity, soundInstruction);
    }

    private static boolean tryAcquireCooldown(World world, BlockPos pos, String sound) {
        final long now = System.currentTimeMillis();
        if (LAST_PLAYED_MILLIS.size() > MAX_COOLDOWN_ENTRIES) {
            LAST_PLAYED_MILLIS.entrySet().removeIf(entry -> now - entry.getValue() > SOUND_COOLDOWN_MS * 10L);
        }
        final Identifier worldId = MinecraftServerHelper.getWorldId(world);
        final String key = worldId.getNamespace() + ":" + worldId.getPath() + "|" + pos.asLong() + "|" + sound;
        final Long prev = LAST_PLAYED_MILLIS.get(key);
        if (prev != null && now - prev < SOUND_COOLDOWN_MS) {
            return false;
        }
        LAST_PLAYED_MILLIS.put(key, now);
        return true;
    }
}
