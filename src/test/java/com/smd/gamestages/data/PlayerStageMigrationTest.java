package com.smd.gamestages.data;

import com.smd.gamestages.migration.PlayerStageMigration;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;

import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagString;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class PlayerStageMigrationTest {
    private static final String ID = "10000000-0000-0000-0000-000000000001";
    @TempDir Path directory;

    private Path sidecar() throws IOException {
        return Files.createDirectories(directory.resolve("gamestages")).resolve(ID + ".dat");
    }

    private static NBTTagCompound stages(String key, String... names) {
        NBTTagList list = new NBTTagList();
        for (String name : names) list.appendTag(new NBTTagString(name));
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag(key, list);
        return tag;
    }

    private boolean migrate(StageData data) throws IOException {
        return PlayerStageMigration.migrate(data, directory.toFile(), ID);
    }

    @Test
    void importsStandaloneFileWithoutRegrantingClearedStages() throws IOException {
        CompressedStreamTools.write(stages("Stages", "Iron", "IRON", "章节 一"), sidecar().toFile());
        byte[] original = Files.readAllBytes(sidecar());
        StageData data = new StageData();
        assertTrue(migrate(data));
        assertEquals(new HashSet<>(Arrays.asList("iron", "章节 一")), data.stages());
        StageData next = new StageData();
        next.load(data.save());
        assertEquals(data.stages(), next.stages());
        next.clear();
        data.load(next.save());
        assertFalse(migrate(data));
        assertTrue(data.stages().isEmpty());
        assertArrayEquals(original, Files.readAllBytes(sidecar()));
    }

    @Test
    void standaloneEvenWhenEmptyTakesPrecedenceOverOlderCapability() throws IOException {
        NBTTagCompound caps = new NBTTagCompound();
        caps.setTag("gamestages:playerdata", stages("UnlockedStages", "Old"));
        NBTTagCompound player = new NBTTagCompound();
        player.setTag("ForgeCaps", caps);
        try (OutputStream out = Files.newOutputStream(directory.resolve(ID + ".dat"))) {
            CompressedStreamTools.writeCompressed(player, out);
        }
        StageData data = new StageData();
        assertTrue(migrate(data));
        assertTrue(data.stages().contains("old"));
        CompressedStreamTools.write(stages("Stages"), sidecar().toFile());
        StageData other = new StageData();
        assertTrue(migrate(other));
        assertTrue(other.stages().isEmpty());
    }

    @Test
    void missingAndDamagedFilesAreSafeAndRepairCanBeRetried() throws IOException {
        StageData data = new StageData();
        assertFalse(migrate(data));
        CompressedStreamTools.write(new NBTTagCompound(), sidecar().toFile());
        assertThrows(IOException.class, () -> migrate(data));
        StageData respawned = new StageData();
        respawned.copyFrom(data);
        StageData next = new StageData();
        next.load(respawned.save());
        CompressedStreamTools.write(stages("Stages", "Recovered"), sidecar().toFile());
        assertTrue(migrate(next));
        assertTrue(next.stages().contains("recovered"));
        data.add("new");
        next.load(data.save());
        assertFalse(migrate(next));
        assertTrue(next.stages().contains("new"));
    }
}
