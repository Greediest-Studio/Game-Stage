package com.smd.gamestages.data;

import java.util.Arrays;
import java.util.Collections;
import java.util.Set;

import com.smd.gamestages.Stages;
import com.smd.gamestages.network.PacketSyncStages;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.common.capabilities.CapabilityDispatcher;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StageDataTest {

    @Test
    void readOnlyViewReflectsChanges() {
        StageData data = new StageData();
        Set<String> view = data.stages();
        assertTrue(data.add("IRON"));
        assertFalse(data.add("iron"));
        assertTrue(Stages.any(view, Arrays.asList("gold", "Iron")));
        assertThrows(UnsupportedOperationException.class, view::clear);
        assertTrue(data.remove("Iron"));
        assertFalse(data.remove("iron"));
        assertTrue(view.isEmpty());
    }

    @Test
    void capabilityRoundTripReplacesPreviousContents() {
        StageData source = new StageData();
        source.add("Iron");
        source.add("阶段");
        StageCapability provider = new StageCapability();
        provider.deserializeNBT(source.save());
        StageData loaded = new StageData();
        loaded.add("obsolete");
        loaded.load(provider.serializeNBT());
        assertEquals(source.stages(), loaded.stages());
        provider.deserializeNBT(new NBTTagCompound());
        loaded.load(provider.serializeNBT());
        assertTrue(loaded.stages().isEmpty());
    }

    @Test
    void forgeDispatcherPersistsStagesUnderTheirOwnKey() {
        ResourceLocation key = new ResourceLocation("gamestages", "stage_data");
        StageData original = new StageData();
        original.add("iron");
        StageCapability source = new StageCapability();
        source.deserializeNBT(original.save());
        CapabilityDispatcher writer = new CapabilityDispatcher(Collections.singletonMap(key, source));
        NBTTagCompound caps = writer.serializeNBT();
        assertEquals(original.save(), caps.getCompoundTag(key.toString()));
        StageCapability target = new StageCapability();
        new CapabilityDispatcher(Collections.singletonMap(key, target)).deserializeNBT(caps);
        assertEquals(original.save(), target.serializeNBT());
    }

    @Test
    void cloneDoesNotShareMutableData() {
        StageData original = new StageData();
        original.add("shared");
        StageData clone = new StageData();
        clone.add("obsolete");
        clone.replace(original.stages());
        assertEquals(1, original.clear());
        assertEquals(Collections.singleton("shared"), clone.stages());
    }

    @Test
    void missingPlayerHasNoStages() {
        assertFalse(Stages.has(null, "iron"));
        assertTrue(Stages.all(null));
        assertFalse(Stages.any(null, new String[0]));
        assertEquals(0, Stages.clear(null));
    }

    @Test
    void packetIsAnIndependentUtf8Snapshot() {
        StageData data = new StageData();
        data.add("阶段");
        PacketSyncStages sent = new PacketSyncStages(data.stages());
        data.clear();
        ByteBuf buffer = Unpooled.buffer();
        try {
            sent.toBytes(buffer);
            PacketSyncStages received = new PacketSyncStages();
            received.fromBytes(buffer);
            assertArrayEquals(new String[]{"阶段"}, received.stages);
            assertFalse(buffer.isReadable());
            buffer.writeInt(-1);
            assertThrows(IllegalArgumentException.class, () -> received.fromBytes(buffer));
        } finally {
            buffer.release();
        }
    }
}
