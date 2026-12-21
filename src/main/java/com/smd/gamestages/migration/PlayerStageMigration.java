package com.smd.gamestages.migration;

import com.smd.gamestages.data.StageCapability;
import com.smd.gamestages.data.StageData;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;

import com.smd.gamestages.GameStages;
import com.smd.gamestages.Tags;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraftforge.common.util.Constants.NBT;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.event.entity.player.PlayerEvent.LoadFromFile;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@EventBusSubscriber(modid = Tags.MOD_ID)
public final class PlayerStageMigration {
    private PlayerStageMigration() {}

    // Forge fires this after capability deserialization and before login synchronization.
    @SubscribeEvent
    public static void onLoad(LoadFromFile event) {
        EntityPlayer player = event.getEntityPlayer();
        if (player.world.isRemote || player instanceof FakePlayer) return;
        StageData data = player.getCapability(StageCapability.TYPE, null);
        if (data == null) return;
        try {
            if (migrate(data, event.getPlayerDirectory(), event.getPlayerUUID())) {
                GameStages.LOGGER.info("Imported {} stages for {}", data.stages().size(), event.getPlayerUUID());
            }
        } catch (IOException | RuntimeException error) {
            GameStages.LOGGER.error("Failed to import stages for " + event.getPlayerUUID(), error);
        }
    }

    public static boolean migrate(StageData data, File directory, String uuid) throws IOException {
        if (!data.needsMigration()) return false;
        try {
            File source = new File(new File(directory, "gamestages"), uuid + ".dat");
            if (!Files.notExists(source.toPath())) {
                return importList(data, CompressedStreamTools.read(source), "Stages");
            }

            // Older Game Stages stored the list inside the compressed player file.
            File player = new File(directory, uuid + ".dat");
            if (Files.notExists(player.toPath())) return false;
            try (InputStream input = Files.newInputStream(player.toPath())) {
                NBTTagCompound caps = CompressedStreamTools.readCompressed(input).getCompoundTag("ForgeCaps");
                NBTTagCompound legacy = caps.getCompoundTag("gamestages:playerdata");
                return legacy.hasKey("UnlockedStages") && importList(data, legacy, "UnlockedStages");
            }
        } catch (IOException | RuntimeException error) {
            data.retryMigrationOnNextLoad();
            throw error;
        }
    }

    private static boolean importList(StageData data, NBTTagCompound source, String key) throws IOException {
        if (source == null || !source.hasKey(key, NBT.TAG_LIST)) {
            throw new IOException("Missing stage list " + key);
        }
        NBTTagList list = (NBTTagList) source.getTag(key);
        if (list.tagCount() > 0 && list.getTagType() != NBT.TAG_STRING) {
            throw new IOException("Expected string entries in " + key);
        }
        data.importStages(list);
        return true;
    }
}
