package net.darkhax.gamestages.packet;

import java.util.Collection;

import io.netty.buffer.ByteBuf;
import net.darkhax.gamestages.GameStages;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

/**
 * This packet is used to sync all of the stages from the server to the client.
 */
public class PacketSyncClient implements IMessage {
    
    /**
     * An array of all the stage names.
     */
    public String[] stages = new String[0];
    
    public PacketSyncClient () {
        
        // Empty constructor for forge's system
    }
    
    public PacketSyncClient (Collection<String> stages) {
        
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

    public static class Handler implements IMessageHandler<PacketSyncClient, IMessage> {

        @Override
        public IMessage onMessage (PacketSyncClient message, MessageContext context) {

            GameStages.proxy.syncClientStages(message.stages);
            return null;
        }
    }
}
