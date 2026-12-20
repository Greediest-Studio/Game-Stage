package com.smd.gamestages.network;

import java.util.Collection;

import io.netty.buffer.ByteBuf;
import com.smd.gamestages.GameStages;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/**
 * This packet is used to sync all of the stages from the server to the client.
 */
public class PacketSyncStages implements IMessage {

    /**
     * An array of all the stage names.
     */
    public String[] stages = new String[0];

    public PacketSyncStages () {

        // Empty constructor for forge's system
    }

    public PacketSyncStages (Collection<String> stages) {

        this.stages = stages.toArray(new String[0]);
    }

    @Override
    public void fromBytes (ByteBuf buf) {

        final int count = buf.readInt();

        // Every encoded string requires at least one byte for its length.
        if (count < 0 || count > buf.readableBytes()) {
            throw new IllegalArgumentException("Invalid stage count: " + count);
        }

        this.stages = new String[count];

        for (int i = 0; i < count; i++) {
            this.stages[i] = ByteBufUtils.readUTF8String(buf);
        }
    }

    @Override
    public void toBytes (ByteBuf buf) {

        buf.writeInt(this.stages.length);

        for (final String stage : this.stages) {
            ByteBufUtils.writeUTF8String(buf, stage);
        }
    }

    public static class Handler implements IMessageHandler<PacketSyncStages, IMessage> {

        @Override
        public IMessage onMessage (PacketSyncStages message, MessageContext context) {

            GameStages.proxy.syncClientStages(context.netHandler, message.stages);
            return null;
        }
    }
}
